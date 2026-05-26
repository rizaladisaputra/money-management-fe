package com.money.management.app.presentation.salary

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.money.management.app.domain.model.Salary
import com.money.management.app.presentation.common.*
import com.money.management.app.presentation.ui.theme.GreenPositive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SalaryScreen(
    viewModel: SalaryViewModel,
    onNavigateBack: () -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    // Navigate away after successful save
    LaunchedEffect(formState.isSuccess) {
        if (formState.isSuccess) {
            showAddDialog = false
            viewModel.resetForm()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Manajemen Gaji", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.Add, "Kembali") // Use back arrow icon in real project
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Gaji", tint = Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = listState) {
                is SalaryListState.Loading -> FullScreenLoading()
                is SalaryListState.Error -> FullScreenError(state.message) { viewModel.loadSalaries() }
                is SalaryListState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Prediction Cards
                        item {
                            Text(
                                "Prediksi Pendapatan",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StatCard(
                                    label = "Bulan Ini",
                                    value = state.currentMonthPrediction.toRupiah(),
                                    valueColor = GreenPositive,
                                    modifier = Modifier.weight(1f)
                                )
                                StatCard(
                                    label = "Bulan Depan",
                                    value = state.nextMonthPrediction.toRupiah(),
                                    valueColor = GreenPositive,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            SectionHeader(
                                title = "Riwayat Gaji",
                                actionLabel = "${state.salaries.size} entri"
                            )
                        }

                        if (state.salaries.isEmpty()) {
                            item {
                                EmptyState(
                                    emoji = "💰",
                                    message = "Belum ada data gaji.\nTambahkan gaji pertama Anda!",
                                    actionLabel = "Tambah Gaji",
                                    onAction = { showAddDialog = true }
                                )
                            }
                        } else {
                            items(state.salaries, key = { it.id }) { salary ->
                                SalaryCard(salary = salary, onDelete = { viewModel.deleteSalary(salary.id) })
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Salary Bottom Sheet Dialog
    if (showAddDialog) {
        AddSalaryDialog(
            formState = formState,
            onDismiss = {
                showAddDialog = false
                viewModel.resetForm()
            },
            onSave = { viewModel.saveSalary() },
            onUpdateAmount = { viewModel.updateForm(amount = it) },
            onUpdateType = { viewModel.updateForm(type = it) },
            onUpdateSource = { viewModel.updateForm(source = it) },
            onUpdateDate = { viewModel.updateForm(receivedDate = it) }
        )
    }
}

@Composable
fun SalaryCard(salary: Salary, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon badge
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = GreenPositive.copy(alpha = 0.12f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(Icons.Default.TrendingUp, null, tint = GreenPositive)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = salary.source,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "${if (salary.type == "FIXED") "Tetap" else "Freelance"} · ${salary.receivedDate.take(10)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = salary.amount.toRupiah(),
                    fontWeight = FontWeight.Bold,
                    color = GreenPositive,
                    fontSize = 14.sp
                )
                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddSalaryDialog(
    formState: SalaryFormState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onUpdateAmount: (String) -> Unit,
    onUpdateType: (String) -> Unit,
    onUpdateSource: (String) -> Unit,
    onUpdateDate: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Gaji", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = formState.amount,
                    onValueChange = onUpdateAmount,
                    label = { Text("Jumlah Gaji (Rp)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = formState.source,
                    onValueChange = onUpdateSource,
                    label = { Text("Sumber (Nama Perusahaan / Proyek)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                // Type selector
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("FIXED" to "Tetap", "FREELANCE" to "Freelance").forEach { (value, label) ->
                        FilterChip(
                            selected = formState.type == value,
                            onClick = { onUpdateType(value) },
                            label = { Text(label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = formState.receivedDate,
                    onValueChange = onUpdateDate,
                    label = { Text("Tanggal Terima (YYYY-MM-DD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("2026-05-25") }
                )
                if (formState.error != null) {
                    Text(formState.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onSave,
                enabled = !formState.isLoading
            ) {
                if (formState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("Simpan")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}
