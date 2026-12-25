package com.example.data

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Mesin evaluasi kesehatan deterministik berbasis parameter vital pasien.
 * Menghasilkan skor 0-100 dan klasifikasi: Optimal (>=80), Sedang (60-79), Perhatian (<60).
 */
object HealthScoringEngine {

    fun classifyBmi(bmi: Double): String = when {
        bmi < 18.5 -> "Berat Kurang"
        bmi < 25.0 -> "Ideal"
        bmi < 30.0 -> "Berat Berlebih"
        else -> "Obesitas"
    }

    fun evaluate(patient: PatientRecord): ScreeningReport {
        val sys = patient.systolicBp.toInt()
        val dia = patient.diastolicBp.toInt()
        val hr = patient.heartRateBpm.toInt()
        val sugar = patient.bloodSugarMgDl.toInt()
        val chol = patient.cholesterolMgDl.toInt()
        val spo2 = patient.spo2Percent.toInt()
        val age = patient.age.toInt()
        val bmi = patient.bmi

        val bpPenalty = bpRiskPenalty(sys, dia)
        val hrPenalty = heartRatePenalty(hr)
        val sugarPenalty = bloodSugarPenalty(sugar)
        val cholPenalty = cholesterolPenalty(chol)
        val spo2Penalty = spo2Penalty(spo2)
        val bmiPenalty = bmiPenalty(bmi)
        val agePenalty = ((age - 45).coerceAtLeast(0) * 0.25).roundToInt().coerceAtMost(12)

        val evaluations = OrganCatalog.ALL_ORGANS.map { organ ->
            val rawScore = when (organ.id) {
                "brain" -> 96 - (spo2Penalty * 1.4).roundToInt() - (bpPenalty * 0.8).roundToInt() - (agePenalty / 2)
                "lungs" -> 97 - (spo2Penalty * 2.0).roundToInt() - (hrPenalty * 0.3).roundToInt()
                "heart" -> 95 - (bpPenalty * 1.1).roundToInt() - (hrPenalty * 1.1).roundToInt() - (cholPenalty * 0.5).roundToInt()
                "liver" -> 95 - (cholPenalty * 1.15).roundToInt() - (bmiPenalty * 1.0).roundToInt() - (sugarPenalty * 0.4).roundToInt()
                "gallbladder" -> 94 - (cholPenalty * 1.35).roundToInt() - (bmiPenalty * 0.95).roundToInt() - (sugarPenalty * 0.3).roundToInt()
                "spleen" -> 93 - (spo2Penalty * 0.9).roundToInt() - (hrPenalty * 0.6).roundToInt() - (agePenalty / 3)
                "stomach" -> 93 - (sugarPenalty * 0.7).roundToInt() - (bmiPenalty * 0.85).roundToInt() - (hrPenalty * 0.3).roundToInt()
                "pancreas" -> 95 - (sugarPenalty * 1.75).roundToInt() - (bmiPenalty * 0.75).roundToInt()
                "kidneys" -> 96 - (bpPenalty * 1.05).roundToInt() - (sugarPenalty * 0.95).roundToInt() - (agePenalty / 2)
                "intestines" -> 94 - (bmiPenalty * 1.05).roundToInt() - (cholPenalty * 0.75).roundToInt() - (sugarPenalty * 0.35).roundToInt()
                "bladder" -> 95 - (sugarPenalty * 0.85).roundToInt() - (bpPenalty * 0.45).roundToInt() - (agePenalty / 2)
                "joints" -> 95 - (bmiPenalty * 1.3).roundToInt() - (agePenalty * 1.1).roundToInt() - (cholPenalty * 0.25).roundToInt()
                else -> 85
            }
            val score = rawScore.coerceIn(22, 99)
            buildEvaluation(organ, score, patient)
        }

        return assembleReport(patient, evaluations)
    }

    fun reconstructFromHistory(record: ScreeningRecord): ScreeningReport {
        val heightApprox = 170.0
        val weightApprox = record.bmi * 1.7 * 1.7
        val syntheticPatient = PatientRecord(
            id = record.patientId,
            fullName = record.patientName,
            age = 30L,
            heightCm = heightApprox,
            weightKg = weightApprox,
            systolicBp = record.systolicBp,
            diastolicBp = record.diastolicBp,
            heartRateBpm = record.heartRateBpm,
            bloodSugarMgDl = record.bloodSugarMgDl,
            cholesterolMgDl = record.cholesterolMgDl,
            spo2Percent = record.spo2Percent,
        )
        val evaluations = OrganCatalog.ALL_ORGANS.map { organ ->
            val score = (record.organScores[organ.id] ?: 75L).toInt().coerceIn(0, 100)
            buildEvaluation(organ, score, syntheticPatient)
        }
        return assembleReport(syntheticPatient, evaluations)
    }

