package com.money.management.app.presentation.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.money.management.app.domain.model.BudgetProgress
import com.money.management.app.presentation.common.*
import com.money.management.app.presentation.ui.theme.GreenPositive
import com.money.management.app.presentation.ui.theme.RedNegative

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(viewModel: BudgetViewModel, onNavigateBack: () -> Unit) {
    val listState by viewModel.listState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(formState.isSuccess) {
        if (formState.isSuccess) { showDialog = false; viewModel.resetForm() }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Budget Bulanan", fontWeight = FontWeight.Bold) }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }, containerColor = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Add, null, tint = Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = listState) {
                is BudgetListState.Loading -> FullScreenLoading()
                is BudgetListState.Error -> FullScreenError(state.message) { viewModel.loadBudgets() }
                is BudgetListState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item { SectionHeader(title = "Tracking Budget Kategori") }

                        if (state.budgets.isEmpty()) {
                            item {
                                EmptyState(
                                    emoji = "📊",
                                    message = "Belum ada budget yang ditetapkan.\nBuat budget per kategori untuk mengontrol pengeluaran!",
                                    actionLabel = "Buat Budget",
                                    onAction = { showDialog = true }
                                )
                            }
                        } else {
                            items(state.budgets) { progress ->
                                BudgetProgressCard(progress = progress)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AddBudgetDialog(
            formState = formState,
            onDismiss = { showDialog = false; viewModel.resetForm() },
            onSave = { viewModel.saveBudget() },
            onUpdateAmount = { viewModel.updateForm(amount = it) },
            onUpdateCategory = { viewModel.updateForm(categoryId = it) },
            onUpdateStartDate = { viewModel.updateForm(startDate = it) },
            onUpdateEndDate = { viewModel.updateForm(endDate = it) }
        )
    }
}

@Composable
fun BudgetProgressCard(progress: BudgetProgress) {
    val percentage = (progress.percentage.toFloat() / 100f).coerceIn(0f, 1f)
    val isExceeded = progress.exceededLimit
    val progressColor = when {
        isExceeded -> RedNegative
        percentage > 0.8f -> MaterialTheme.colorScheme.tertiary
        else -> GreenPositive
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    progress.budget.category?.color?.let { ColorDot(it, 10) }
                    Text(
                        text = progress.budget.category?.name ?: "Kategori",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                if (isExceeded) {
                    Icon(Icons.Default.Warning, null, tint = RedNegative, modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(12.dp))

            LinearProgressIndicator(
                progress = { percentage },
                modifier = Modifier.fillMaxWidth().height(10.dp),
                color = progressColor,
                trackColor = progressColor.copy(alpha = 0.15f),
                strokeCap = StrokeCap.Round
            )

            Spacer(Modifier.height(10.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = "Terpakai: ${progress.spentAmount.toRupiah()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isExceeded) RedNegative else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Limit: ${progress.budget.amount.toRupiah()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isExceeded) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "⚠️ Budget melebihi limit sebesar ${(progress.spentAmount - progress.budget.amount).toRupiah()}!",
                    style = MaterialTheme.typography.labelSmall,
                    color = RedNegative,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBudgetDialog(
    formState: BudgetFormState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onUpdateAmount: (String) -> Unit,
    onUpdateCategory: (String) -> Unit,
    onUpdateStartDate: (String) -> Unit,
    onUpdateEndDate: (String) -> Unit
) {
    val categories = listOf(
        "3a388b1f-e8b9-4a0b-9dfd-26f634bcbf98" to "Makanan",
        "b6b19a16-6512-4c28-98e6-d922f5c7c2d9" to "Transport",
        "a8385bb5-3f30-4e3a-96e0-47cbefd73bd1" to "Tagihan",
        "c39db5c5-23c2-402a-bf39-44585c5dc968" to "Belanja",
        "d19b7d56-c2ba-4475-b6d8-795a28cb7df0" to "Hiburan",
        "2c286dc5-91db-47b8-80f0-8c2901db78ea" to "Kesehatan"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Buat Budget", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Kategori", style = MaterialTheme.typography.labelSmall)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories.size) { idx ->
                        val (id, name) = categories[idx]
                        FilterChip(selected = formState.categoryId == id, onClick = { onUpdateCategory(id) }, label = { Text(name, fontSize = 11.sp) })
                    }
                }
                OutlinedTextField(value = formState.amount, onValueChange = onUpdateAmount, label = { Text("Limit Budget (Rp)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = formState.startDate, onValueChange = onUpdateStartDate, label = { Text("Mulai (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("2026-05-01") })
                OutlinedTextField(value = formState.endDate, onValueChange = onUpdateEndDate, label = { Text("Selesai (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("2026-05-31") })
                if (formState.error != null) Text(formState.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
            }
        },
        confirmButton = {
            Button(onClick = onSave, enabled = !formState.isLoading) {
                if (formState.isLoading) CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                else Text("Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
