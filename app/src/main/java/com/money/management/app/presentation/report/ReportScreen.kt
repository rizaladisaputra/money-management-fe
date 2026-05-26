package com.money.management.app.presentation.report

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.money.management.app.domain.model.CategorySummary
import com.money.management.app.domain.model.FinancialReport
import com.money.management.app.presentation.common.*
import com.money.management.app.presentation.ui.theme.GreenPositive
import com.money.management.app.presentation.ui.theme.RedNegative
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(viewModel: ReportViewModel, onNavigateBack: () -> Unit) {
    val reportState by viewModel.reportState.collectAsState()
    val startDate by viewModel.startDate.collectAsState()
    val endDate by viewModel.endDate.collectAsState()
    val isExporting by viewModel.isExporting.collectAsState()
    val context = LocalContext.current

    var showFilterSheet by remember { mutableStateOf(false) }
    var localStart by remember { mutableStateOf(startDate) }
    var localEnd by remember { mutableStateOf(endDate) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Keuangan", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { showFilterSheet = true }) {
                        Icon(Icons.Default.Download, "Filter")
                    }
                }
            )
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val state = reportState) {
                is ReportState.Idle, ReportState.Loading -> FullScreenLoading()
                is ReportState.Error -> FullScreenError(state.message) { viewModel.loadReport() }
                is ReportState.Success -> ReportContent(
                    report = state.report,
                    startDate = startDate,
                    endDate = endDate,
                    isExporting = isExporting,
                    onExportPdf = {
                        viewModel.exportPdf { bytes ->
                            bytes?.let { saveAndOpenFile(context, it, "laporan.pdf", "application/pdf") }
                                ?: Toast.makeText(context, "Gagal ekspor PDF", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onExportExcel = {
                        viewModel.exportExcel { bytes ->
                            bytes?.let { saveAndOpenFile(context, it, "laporan.xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") }
                                ?: Toast.makeText(context, "Gagal ekspor Excel", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onFilterClick = { showFilterSheet = true }
                )
            }
        }
    }

    if (showFilterSheet) {
        ModalBottomSheet(onDismissRequest = { showFilterSheet = false }) {
            Column(modifier = Modifier.padding(24.dp).padding(bottom = 32.dp)) {
                Text("Filter Periode", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = localStart, onValueChange = { localStart = it },
                    label = { Text("Dari (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = localEnd, onValueChange = { localEnd = it },
                    label = { Text("Sampai (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        viewModel.setStartDate(localStart)
                        viewModel.setEndDate(localEnd)
                        viewModel.loadReport()
                        showFilterSheet = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Tampilkan Laporan") }
            }
        }
    }
}

@Composable
private fun ReportContent(
    report: FinancialReport,
    startDate: String,
    endDate: String,
    isExporting: Boolean,
    onExportPdf: () -> Unit,
    onExportExcel: () -> Unit,
    onFilterClick: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            // Period info
            Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Periode Laporan", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("$startDate  →  $endDate", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                    }
                    TextButton(onClick = onFilterClick) { Text("Ubah") }
                }
            }
        }

        item {
            // Summary cards
            Text("Ringkasan", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatCard(label = "Total Pemasukan", value = report.totalIncome.toRupiah(), valueColor = GreenPositive, modifier = Modifier.weight(1f))
                StatCard(label = "Total Pengeluaran", value = report.totalExpense.toRupiah(), valueColor = RedNegative, modifier = Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (report.netCashflow >= 0) GreenPositive.copy(alpha = 0.1f) else RedNegative.copy(alpha = 0.1f)
                )
            ) {
                Row(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Net Cashflow", fontWeight = FontWeight.SemiBold)
                    Text(
                        text = report.netCashflow.toRupiah(),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = if (report.netCashflow >= 0) GreenPositive else RedNegative
                    )
                }
            }
        }

        // Category breakdown
        if (report.expenseByCategory.isNotEmpty()) {
            item { SectionHeader(title = "Pengeluaran per Kategori") }
            items(report.expenseByCategory) { cat ->
                CategorySummaryRow(cat, report.totalExpense)
            }
        }

        // Export buttons
        item {
            SectionHeader(title = "Ekspor Laporan")
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isExporting
                ) {
                    Icon(Icons.Default.PictureAsPdf, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("PDF")
                }
                Button(
                    onClick = onExportExcel,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    enabled = !isExporting
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Default.TableChart, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Excel")
                    }
                }
            }
        }
    }
}

@Composable
private fun CategorySummaryRow(cat: CategorySummary, totalExpense: Double) {
    val ratio = if (totalExpense > 0) (cat.total / totalExpense).toFloat() else 0f
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    cat.categoryColor?.let { ColorDot(it) }
                    Text(cat.categoryName, fontWeight = FontWeight.SemiBold)
                }
                Text(cat.total.toRupiah(), fontWeight = FontWeight.Bold, color = RedNegative)
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier.fillMaxWidth().height(6.dp),
                color = RedNegative,
                trackColor = RedNegative.copy(alpha = 0.12f)
            )
            Spacer(Modifier.height(4.dp))
            Text("${(ratio * 100).toInt()}% dari total pengeluaran · ${cat.transactionCount} transaksi",
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

private fun saveAndOpenFile(context: Context, bytes: ByteArray, filename: String, mimeType: String) {
    val file = File(context.cacheDir, filename)
    file.writeBytes(bytes)
    val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, mimeType)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Buka $filename"))
}