    private fun assembleReport(
        patient: PatientRecord,
        evaluations: List<OrganEvaluation>,
    ): ScreeningReport {
        val overallScore = evaluations.map { it.score }.average().roundToInt().coerceIn(0, 100)
        val optimalCount = evaluations.count { it.status == HealthStatus.OPTIMAL }
        val sedangCount = evaluations.count { it.status == HealthStatus.SEDANG }
        val perhatianCount = evaluations.count { it.status == HealthStatus.PERHATIAN }
        val overallStatus = HealthStatus.fromScore(overallScore)
        val bmi = patient.bmi
        val bmiCategory = classifyBmi(bmi)

        val summaryNote = when (overallStatus) {
            HealthStatus.OPTIMAL -> "$optimalCount dari 12 organ berada pada kondisi optimal. Pertahankan pola hidup sehat dan pemeriksaan rutin."
            HealthStatus.SEDANG -> "Terdapat $sedangCount organ perlu pemantauan berkala dan $perhatianCount organ memerlukan perhatian lebih."
            HealthStatus.PERHATIAN -> "Terdapat $perhatianCount organ dalam status perhatian. Disarankan konsultasi dengan tenaga medis segera."
        }.take(400)

        return ScreeningReport(
            patient = patient,
            evaluations = evaluations,
            overallScore = overallScore,
            overallStatus = overallStatus,
            optimalCount = optimalCount,
            sedangCount = sedangCount,
            perhatianCount = perhatianCount,
            bmi = bmi,
            bmiCategory = bmiCategory,
            summaryNote = summaryNote,
        )
    }

    private fun buildEvaluation(
        organ: OrganDefinition,
        score: Int,
        patient: PatientRecord,
    ): OrganEvaluation {
        val status = HealthStatus.fromScore(score)
        val metricReadout = when (organ.id) {
            "brain" -> "SpO2 ${patient.spo2Percent}% • TD ${patient.systolicBp}/${patient.diastolicBp}"
            "lungs" -> "SpO2 ${patient.spo2Percent}%"
            "heart" -> "Nadi ${patient.heartRateBpm} bpm • TD ${patient.systolicBp}/${patient.diastolicBp}"
            "liver" -> "Kol ${patient.cholesterolMgDl} mg/dL • IMT ${"%.1f".format(patient.bmi)}"
            "gallbladder" -> "Kol ${patient.cholesterolMgDl} mg/dL • Gula ${patient.bloodSugarMgDl}"
            "spleen" -> "SpO2 ${patient.spo2Percent}% • Nadi ${patient.heartRateBpm} bpm"
            "stomach" -> "Gula ${patient.bloodSugarMgDl} mg/dL • IMT ${"%.1f".format(patient.bmi)}"
            "pancreas" -> "Gula Darah ${patient.bloodSugarMgDl} mg/dL"
            "kidneys" -> "TD ${patient.systolicBp}/${patient.diastolicBp} • Gula ${patient.bloodSugarMgDl}"
            "intestines" -> "IMT ${"%.1f".format(patient.bmi)} • Kol ${patient.cholesterolMgDl}"
            "bladder" -> "Gula ${patient.bloodSugarMgDl} mg/dL • TD ${patient.systolicBp}/${patient.diastolicBp}"
            "joints" -> "IMT ${"%.1f".format(patient.bmi)} • Usia ${patient.age} th"
            else -> "Skor $score/100"
        }

        val interpretation = when (status) {
            HealthStatus.OPTIMAL -> "Indikator ${organ.nameId.lowercase()} stabil dan berada dalam rentang fisiologis ideal."
            HealthStatus.SEDANG -> "Parameter terkait ${organ.nameId.lowercase()} menunjukkan penyimpangan ringan yang perlu dipantau."
            HealthStatus.PERHATIAN -> "Terdapat indikator risiko bermakna pada fungsi ${organ.nameId.lowercase()} berdasarkan data vital saat ini."
        }

        val recommendation = organRecommendation(organ.id, status)

        return OrganEvaluation(
            organ = organ,
            score = score,
            status = status,
            metricReadout = metricReadout,
            interpretation = interpretation,
            recommendation = recommendation,
        )
    }

