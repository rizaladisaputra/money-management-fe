package com.money.management.app.presentation.saving

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.money.management.app.domain.model.SavingGoal
import com.money.management.app.domain.model.SavingSimulation
import com.money.management.app.presentation.common.*
import com.money.management.app.presentation.ui.theme.GreenPositive

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavingGoalScreen(viewModel: SavingGoalViewModel, onNavigateBack: () -> Unit) {
    val listState by viewModel.listState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    val addSavingsState by viewModel.addSavingsState.collectAsState()
    val simulation by viewModel.simulation.collectAsState()

    var showCreateDialog by remember { mutableStateOf(false) }
    var showAddSavingsDialog by remember { mutableStateOf(false) }
    var selectedGoalId by remember { mutableStateOf("") }
    var showSimulationSheet by remember { mutableStateOf(false) }

    LaunchedEffect(formState.isSuccess) { if (formState.isSuccess) { showCreateDialog = false; viewModel.resetForm() } }
    LaunchedEffect(addSavingsState.isSuccess) { if (addSavingsState.isSuccess) { showAddSavingsDialog = false; viewModel.resetAddSavings() } }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Target Tabungan", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showCreateDialog = true }, containerColor = GreenPositive) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = listState) {
                is SavingListState.Loading -> FullScreenLoading()
                is SavingListState.Error -> FullScreenError(state.message) { viewModel.loadGoals() }
                is SavingListState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item { SectionHeader("Target Tabungan Aktif") }
                        if (state.goals.isEmpty()) {
                            item {
                                EmptyState(
                                    emoji = "🎯",
                                    message = "Belum ada target tabungan.\nBuat target dan mulai menabung!",
                                    actionLabel = "Buat Target",
                                    onAction = { showCreateDialog = true }
                                )
                            }
                        } else {
                            items(state.goals, key = { it.id }) { goal ->
                                SavingGoalCard(
                                    goal = goal,
                                    onAddSavings = {
                                        selectedGoalId = goal.id
                                        viewModel.prepareAddSavings(goal.id)
                                        showAddSavingsDialog = true
                                    },
                                    onSimulate = {
                                        selectedGoalId = goal.id
                                        viewModel.loadSimulation(goal.id)
                                        showSimulationSheet = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Create Goal Dialog
    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false; viewModel.resetForm() },
            title = { Text("Buat Target Tabungan", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = formState.name, onValueChange = { viewModel.updateForm(name = it) },
                        label = { Text("Nama Target (misal: Beli Motor)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = formState.targetAmount, onValueChange = { viewModel.updateForm(targetAmount = it) },
                        label = { Text("Jumlah Target (Rp)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    OutlinedTextField(value = formState.deadline, onValueChange = { viewModel.updateForm(deadline = it) },
                        label = { Text("Target Selesai (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    if (formState.error != null) Text(formState.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.saveGoal() }, enabled = !formState.isLoading) {
                    if (formState.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    else Text("Simpan")
                }
            },
            dismissButton = { TextButton(onClick = { showCreateDialog = false; viewModel.resetForm() }) { Text("Batal") } }
        )
    }

    // Add Savings Dialog
    if (showAddSavingsDialog) {
        AlertDialog(
            onDismissRequest = { showAddSavingsDialog = false; viewModel.resetAddSavings() },
            title = { Text("Tambah Tabungan", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(value = addSavingsState.amount, onValueChange = { viewModel.updateAddSavingsAmount(it) },
                        label = { Text("Jumlah Tabungan (Rp)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                    if (addSavingsState.error != null) Text(addSavingsState.error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.submitAddSavings() }, enabled = !addSavingsState.isLoading) {
                    if (addSavingsState.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                    else Text("Tambahkan")
                }
            },
            dismissButton = { TextButton(onClick = { showAddSavingsDialog = false; viewModel.resetAddSavings() }) { Text("Batal") } }
        )
    }

    // Simulation Bottom Sheet
    if (showSimulationSheet && simulation != null) {
        SimulationBottomSheet(simulation = simulation!!, onDismiss = { showSimulationSheet = false })
    }
}

@Composable
fun SavingGoalCard(goal: SavingGoal, onAddSavings: () -> Unit, onSimulate: () -> Unit) {
    val progress = if (goal.targetAmount > 0) (goal.currentAmount / goal.targetAmount).toFloat().coerceIn(0f, 1f) else 0f
    val isComplete = progress >= 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(shape = RoundedCornerShape(12.dp), color = GreenPositive.copy(alpha = 0.12f), modifier = Modifier.size(48.dp)) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Default.Savings, null, tint = GreenPositive)
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(goal.name, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyLarge)
                    Text("Deadline: ${goal.deadline.take(10)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (isComplete) {
                    Surface(shape = RoundedCornerShape(8.dp), color = GreenPositive.copy(alpha = 0.15f)) {
                        Text("✓ Tercapai", modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp), style = MaterialTheme.typography.labelSmall, color = GreenPositive, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = if (isComplete) GreenPositive else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )

            Spacer(Modifier.height(8.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${goal.currentAmount.toRupiah()} terkumpul", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Target: ${goal.targetAmount.toRupiah()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onSimulate, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                    Text("Simulasi", fontSize = 13.sp)
                }
                Button(onClick = onAddSavings, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = GreenPositive)) {
                    Text("Tambah", fontSize = 13.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulationBottomSheet(simulation: SavingSimulation, onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState()
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(modifier = Modifier.padding(24.dp).padding(bottom = 32.dp)) {
            Text("Simulasi Tabungan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Text(simulation.savingGoal.name, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            SimulationRow("Sisa waktu", "${simulation.monthsRemaining.toInt()} bulan")
            SimulationRow("Sisa menabung", (simulation.savingGoal.targetAmount - simulation.savingGoal.currentAmount).toRupiah())
            SimulationRow("Nabung per bulan", simulation.requiredMonthlySavings.toRupiah())
            SimulationRow("Nabung per minggu", simulation.requiredWeeklySavings.toRupiah())
            Spacer(Modifier.height(20.dp))
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) { Text("Tutup") }
        }
    }
}

@Composable
private fun SimulationRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.SemiBold)
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
}
