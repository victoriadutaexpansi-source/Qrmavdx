package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLayer
import com.example.data.BioScanRepository
import com.example.data.HealthScoringEngine
import com.example.data.HealthStatus
import com.example.data.OrganCatalog
import com.example.data.PatientFormDraft
import com.example.data.PatientRecord
import com.example.data.ScreeningRecord
import com.example.data.ScreeningReport
import com.example.data.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ScanPhase {
    IDLE,
    SCANNING,
    COMPLETED,
}

class BioScanViewModel(
    private val repository: BioScanRepository,
) : ViewModel() {

    val patientsState: StateFlow<UiState<List<PatientRecord>>> = repository.observePatients()
        .map<List<PatientRecord>, UiState<List<PatientRecord>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing patients", error)
            emit(UiState.Error(error.message ?: "Gagal memuat data pasien."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    val screeningsState: StateFlow<UiState<List<ScreeningRecord>>> = repository.observeScreenings()
        .map<List<ScreeningRecord>, UiState<List<ScreeningRecord>>> { UiState.Success(it) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "Error observing screenings", error)
            emit(UiState.Error(error.message ?: "Gagal memuat riwayat pemindaian."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
            initialValue = UiState.Loading,
        )

    private val _currentLayer = MutableStateFlow(AppLayer.PATIENT)
    val currentLayer: StateFlow<AppLayer> = _currentLayer.asStateFlow()

    private val _formDraft = MutableStateFlow(PatientFormDraft())
    val formDraft: StateFlow<PatientFormDraft> = _formDraft.asStateFlow()

    private val _activePatient = MutableStateFlow(
        PatientRecord(
            fullName = "Pasien Baru",
            age = 30L,
            gender = "Laki-laki",
            bloodType = "O",
            heightCm = 170.0,
            weightKg = 65.0,
            systolicBp = 118L,
            diastolicBp = 78L,
            heartRateBpm = 72L,
            bloodSugarMgDl = 95L,
            cholesterolMgDl = 178L,
            spo2Percent = 98L,
        )
    )
    val activePatient: StateFlow<PatientRecord> = _activePatient.asStateFlow()

    private val _currentReport = MutableStateFlow(HealthScoringEngine.evaluate(_activePatient.value))
    val currentReport: StateFlow<ScreeningReport> = _currentReport.asStateFlow()

    private val _scanPhase = MutableStateFlow(ScanPhase.IDLE)
    val scanPhase: StateFlow<ScanPhase> = _scanPhase.asStateFlow()

    private val _scanProgress = MutableStateFlow(0f)
    val scanProgress: StateFlow<Float> = _scanProgress.asStateFlow()

    private val _scannedOrganIds = MutableStateFlow<Set<String>>(emptySet())
    val scannedOrganIds: StateFlow<Set<String>> = _scannedOrganIds.asStateFlow()

    private val _selectedOrganId = MutableStateFlow("heart")
    val selectedOrganId: StateFlow<String> = _selectedOrganId.asStateFlow()

    private val _resultsFilter = MutableStateFlow<HealthStatus?>(null)
    val resultsFilter: StateFlow<HealthStatus?> = _resultsFilter.asStateFlow()

    private val _historyFilter = MutableStateFlow<HealthStatus?>(null)
    val historyFilter: StateFlow<HealthStatus?> = _historyFilter.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    private var scanJob: Job? = null

    fun selectLayer(layer: AppLayer) {
        _currentLayer.value = layer
    }

    fun clearMessage() {
        _userMessage.value = null
    }

    fun updateDraft(transform: (PatientFormDraft) -> PatientFormDraft) {
        _formDraft.update(transform)
    }

    fun startNewPatient() {
        _formDraft.value = PatientFormDraft()
    }

    fun selectSavedPatient(patient: PatientRecord) {
        _formDraft.value = PatientFormDraft(
            editingPatientId = patient.id,
            existingCreatedAt = patient.createdAt,
            fullName = patient.fullName,
            age = patient.age.toString(),
            gender = patient.gender,
            bloodType = patient.bloodType,
            heightCm = if (patient.heightCm % 1.0 == 0.0) patient.heightCm.toInt().toString() else "%.1f".format(patient.heightCm),
            weightKg = if (patient.weightKg % 1.0 == 0.0) patient.weightKg.toInt().toString() else "%.1f".format(patient.weightKg),
            systolicBp = patient.systolicBp.toString(),
            diastolicBp = patient.diastolicBp.toString(),
            heartRateBpm = patient.heartRateBpm.toString(),
            bloodSugarMgDl = patient.bloodSugarMgDl.toString(),
            cholesterolMgDl = patient.cholesterolMgDl.toString(),
            spo2Percent = patient.spo2Percent.toString(),
            notes = patient.notes,
        )
        applyActivePatient(patient)
    }

    private fun applyActivePatient(patient: PatientRecord) {
        _activePatient.value = patient
        _currentReport.value = HealthScoringEngine.evaluate(patient)
        resetScan()
    }

    fun savePatientAndProceedToScan() {
        val draft = _formDraft.value
        val name = draft.fullName.trim()
        val age = draft.age.toLongOrNull()
        val height = draft.heightCm.replace(',', '.').toDoubleOrNull()
        val weight = draft.weightKg.replace(',', '.').toDoubleOrNull()
        val sys = draft.systolicBp.toLongOrNull()
        val dia = draft.diastolicBp.toLongOrNull()
        val hr = draft.heartRateBpm.toLongOrNull()
        val sugar = draft.bloodSugarMgDl.toLongOrNull()
        val chol = draft.cholesterolMgDl.toLongOrNull()
        val spo2 = draft.spo2Percent.toLongOrNull()

        val validationError = when {
            name.isEmpty() -> "Nama lengkap pasien wajib diisi."
            name.length > 100 -> "Nama pasien maksimal 100 karakter."
            age == null || age !in 1L..130L -> "Usia harus antara 1–130 tahun."
            height == null || height !in 50.0..260.0 -> "Tinggi badan harus antara 50–260 cm."
            weight == null || weight !in 10.0..350.0 -> "Berat badan harus antara 10–350 kg."
            sys == null || sys !in 60L..260L -> "Tekanan darah sistolik harus 60–260 mmHg."
            dia == null || dia !in 35L..180L -> "Tekanan darah diastolik harus 35–180 mmHg."
            hr == null || hr !in 30L..220L -> "Detak jantung harus 30–220 bpm."
            sugar == null || sugar !in 40L..600L -> "Gula darah harus 40–600 mg/dL."
            chol == null || chol !in 80L..500L -> "Kolesterol total harus 80–500 mg/dL."
            spo2 == null || spo2 !in 70L..100L -> "Saturasi SpO2 harus 70–100%."
            draft.notes.length > 500 -> "Catatan medis maksimal 500 karakter."
            else -> null
        }

        if (validationError != null) {
            _userMessage.value = validationError
            return
        }

        val patientToSave = PatientRecord(
            id = draft.editingPatientId.orEmpty(),
            fullName = name,
            age = age!!,
            gender = draft.gender,
            bloodType = draft.bloodType,
            heightCm = height!!,
            weightKg = weight!!,
            systolicBp = sys!!,
            diastolicBp = dia!!,
            heartRateBpm = hr!!,
            bloodSugarMgDl = sugar!!,
            cholesterolMgDl = chol!!,
            spo2Percent = spo2!!,
            notes = draft.notes.trim(),
            createdAt = draft.existingCreatedAt ?: System.currentTimeMillis(),
        )

        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.savePatient(patientToSave)
            _isSaving.value = false
            result.onSuccess { saved ->
                selectSavedPatient(saved)
                _userMessage.value = "Data pasien ${saved.fullName} tersimpan."
                _currentLayer.value = AppLayer.ANALYSIS
            }.onFailure { err ->
                _userMessage.value = err.localizedMessage ?: "Gagal menyimpan data pasien."
            }
        }
    }

    fun deletePatient(patient: PatientRecord) {
        if (patient.id.isBlank()) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deletePatient(patient.id)
            _isSaving.value = false
            result.onSuccess {
                if (_formDraft.value.editingPatientId == patient.id) {
                    _formDraft.value = PatientFormDraft()
                }
                _userMessage.value = "Data pasien ${patient.fullName} dihapus."
            }.onFailure { err ->
                _userMessage.value = err.localizedMessage ?: "Gagal menghapus pasien."
            }
        }
    }

    fun selectOrgan(organId: String) {
        _selectedOrganId.value = organId
    }

    fun startFullBodyScan() {
        scanJob?.cancel()
        _scanPhase.value = ScanPhase.SCANNING
        _scanProgress.value = 0f
        _scannedOrganIds.value = emptySet()

        scanJob = viewModelScope.launch {
            val orderedOrgans = OrganCatalog.ALL_ORGANS.sortedBy { it.scanOrder }
            val totalSteps = 100
            for (step in 1..totalSteps) {
                delay(42L)
                val progress = step / totalSteps.toFloat()
                _scanProgress.value = progress

                val beamY = -0.95f + progress * 1.95f
                val revealed = orderedOrgans
                    .filter { it.y <= beamY + 0.05f }
                    .map { it.id }
                    .toSet()

                val newlyScanned = revealed - _scannedOrganIds.value
                if (newlyScanned.isNotEmpty()) {
                    _selectedOrganId.value = newlyScanned.first()
                }
                _scannedOrganIds.value = revealed
            }
            _scannedOrganIds.value = orderedOrgans.map { it.id }.toSet()
            _scanPhase.value = ScanPhase.COMPLETED
            _userMessage.value = "Pemindaian 12 organ selesai! Lihat detail di layer Hasil."
        }
    }

    fun resetScan() {
        scanJob?.cancel()
        _scanPhase.value = ScanPhase.IDLE
        _scanProgress.value = 0f
        _scannedOrganIds.value = emptySet()
    }

    fun setResultsFilter(status: HealthStatus?) {
        _resultsFilter.value = status
    }

    fun setHistoryFilter(status: HealthStatus?) {
        _historyFilter.value = status
    }

    fun saveCurrentScreeningToHistory() {
        val report = _currentReport.value
        if (report.patient.fullName.isBlank()) {
            _userMessage.value = "Lengkapi data pasien terlebih dahulu."
            return
        }
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.saveScreening(report)
            _isSaving.value = false
            result.onSuccess {
                _userMessage.value = "Hasil pemindaian berhasil disimpan ke Riwayat."
            }.onFailure { err ->
                _userMessage.value = err.localizedMessage ?: "Gagal menyimpan riwayat pemindaian."
            }
        }
    }

    fun deleteScreening(record: ScreeningRecord) {
        if (record.id.isBlank()) return
        viewModelScope.launch {
            _isSaving.value = true
            val result = repository.deleteScreening(record.id)
            _isSaving.value = false
            result.onSuccess {
                _userMessage.value = "Riwayat pemindaian dihapus."
            }.onFailure { err ->
                _userMessage.value = err.localizedMessage ?: "Gagal menghapus riwayat."
            }
        }
    }

    fun buildShareSummaryText(): String {
        val report = _currentReport.value
        val builder = StringBuilder()
        builder.appendLine("=== Ringkasan BioScan 3D ===")
        builder.appendLine("Pasien: ${report.patient.fullName} (${report.patient.age} th, ${report.patient.gender})")
        builder.appendLine("Skor Kesehatan: ${report.overallScore}/100 (${report.overallStatus.label})")
        builder.appendLine("Optimal: ${report.optimalCount} • Sedang: ${report.sedangCount} • Perhatian: ${report.perhatianCount}")
        builder.appendLine("Vital: TD ${report.patient.systolicBp}/${report.patient.diastolicBp} mmHg | Nadi ${report.patient.heartRateBpm} bpm | SpO2 ${report.patient.spo2Percent}% | Gula ${report.patient.bloodSugarMgDl} mg/dL | Kolesterol ${report.patient.cholesterolMgDl} mg/dL | IMT ${"%.1f".format(report.bmi)} (${report.bmiCategory})")
        builder.appendLine()
        builder.appendLine("Detail 12 Organ:")
        report.evaluations.forEach { eval ->
            builder.appendLine("- ${eval.organ.nameId}: ${eval.score}/100 (${eval.status.label})")
        }
        builder.appendLine()
        builder.append("Catatan: Simulasi edukasi kesehatan, bukan diagnosis medis resmi.")
        return builder.toString()
    }

    override fun onCleared() {
        super.onCleared()
        scanJob?.cancel()
    }

    companion object {
        private const val TAG = "BioScanVM"
        private const val STOP_TIMEOUT_MS = 5000L
    }
}
