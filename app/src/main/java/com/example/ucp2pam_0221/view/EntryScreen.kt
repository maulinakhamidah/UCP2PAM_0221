package com.example.ucp2pam_0221.view

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0221.modeldata.DetailHewanForm
import com.example.ucp2pam_0221.modeldata.FormHewanUiState
import com.example.ucp2pam_0221.modeldata.StatusHewan
import com.example.ucp2pam_0221.viewmodel.EntryViewModel
import com.example.ucp2pam_0221.viewmodel.PenyediaViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun EntryHewanScreen(
    onNavigateBack: () -> Unit,
    onSavedSuccess: () -> Unit,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            TernakTopBar(
                title = "Tambah Hewan Ternak",
                canNavigateBack = true,
                onNavigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        HewanFormBody(
            uiState = viewModel.uiState,
            submitLabel = "Simpan Hewan",
            onValueChange = viewModel::updateForm,
            onSubmit = { viewModel.saveHewan(onSavedSuccess) },
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormBody(
    uiState: FormHewanUiState,
    submitLabel: String,
    onValueChange: (DetailHewanForm) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val form = uiState.form
    var showDatePicker by remember { mutableStateOf(false) }
    val jenisPresets = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam")

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val millis = datePickerState.selectedDateMillis
                        if (millis != null) {
                            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            onValueChange(form.copy(tanggalLahir = fmt.format(Date(millis))))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val errorToShow = uiState.submitError
                if (!errorToShow.isNullOrBlank()) {
                    ErrorBanner(message = errorToShow)
                }

                OutlinedTextField(
                    value = form.nama,
                    onValueChange = { onValueChange(form.copy(nama = it)) },
                    label = { Text("Nama Hewan *") },
                    placeholder = { Text("contoh: Sapi Limosin Unggul") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Pilih Jenis Cepat:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    jenisPresets.forEach { preset ->
                        FilterChip(
                            selected = form.jenis.equals(preset, ignoreCase = true),
                            onClick = { onValueChange(form.copy(jenis = preset)) },
                            label = { Text(preset) }
                        )
                    }
                }

                OutlinedTextField(
                    value = form.jenis,
                    onValueChange = { onValueChange(form.copy(jenis = it)) },
                    label = { Text("Jenis Hewan *") },
                    placeholder = { Text("contoh: Sapi / Kambing / Domba") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                val hargaNum = form.harga.trim().toIntOrNull()
                OutlinedTextField(
                    value = form.harga,
                    onValueChange = { raw ->
                        val digitsOnly = raw.filter { it.isDigit() }
                        onValueChange(form.copy(harga = digitsOnly))
                    },
                    label = { Text("Harga (Rupiah) *") },
                    placeholder = { Text("contoh: 22500000") },
                    supportingText = {
                        if (hargaNum != null && hargaNum > 0) {
                            Text("Terbaca: ${FormatUtils.formatRupiah(hargaNum)}")
                        } else {
                            Text("Masukkan angka harga lebih dari 0")
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = form.tanggalLahir,
                    onValueChange = { onValueChange(form.copy(tanggalLahir = it)) },
                    label = { Text("Tanggal Lahir (Opsional)") },
                    placeholder = { Text("YYYY-MM-DD") },
                    supportingText = { Text("Format YYYY-MM-DD atau tekan ikon kalender") },
                    trailingIcon = {
                        Row {
                            if (form.tanggalLahir.isNotEmpty()) {
                                IconButton(onClick = { onValueChange(form.copy(tanggalLahir = "")) }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Kosongkan tanggal")
                                }
                            }
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = "Pilih tanggal")
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Status Ternak",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StatusHewan.entries.forEach { st ->
                            FilterChip(
                                selected = form.status.equals(st.apiValue, ignoreCase = true),
                                onClick = { onValueChange(form.copy(status = st.apiValue)) },
                                label = { Text(st.label) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = onSubmit,
                    enabled = !uiState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Text(submitLabel, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
