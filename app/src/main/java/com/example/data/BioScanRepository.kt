package com.example.data

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.math.round

class BioScanRepository(
    private val patientDao: PatientDao,
    private val screeningDao: ScreeningDao,
) {
    fun observePatients(): Flow<List<PatientRecord>> =
        patientDao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observeScreenings(): Flow<List<ScreeningRecord>> =
        screeningDao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun savePatient(patient: PatientRecord): Result<PatientRecord> {
        return try {
            val trimmedName = patient.fullName.trim().take(100)
            require(trimmedName.isNotEmpty()) { "Nama pasien wajib diisi." }
            require(patient.age in 1..130) { "Usia harus di antara 1–130 tahun." }
            require(patient.gender == "Laki-laki" || patient.gender == "Perempuan") {
                "Jenis kelamin tidak valid."
            }
            require(patient.bloodType in setOf("A", "B", "AB", "O", "Tidak diketahui")) {
                "Golongan darah tidak valid."
            }
            require(patient.heightCm in 50.0..260.0) { "Tinggi badan harus 50–260 cm." }
            require(patient.weightKg in 10.0..350.0) { "Berat badan harus 10–350 kg." }
            require(patient.systolicBp in 60..260) { "Tekanan darah sistolik harus 60–260 mmHg." }
            require(patient.diastolicBp in 35..180) { "Tekanan darah diastolik harus 35–180 mmHg." }
            require(patient.heartRateBpm in 30..220) { "Detak jantung harus 30–220 bpm." }
            require(patient.bloodSugarMgDl in 40..600) { "Gula darah harus 40–600 mg/dL." }
            require(patient.cholesterolMgDl in 80..500) { "Kolesterol harus 80–500 mg/dL." }
            require(patient.spo2Percent in 70..100) { "SpO2 harus 70–100%." }

            val now = System.currentTimeMillis()
            val id = patient.id.ifBlank { UUID.randomUUID().toString() }
            val safeCreatedAt = if (patient.id.isBlank()) now else patient.createdAt
            val saved = patient.copy(
                id = id,
                fullName = trimmedName,
                heightCm = round(patient.heightCm * 10.0) / 10.0,
                weightKg = round(patient.weightKg * 10.0) / 10.0,
                notes = patient.notes.trim().take(500),
                createdAt = safeCreatedAt,
                updatedAt = now,
            )
            patientDao.upsert(PatientEntity.fromDomain(saved))
            Result.success(saved)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deletePatient(patientId: String): Result<Unit> {
        return try {
            require(patientId.isNotBlank()) { "ID pasien tidak valid." }
            patientDao.deleteById(patientId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveScreening(report: ScreeningReport): Result<String> {
        return try {
            val organScoreMap = report.evaluations.associate {
                it.organ.id to it.score.toLong().coerceIn(0L, 100L)
            }
            require(organScoreMap.size == 12) { "Data skor 12 organ belum lengkap." }

            val id = UUID.randomUUID().toString()
            val record = ScreeningRecord(
                id = id,
                patientId = report.patient.id.ifBlank { "manual_scan" },
                patientName = report.patient.fullName.trim().ifEmpty { "Pasien" }.take(100),
                overallScore = report.overallScore.toLong().coerceIn(0L, 100L),
                overallStatus = report.overallStatus.wireName,
                optimalCount = report.optimalCount.toLong(),
                sedangCount = report.sedangCount.toLong(),
                perhatianCount = report.perhatianCount.toLong(),
                systolicBp = report.patient.systolicBp.coerceIn(60L, 260L),
                diastolicBp = report.patient.diastolicBp.coerceIn(35L, 180L),
                heartRateBpm = report.patient.heartRateBpm.coerceIn(30L, 220L),
                bloodSugarMgDl = report.patient.bloodSugarMgDl.coerceIn(40L, 600L),
                cholesterolMgDl = report.patient.cholesterolMgDl.coerceIn(80L, 500L),
                spo2Percent = report.patient.spo2Percent.coerceIn(70L, 100L),
                bmi = (round(report.bmi * 10.0) / 10.0).coerceIn(5.0, 90.0),
                organScores = organScoreMap,
                summaryNote = report.summaryNote.trim().take(400),
                createdAt = System.currentTimeMillis(),
            )
            screeningDao.insert(ScreeningEntity.fromDomain(record))
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteScreening(screeningId: String): Result<Unit> {
        return try {
            require(screeningId.isNotBlank()) { "ID riwayat tidak valid." }
            screeningDao.deleteById(screeningId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
