package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val age: Long,
    val gender: String,
    val bloodType: String,
    val heightCm: Double,
    val weightKg: Double,
    val systolicBp: Long,
    val diastolicBp: Long,
    val heartRateBpm: Long,
    val bloodSugarMgDl: Long,
    val cholesterolMgDl: Long,
    val spo2Percent: Long,
    val notes: String,
    val createdAt: Long,
    val updatedAt: Long,
) {
    fun toDomain(): PatientRecord = PatientRecord(
        id = id,
        fullName = fullName,
        age = age,
        gender = gender,
        bloodType = bloodType,
        heightCm = heightCm,
        weightKg = weightKg,
        systolicBp = systolicBp,
        diastolicBp = diastolicBp,
        heartRateBpm = heartRateBpm,
        bloodSugarMgDl = bloodSugarMgDl,
        cholesterolMgDl = cholesterolMgDl,
        spo2Percent = spo2Percent,
        notes = notes,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    companion object {
        fun fromDomain(record: PatientRecord): PatientEntity = PatientEntity(
            id = record.id,
            fullName = record.fullName,
            age = record.age,
            gender = record.gender,
            bloodType = record.bloodType,
            heightCm = record.heightCm,
            weightKg = record.weightKg,
            systolicBp = record.systolicBp,
            diastolicBp = record.diastolicBp,
            heartRateBpm = record.heartRateBpm,
            bloodSugarMgDl = record.bloodSugarMgDl,
            cholesterolMgDl = record.cholesterolMgDl,
            spo2Percent = record.spo2Percent,
            notes = record.notes,
            createdAt = record.createdAt,
            updatedAt = record.updatedAt,
        )
    }
}

@Entity(tableName = "screenings")
data class ScreeningEntity(
    @PrimaryKey val id: String,
    val patientId: String,
    val patientName: String,
    val overallScore: Long,
    val overallStatus: String,
    val optimalCount: Long,
    val sedangCount: Long,
    val perhatianCount: Long,
    val systolicBp: Long,
    val diastolicBp: Long,
    val heartRateBpm: Long,
    val bloodSugarMgDl: Long,
    val cholesterolMgDl: Long,
    val spo2Percent: Long,
    val bmi: Double,
    val organScoresSerialized: String,
    val summaryNote: String,
    val createdAt: Long,
) {
    fun toDomain(): ScreeningRecord = ScreeningRecord(
        id = id,
        patientId = patientId,
        patientName = patientName,
        overallScore = overallScore,
        overallStatus = overallStatus,
        optimalCount = optimalCount,
        sedangCount = sedangCount,
        perhatianCount = perhatianCount,
        systolicBp = systolicBp,
        diastolicBp = diastolicBp,
        heartRateBpm = heartRateBpm,
        bloodSugarMgDl = bloodSugarMgDl,
        cholesterolMgDl = cholesterolMgDl,
        spo2Percent = spo2Percent,
        bmi = bmi,
        organScores = deserializeScores(organScoresSerialized),
        summaryNote = summaryNote,
        createdAt = createdAt,
    )

    companion object {
        fun fromDomain(record: ScreeningRecord): ScreeningEntity = ScreeningEntity(
            id = record.id,
            patientId = record.patientId,
            patientName = record.patientName,
            overallScore = record.overallScore,
            overallStatus = record.overallStatus,
            optimalCount = record.optimalCount,
            sedangCount = record.sedangCount,
            perhatianCount = record.perhatianCount,
            systolicBp = record.systolicBp,
            diastolicBp = record.diastolicBp,
            heartRateBpm = record.heartRateBpm,
            bloodSugarMgDl = record.bloodSugarMgDl,
            cholesterolMgDl = record.cholesterolMgDl,
            spo2Percent = record.spo2Percent,
            bmi = record.bmi,
            organScoresSerialized = serializeScores(record.organScores),
            summaryNote = record.summaryNote,
            createdAt = record.createdAt,
        )

        private fun serializeScores(scores: Map<String, Long>): String =
            scores.entries.joinToString(",") { "${it.key}:${it.value}" }

        private fun deserializeScores(raw: String): Map<String, Long> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(",").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val key = parts[0].trim()
                    val score = parts[1].trim().toLongOrNull()
                    if (key.isNotEmpty() && score != null) key to score else null
                } else {
                    null
                }
            }.toMap()
        }
    }
}

@Dao
interface PatientDao {
    @Query("SELECT * FROM patients ORDER BY updatedAt DESC")
    fun observeAll(): Flow<List<PatientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(patient: PatientEntity)

    @Query("DELETE FROM patients WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface ScreeningDao {
    @Query("SELECT * FROM screenings ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ScreeningEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(screening: ScreeningEntity)

    @Query("DELETE FROM screenings WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Database(
    entities = [PatientEntity::class, ScreeningEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class BioScanDatabase : RoomDatabase() {
    abstract fun patientDao(): PatientDao
    abstract fun screeningDao(): ScreeningDao

    companion object {
        @Volatile
        private var INSTANCE: BioScanDatabase? = null

        fun getInstance(context: Context): BioScanDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    BioScanDatabase::class.java,
                    "bioscan_local.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
