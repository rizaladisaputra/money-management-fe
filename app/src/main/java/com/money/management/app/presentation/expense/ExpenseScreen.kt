package com.money.management.app.presentation.expense

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.money.management.app.domain.model.Transaction
import com.money.management.app.presentation.common.*
import com.money.management.app.presentation.ui.theme.RedNegative

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    viewModel: ExpenseViewModel,
    onNavigateBack: () -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val formState by viewModel.formState.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }

    LaunchedEffect(formState.isSuccess) {
        if (formState.isSuccess) {
            showAddDialog = false
            viewModel.resetForm()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengeluaran", fontWeight = FontWeight.Bold) }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = MaterialTheme.colorScheme.error
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pengeluaran", tint = Color.White)
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = listState) {
                is ExpenseListState.Loading -> FullScreenLoading()
                is ExpenseListState.Error -> FullScreenError(state.message) { viewModel.loadExpenses() }
                is ExpenseListState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            // Total expense card
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = RedNegative.copy(alpha = 0.1f))
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        "Total Pengeluaran",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        state.totalExpense.toRupiah(),
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 28.sp
                                        ),
                                        color = RedNegative
                                    )
                                    Text(
                                        "${state.transactions.size} transaksi tercatat",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        item { SectionHeader(title = "Daftar Pengeluaran") }

                        if (state.transactions.isEmpty()) {
                            item {
                                EmptyState(
                                    emoji = "🛒",
                                    message = "Belum ada data pengeluaran",
                                    actionLabel = "Catat Pengeluaran",
                                    onAction = { showAddDialog = true }
                                )
                            }
                        } else {
                            items(state.transactions, key = { it.id }) { tx ->
                                ExpenseTransactionCard(
                                    transaction = tx,
                                    onDelete = { viewModel.deleteExpense(tx.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddExpenseDialog(
            formState = formState,
            onDismiss = { showAddDialog = false; viewModel.resetForm() },
            onSave = { viewModel.saveExpense() },
            onUpdateAmount = { viewModel.updateForm(amount = it) },
            onUpdateRecipient = { viewModel.updateForm(recipient = it) },
            onUpdateDescription = { viewModel.updateForm(description = it) },
            onUpdateDate = { viewModel.updateForm(date = it) },
            onUpdateCategory = { viewModel.updateForm(categoryId = it) }
        )
    }
}

@Composable
fun ExpenseTransactionCard(transaction: Transaction, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = RedNegative.copy(alpha = 0.1f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                    Icon(Icons.Default.ShoppingCart, null, tint = RedNegative)
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.description.ifBlank { transaction.category?.name ?: "Pengeluaran" },
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = "${transaction.category?.name ?: "—"} · ${transaction.date.take(10)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "-${transaction.amount.toRupiah()}",
                    fontWeight = FontWeight.Bold,
                    color = RedNegative,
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
fun AddExpenseDialog(
    formState: ExpenseFormState,
    onDismiss: () -> Unit,
    onSave: () -> Unit,
    onUpdateAmount: (String) -> Unit,
    onUpdateRecipient: (String) -> Unit,
    onUpdateDescription: (String) -> Unit,
    onUpdateDate: (String) -> Unit,
    onUpdateCategory: (String) -> Unit
) {
    // Hardcoded common expense category IDs from seed.sql
    val categories = listOf(
        "3a388b1f-e8b9-4a0b-9dfd-26f634bcbf98" to "Makanan & Minuman",
        "b6b19a16-6512-4c28-98e6-d922f5c7c2d9" to "Transportasi",
        "a8385bb5-3f30-4e3a-96e0-47cbefd73bd1" to "Tagihan & Utilitas",
        "c39db5c5-23c2-402a-bf39-44585c5dc968" to "Belanja",
        "d19b7d56-c2ba-4475-b6d8-795a28cb7df0" to "Hiburan",
        "2c286dc5-91db-47b8-80f0-8c2901db78ea" to "Kesehatan",
        "e11bc9ca-2d1d-4eb8-b99b-0cb938dc8ae3" to "Pendidikan",
        "8f386bc5-df8d-4e9b-bf72-88776655ccee" to "Lain-lain"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat Pengeluaran", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = formState.amount,
                    onValueChange = onUpdateAmount,
                    label = { Text("Jumlah (Rp)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                // Category chips (scrollable row)
                Text("Kategori", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories.size) { idx ->
                        val (id, name) = categories[idx]
                        FilterChip(
                            selected = formState.categoryId == id,
                            onClick = { onUpdateCategory(id) },
                            label = { Text(name, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = formState.recipient,
                    onValueChange = onUpdateRecipient,
                    label = { Text("Dibayar ke (opsional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = formState.description,
                    onValueChange = onUpdateDescription,
                    label = { Text("Keterangan (opsional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = formState.date,
                    onValueChange = onUpdateDate,
                    label = { Text("Tanggal (YYYY-MM-DD)") },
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
            Button(onClick = onSave, enabled = !formState.isLoading) {
                if (formState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color.White)
                } else { Text("Simpan") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}
