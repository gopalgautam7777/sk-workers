package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.viewmodel.ReportType
import com.example.ui.viewmodel.ReportViewModel
import com.example.util.NepaliFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportScreen(
    viewModel: ReportViewModel
) {
    val context = LocalContext.current
    val selectedType by viewModel.selectedReportType.collectAsStateWithLifecycle()

    val workers by viewModel.workers.collectAsStateWithLifecycle()
    val attendances by viewModel.attendances.collectAsStateWithLifecycle()
    val advances by viewModel.advances.collectAsStateWithLifecycle()
    val workRecords by viewModel.workRecords.collectAsStateWithLifecycle()
    val payments by viewModel.payments.collectAsStateWithLifecycle()

    val reportTypes = ReportType.values()

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Scrollable Report Tabs
            ScrollableTabRow(
                selectedTabIndex = selectedType.ordinal,
                edgePadding = 16.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                reportTypes.forEach { type ->
                    Tab(
                        selected = selectedType == type,
                        onClick = { viewModel.selectedReportType.value = type },
                        text = {
                            Text(
                                text = type.titleNepali,
                                fontWeight = if (selectedType == type) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // PDF Export Banner Action
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedType.titleNepali,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "PDF Export, Print तथा Share गर्न उपलब्ध छ।",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                    Button(
                        onClick = { viewModel.exportAndShareWorkPaymentPdf(context) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("export_pdf_btn")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("PDF Export")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Display selected report details
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp)
            ) {
                when (selectedType) {
                    ReportType.WORKER -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(workers) { w ->
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(w.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                            Text("प्रकार: ${w.workType}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(NepaliFormatter.formatMoney(w.dailyWage), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                            IconButton(onClick = { viewModel.exportAndShareWorkerPdf(context, w) }) {
                                                Icon(Icons.Default.Share, contentDescription = "Share", tint = MaterialTheme.colorScheme.primary)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    ReportType.ATTENDANCE -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(attendances) { att ->
                                ReportItemRow(
                                    title = "हाजिरी - ${att.date}",
                                    subtitle = "Worker ID: ${att.workerId} | ${att.status}",
                                    amount = "${att.dayValue} दिन",
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    ReportType.ADVANCE -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(advances) { adv ->
                                ReportItemRow(
                                    title = "पेस्की - ${adv.date}",
                                    subtitle = adv.remarks.ifEmpty { "Worker ID: ${adv.workerId}" },
                                    amount = NepaliFormatter.formatMoney(adv.amount),
                                    color = Color(0xFFC62828)
                                )
                            }
                        }
                    }

                    ReportType.SALARY -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(workers) { w ->
                                val wAtts = attendances.filter { it.workerId == w.id }
                                val wAdvs = advances.filter { it.workerId == w.id }
                                var days = 0.0
                                wAtts.forEach {
                                    if (it.status == "PRESENT") days += 1.0
                                    else if (it.status == "HALF_DAY") days += 0.5
                                }
                                val earned = days * w.dailyWage
                                val advSum = wAdvs.sumOf { it.amount }
                                val rem = earned - advSum

                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text(w.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("काम दिन: $days दिन | कमाएको ज्याला: ${NepaliFormatter.formatMoney(earned)}", fontSize = 13.sp)
                                        Text("पेस्की: ${NepaliFormatter.formatMoney(advSum)} | बाँकी तलब: ${NepaliFormatter.formatMoney(rem)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }

                    ReportType.WORK -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(workRecords) { work ->
                                ReportItemRow(
                                    title = "${work.date} - ${work.workName}",
                                    subtitle = "${work.quantity} ${work.unit} @ ${work.rate}",
                                    amount = NepaliFormatter.formatMoney(work.totalAmount),
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }

                    ReportType.PAYMENT -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(payments) { p ->
                                ReportItemRow(
                                    title = "प्राप्त भुक्तानी - ${p.date}",
                                    subtitle = p.remarks.ifEmpty { "प्राप्त रकम" },
                                    amount = NepaliFormatter.formatMoney(p.amount),
                                    color = Color(0xFF2E7D32)
                                )
                            }
                        }
                    }

                    ReportType.MONTHLY -> {
                        val totalWork = workRecords.sumOf { it.totalAmount }
                        val totalPay = payments.sumOf { it.amount }
                        val remaining = totalWork - totalPay

                        Column {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(18.dp)) {
                                    Text("मासिक तथा समग्र वित्तीय सारांश", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text("जम्मा कामको रकम: ${NepaliFormatter.formatMoney(totalWork)}", fontSize = 14.sp)
                                    Text("जम्मा प्राप्त रकम: ${NepaliFormatter.formatMoney(totalPay)}", fontSize = 14.sp, color = Color(0xFF2E7D32))
                                    Text("लिन बाँकी रकम: ${NepaliFormatter.formatMoney(remaining)}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFC62828))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportItemRow(
    title: String,
    subtitle: String,
    amount: String,
    color: Color
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(subtitle, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(amount, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        }
    }
}
