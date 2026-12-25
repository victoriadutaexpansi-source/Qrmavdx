package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Height
import androidx.compose.material.icons.outlined.MonitorWeight
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.HealthScoringEngine
import com.example.data.PatientFormDraft
import com.example.data.PatientRecord
import com.example.data.UiState
import com.example.ui.theme.BioTeal
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OptimalGreen
import com.example.ui.theme.PerhatianCoral
import com.example.ui.theme.SedangAmber

@Composable
fun PatientLayerScreen(
    patientsState: UiState<List<PatientRecord>>,
    draft: PatientFormDraft,
    isSaving: Boolean,
    onDraftChange: ((PatientFormDraft) -> PatientFormDraft) -> Unit,
    onNewPatient: () -> Unit,
    onSelectPatient: (PatientRecord) -> Unit,
    onDeletePatient: (PatientRecord) -> Unit,
    onSaveAndProceed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var patientPendingDelete by remember { mutableStateOf<PatientRecord?>(null) }

    val heightVal = draft.heightCm.replace(',', '.').toDoubleOrNull() ?: 170.0
    val weightVal = draft.weightKg.replace(',', '.').toDoubleOrNull() ?: 65.0
    val liveBmi = weightVal / ((heightVal / 100.0).coerceAtLeast(0.5).let { it * it })
    val bmiCategory = HealthScoringEngine.classifyBmi(liveBmi)
    val bmiColor = when {
        liveBmi in 18.5..24.9 -> OptimalGreen
        liveBmi in 25.0..29.9 || liveBmi in 16.5..18.4 -> SedangAmber
        else -> PerhatianCoral
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        val isWide = maxWidth >= 560.dp
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1320.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Saved Patients Switcher
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column {
                            Text(
                                text = "LAYER 1 • DATA PASIEN",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricCyan,
                            )
                            Text(
                                text = "Profil & Parameter Vital",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Surface(
                            onClick = onNewPatient,
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.testTag("new_patient_button"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Add,
                                    contentDescription = "Tambah pasien baru",
                                    tint = ElectricCyan,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Baru",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ElectricCyan,
                                )
                            }
                        }
                    }

                    when (patientsState) {
                        is UiState.Loading -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 8.dp),
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = ElectricCyan,
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Memuat daftar pasien tersimpan...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        is UiState.Error -> {
                            Text(
                                text = patientsState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                            )
                        }
                        is UiState.Success -> {
                            if (patientsState.data.isNotEmpty()) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(patientsState.data, key = { it.id }) { patient ->
                                        val isSelected = draft.editingPatientId == patient.id
                                        SavedPatientChip(
                                            patient = patient,
                                            isSelected = isSelected,
                                            onClick = { onSelectPatient(patient) },
                                            onDelete = { patientPendingDelete = patient },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Responsive 2-column web dashboard grid for landscape vs stacked on compact portrait
            item {
                val identityCard: @Composable () -> Unit = {
                    FormSectionCard(
                        title = "Identitas Pasien",
                        subtitle = if (draft.editingPatientId == null) "Mode input pasien baru" else "Memperbarui profil pasien terpilih",
                    ) {
                        ClinicalTextField(
                            value = draft.fullName,
                            onValueChange = { v -> onDraftChange { it.copy(fullName = v.take(100)) } },
                            label = "Nama Lengkap",
                            placeholder = "Contoh: Budi Santoso",
                            leadingIcon = Icons.Outlined.PersonOutline,
                            testTag = "patient_name_input",
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ClinicalTextField(
                                value = draft.age,
                                onValueChange = { v -> onDraftChange { it.copy(age = v.filter(Char::isDigit).take(3)) } },
                                label = "Usia (th)",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_age_input",
                            )
                            Column(modifier = Modifier.weight(1.6f)) {
                                Text(
                                    text = "Jenis Kelamin",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(bottom = 4.dp),
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Laki-laki", "Perempuan").forEach { g ->
                                        FilterChip(
                                            selected = draft.gender == g,
                                            onClick = { onDraftChange { it.copy(gender = g) } },
                                            label = {
                                                Text(
                                                    text = if (g == "Laki-laki") "Pria" else "Wanita",
                                                    style = MaterialTheme.typography.bodySmall,
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = ElectricCyan,
                                            ),
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }

                        Column {
                            Text(
                                text = "Golongan Darah",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 4.dp),
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(listOf("A", "B", "AB", "O", "Tidak diketahui")) { bt ->
                                    FilterChip(
                                        selected = draft.bloodType == bt,
                                        onClick = { onDraftChange { it.copy(bloodType = bt) } },
                                        label = {
                                            Text(
                                                text = if (bt == "Tidak diketahui") "Lainnya" else bt,
                                                style = MaterialTheme.typography.labelMedium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = BioTeal,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                val anthroCard: @Composable () -> Unit = {
                    FormSectionCard(
                        title = "Antropometri & IMT",
                        subtitle = "Perhitungan IMT (BMI) otomatis real-time",
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ClinicalTextField(
                                value = draft.heightCm,
                                onValueChange = { v -> onDraftChange { it.copy(heightCm = v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5)) } },
                                label = "Tinggi (cm)",
                                keyboardType = KeyboardType.Decimal,
                                leadingIcon = Icons.Outlined.Height,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_height_input",
                            )
                            ClinicalTextField(
                                value = draft.weightKg,
                                onValueChange = { v -> onDraftChange { it.copy(weightKg = v.filter { c -> c.isDigit() || c == '.' || c == ',' }.take(5)) } },
                                label = "Berat (kg)",
                                keyboardType = KeyboardType.Decimal,
                                leadingIcon = Icons.Outlined.MonitorWeight,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_weight_input",
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = bmiColor.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, bmiColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text(
                                        text = "INDEKS MASSA TUBUH (IMT)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = bmiCategory,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = bmiColor,
                                    )
                                }
                                Text(
                                    text = "%.1f".format(liveBmi),
                                    style = MaterialTheme.typography.displayMedium,
                                    color = bmiColor,
                                )
                            }
                        }
                    }
                }

                val vitalsCard: @Composable () -> Unit = {
                    FormSectionCard(
                        title = "Tanda Vital & Parameter Lab",
                        subtitle = "Dasar pemindaian kondisi 12 organ real-time",
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ClinicalTextField(
                                value = draft.systolicBp,
                                onValueChange = { v -> onDraftChange { it.copy(systolicBp = v.filter(Char::isDigit).take(3)) } },
                                label = "Sistolik (mmHg)",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_systolic_input",
                            )
                            ClinicalTextField(
                                value = draft.diastolicBp,
                                onValueChange = { v -> onDraftChange { it.copy(diastolicBp = v.filter(Char::isDigit).take(3)) } },
                                label = "Diastolik (mmHg)",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_diastolic_input",
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ClinicalTextField(
                                value = draft.heartRateBpm,
                                onValueChange = { v -> onDraftChange { it.copy(heartRateBpm = v.filter(Char::isDigit).take(3)) } },
                                label = "Nadi (bpm)",
                                keyboardType = KeyboardType.Number,
                                leadingIcon = Icons.Outlined.FavoriteBorder,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_hr_input",
                            )
                            ClinicalTextField(
                                value = draft.spo2Percent,
                                onValueChange = { v -> onDraftChange { it.copy(spo2Percent = v.filter(Char::isDigit).take(3)) } },
                                label = "SpO2 (%)",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_spo2_input",
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            ClinicalTextField(
                                value = draft.bloodSugarMgDl,
                                onValueChange = { v -> onDraftChange { it.copy(bloodSugarMgDl = v.filter(Char::isDigit).take(3)) } },
                                label = "Gula Darah (mg/dL)",
                                keyboardType = KeyboardType.Number,
                                leadingIcon = Icons.Outlined.Bloodtype,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_sugar_input",
                            )
                            ClinicalTextField(
                                value = draft.cholesterolMgDl,
                                onValueChange = { v -> onDraftChange { it.copy(cholesterolMgDl = v.filter(Char::isDigit).take(3)) } },
                                label = "Kolesterol (mg/dL)",
                                keyboardType = KeyboardType.Number,
                                modifier = Modifier.weight(1f),
                                testTag = "patient_chol_input",
                            )
                        }

                        ClinicalTextField(
                            value = draft.notes,
                            onValueChange = { v -> onDraftChange { it.copy(notes = v.take(500)) } },
                            label = "Catatan / Keluhan (Opsional)",
                            placeholder = "Contoh: pemeriksaan rutin, riwayat hipertensi keluarga",
                            singleLine = false,
                            minLines = 2,
                            testTag = "patient_notes_input",
                        )
                    }
                }

                val submitButton: @Composable () -> Unit = {
                    Button(
                        onClick = onSaveAndProceed,
                        enabled = !isSaving,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ElectricCyan,
                            contentColor = Color(0xFF001F25),
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("save_and_scan_button"),
                    ) {
                        if (isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.5.dp,
                                color = Color(0xFF001F25),
                            )
                            Spacer(Modifier.width(10.dp))
                            Text("Menyimpan Data...", style = MaterialTheme.typography.labelLarge)
                        } else {
                            Text(
                                text = stringResource(R.string.action_save_and_scan),
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            identityCard()
                            anthroCard()
                        }
                        Column(
                            modifier = Modifier.weight(1.05f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            vitalsCard()
                            submitButton()
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        identityCard()
                        anthroCard()
                        vitalsCard()
                        submitButton()
                    }
                }
                Spacer(Modifier.height(14.dp))
            }
        }
    }

    if (patientPendingDelete != null) {
        val target = patientPendingDelete!!
        AlertDialog(
            onDismissRequest = { patientPendingDelete = null },
            title = { Text("Hapus Data Pasien?") },
            text = { Text("Profil ${target.fullName} akan dihapus permanen dari akun Anda.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeletePatient(target)
                        patientPendingDelete = null
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = PerhatianCoral)
                }
            },
            dismissButton = {
                TextButton(onClick = { patientPendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun SavedPatientChip(
    patient: PatientRecord,
    isSelected: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val initials = patient.fullName.split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "P" }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) ElectricCyan else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(start = 10.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) ElectricCyan.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = initials,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (isSelected) ElectricCyan else MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.widthIn(max = 135.dp)) {
                Text(
                    text = patient.fullName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${patient.age} th • Gol ${patient.bloodType}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "Hapus ${patient.fullName}",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun FormSectionCard(
    title: String,
    subtitle: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            content()
        }
    }
}

@Composable
private fun ClinicalTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    singleLine: Boolean = true,
    minLines: Int = 1,
    testTag: String = "",
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder) }) else null,
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = ElectricCyan.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp),
                )
            }
        } else null,
        singleLine = singleLine,
        minLines = minLines,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = ElectricCyan,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            focusedLabelColor = ElectricCyan,
            cursorColor = ElectricCyan,
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f),
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier),
    )
}
