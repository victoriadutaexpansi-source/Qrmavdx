package com.example.data

enum class HealthStatus(val label: String, val wireName: String) {
    OPTIMAL("Optimal", "OPTIMAL"),
    SEDANG("Sedang", "SEDANG"),
    PERHATIAN("Perhatian", "PERHATIAN");

    companion object {
        fun fromScore(score: Int): HealthStatus = when {
            score >= 80 -> OPTIMAL
            score >= 60 -> SEDANG
            else -> PERHATIAN
        }

        fun fromWire(raw: String?): HealthStatus =
            entries.firstOrNull { it.wireName.equals(raw, ignoreCase = true) } ?: SEDANG
    }
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AppLayer(val index: Int) {
    PATIENT(0),
    ANALYSIS(1),
    RESULTS(2),
    HISTORY(3),
}

data class PatientRecord(
    val id: String = "",
    val fullName: String = "",
    val age: Long = 30L,
    val gender: String = "Laki-laki",
    val bloodType: String = "O",
    val heightCm: Double = 170.0,
    val weightKg: Double = 65.0,
    val systolicBp: Long = 118L,
    val diastolicBp: Long = 78L,
    val heartRateBpm: Long = 72L,
    val bloodSugarMgDl: Long = 95L,
    val cholesterolMgDl: Long = 178L,
    val spo2Percent: Long = 98L,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val bmi: Double
        get() {
            val hMeters = (heightCm / 100.0).coerceAtLeast(0.5)
            return weightKg / (hMeters * hMeters)
        }
}

data class ScreeningRecord(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val overallScore: Long = 0L,
    val overallStatus: String = "SEDANG",
    val optimalCount: Long = 0L,
    val sedangCount: Long = 0L,
    val perhatianCount: Long = 0L,
    val systolicBp: Long = 120L,
    val diastolicBp: Long = 80L,
    val heartRateBpm: Long = 72L,
    val bloodSugarMgDl: Long = 95L,
    val cholesterolMgDl: Long = 180L,
    val spo2Percent: Long = 98L,
    val bmi: Double = 22.0,
    val organScores: Map<String, Long> = emptyMap(),
    val summaryNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
) {
    val statusEnum: HealthStatus
        get() = HealthStatus.fromWire(overallStatus)
}

data class OrganDefinition(
    val id: String,
    val nameId: String,
    val systemName: String,
    val x: Float,
    val y: Float,
    val z: Float,
    val radius: Float,
    val scanOrder: Int,
    val primaryVital: String,
    val shapeKind: OrganShapeKind,
    val gifResId: Int,
    val imageResId: Int,
)

enum class OrganShapeKind {
    BRAIN,
    LUNGS,
    HEART,
    LIVER,
    GALLBLADDER,
    SPLEEN,
    STOMACH,
    PANCREAS,
    KIDNEYS,
    INTESTINES,
    BLADDER,
    JOINTS,
}

data class OrganEvaluation(
    val organ: OrganDefinition,
    val score: Int,
    val status: HealthStatus,
    val metricReadout: String,
    val interpretation: String,
    val recommendation: String,
)

data class ScreeningReport(
    val patient: PatientRecord,
    val evaluations: List<OrganEvaluation>,
    val overallScore: Int,
    val overallStatus: HealthStatus,
    val optimalCount: Int,
    val sedangCount: Int,
    val perhatianCount: Int,
    val bmi: Double,
    val bmiCategory: String,
    val summaryNote: String,
)

data class PatientFormDraft(
    val editingPatientId: String? = null,
    val existingCreatedAt: Long? = null,
    val fullName: String = "",
    val age: String = "30",
    val gender: String = "Laki-laki",
    val bloodType: String = "O",
    val heightCm: String = "170",
    val weightKg: String = "65",
    val systolicBp: String = "118",
    val diastolicBp: String = "78",
    val heartRateBpm: String = "72",
    val bloodSugarMgDl: String = "95",
    val cholesterolMgDl: String = "178",
    val spo2Percent: String = "98",
    val notes: String = "",
)