    private fun organRecommendation(organId: String, status: HealthStatus): String {
        if (status == HealthStatus.OPTIMAL) {
            return when (organId) {
                "brain" -> "Jaga kualitas tidur 7–8 jam dan hidrasi cukup untuk menjaga fokus kognitif."
                "lungs" -> "Lanjutkan aktivitas aerobik teratur dan hindari paparan asap rokok."
                "heart" -> "Pertahankan olahraga kardio 150 menit/minggu dan konsumsi lemak sehat."
                "liver" -> "Pertahankan asupan air putih dan batasi makanan tinggi gula/lemak jenuh."
                "gallbladder" -> "Jaga pola makan teratur dan hindari gorengan berlebih agar aliran empedu tetap lancar."
                "pancreas" -> "Pertahankan pola makan seimbang dengan indeks glikemik terkendali."
                "kidneys" -> "Pastikan kebutuhan cairan harian tercukupi (sekitar 2 liter/hari)."
                "joints" -> "Pertahankan berat badan ideal dan peregangan rutin untuk kesehatan sendi."
                else -> "Pertahankan pola makan bernutrisi, istirahat cukup, dan cek rutin berkala."
            }
        }
        return when (organId) {
            "brain" -> "Pantau tekanan darah & oksigenasi, kelola stres, serta segera periksa bila muncul pusing berat."
            "lungs" -> "Pantau SpO2 berkala, lakukan latihan napas dalam, dan hindari polutan udara."
            "heart" -> "Kurangi kafein berlebih/garam, pantau TD harian, dan jadwalkan evaluasi EKG bila perlu."
            "liver" -> "Hindari alkohol/makanan olahan berat, tingkatkan sayuran hijau, dan cek enzim hati bila menetap."
            "gallbladder" -> "Batasi lemak jenuh/makanan bersantan, perbanyak serat, dan pantau keluhan nyeri perut kanan atas."
            "spleen" -> "Jaga daya tahan tubuh dengan tidur cukup, vitamin seimbang, dan hidrasi baik."
            "stomach" -> "Makan teratur porsi kecil, kurangi makanan pedas/asam, dan hindari langsung berbaring."
            "pancreas" -> "Batasi gula sederhana, perbanyak aktivitas fisik setelah makan, dan pantau HbA1c."
            "kidneys" -> "Kurangi garam harian, cukupi cairan, dan hindari konsumsi obat pereda nyeri tanpa resep."
            "intestines" -> "Tingkatkan asupan serat harian (buah/sayur), probiotik, dan aktivitas fisik ringan."
            "bladder" -> "Jangan menahan buang air kecil, jaga hidrasi stabil, dan pantau kadar gula darah."
            "joints" -> "Lakukan olahraga low-impact (renang/jalan santai), jaga berat badan ideal, dan cukupi kalsium/vitamin D."
            else -> "Lakukan pemantauan rutin dan konsultasikan kondisi ini dengan tenaga medis."
        }
    }

    private fun bpRiskPenalty(sys: Int, dia: Int): Int {
        val sysPen = when {
            sys in 95..124 -> 0
            sys in 125..134 -> 8
            sys in 135..149 -> 18
            sys in 150..169 -> 30
            sys >= 170 -> 42
            sys in 85..94 -> 10
            else -> 24
        }
        val diaPen = when {
            dia in 60..82 -> 0
            dia in 83..89 -> 7
            dia in 90..99 -> 16
            dia >= 100 -> 28
            dia in 50..59 -> 8
            else -> 20
        }
        return maxOf(sysPen, (sysPen * 0.7 + diaPen * 0.5).roundToInt())
    }

    private fun heartRatePenalty(hr: Int): Int = when {
        hr in 58..82 -> 0
        hr in 83..95 -> 9
        hr in 96..110 -> 20
        hr > 110 -> 34
        hr in 48..57 -> 6
        else -> 22
    }

    private fun bloodSugarPenalty(sugar: Int): Int = when {
        sugar in 72..109 -> 0
        sugar in 110..125 -> 10
        sugar in 126..159 -> 22
        sugar in 160..219 -> 34
        sugar >= 220 -> 46
        sugar in 55..71 -> 14
        else -> 32
    }

    private fun cholesterolPenalty(chol: Int): Int = when {
        chol < 190 -> 0
        chol in 190..219 -> 9
        chol in 220..249 -> 20
        chol in 250..279 -> 31
        else -> 42
    }

    private fun spo2Penalty(spo2: Int): Int = when {
        spo2 >= 96 -> 0
        spo2 in 94..95 -> 10
        spo2 in 91..93 -> 24
        spo2 in 88..90 -> 36
        else -> 50
    }

    private fun bmiPenalty(bmi: Double): Int = when {
        bmi in 18.5..24.9 -> 0
        bmi in 25.0..27.4 -> 8
        bmi in 27.5..29.9 -> 16
        bmi in 30.0..34.9 -> 26
        bmi >= 35.0 -> 36
        bmi in 16.5..18.4 -> 10
        else -> 22 + abs(16.5 - bmi).roundToInt().coerceAtMost(16)
    }
}
