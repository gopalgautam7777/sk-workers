package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Advance
import com.example.data.model.Attendance
import androidx.compose.material.icons.filled.Edit
import com.example.ui.components.EditMistryBottomSheet
import com.example.ui.viewmodel.ReportViewModel
import com.example.ui.viewmodel.WorkerViewModel
import com.example.util.NepaliFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerDetailScreen(
    workerId: Long,
    viewModel: WorkerViewModel,
    reportViewModel: ReportViewModel,
    onBack: () -> Unit,
    showAttendanceModalInitially: Boolean = false,
    showAdvanceModalInitially: Boolean = false
) {
    val context = LocalContext.current

    LaunchedEffect(workerId) {
        viewModel.selectWorker(workerId)
    }

    val summary by viewModel.selectedWorkerSummary.collectAsStateWithLifecycle()
    val attendances by viewModel.selectedWorkerAttendance.collectAsStateWithLifecycle()
    val advances by viewModel.selectedWorkerAdvances.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showMarkAttendanceDialog by remember { mutableStateOf(showAttendanceModalInitially) }
    var showAddAdvanceDialog by remember { mutableStateOf(showAdvanceModalInitially) }
    var showEditWorkerSheet by remember { mutableStateOf(false) }

    val tabs = listOf("हाजिरी", "पेस्की", "तलब हिसाब", "बाँकी तलब")

    if (summary == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("लोड हुँदैछ...")
        }
        return
    }

    val worker = summary!!.worker

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = worker.name, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditWorkerSheet = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Worker", tint = Color.White)
                    }
                    IconButton(onClick = {
                        reportViewModel.exportAndShareWorkerPdf(context, worker)
                    }) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF Report", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Worker Summary Header Card
            Card(
                shape = RoundedCornerShape(0.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "कामको प्रकार: ${worker.workType}",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "दैनिक ज्याला: ${NepaliFormatter.formatMoney(worker.dailyWage)}",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "बाँकी तलब",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = NepaliFormatter.formatMoney(summary!!.remainingSalary),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (summary!!.remainingSalary > 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                            )
                        }
                    }
                }
            }

            // 4 Profile Tabs
            TabRow(selectedTabIndex = selectedTabIndex) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(text = title, fontWeight = FontWeight.Bold) }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> AttendanceTab(
                    attendances = attendances,
                    onMarkAttendanceClick = { showMarkAttendanceDialog = true }
                )
                1 -> AdvanceTab(
                    advances = advances,
                    onAddAdvanceClick = { showAddAdvanceDialog = true },
                    onDeleteAdvance = { id -> viewModel.deleteAdvance(id) }
                )
                2 -> SalaryCalculationTab(summary = summary!!)
                3 -> BalanceSummaryTab(
                    summary = summary!!,
                    onAddAdvanceClick = { showAddAdvanceDialog = true }
                )
            }
        }
    }

    if (showMarkAttendanceDialog) {
        MarkAttendanceDialog(
            workerName = worker.name,
            onDismiss = { showMarkAttendanceDialog = false },
            onSave = { date, status ->
                viewModel.markAttendance(workerId, date, status)
                showMarkAttendanceDialog = false
            }
        )
    }

    if (showAddAdvanceDialog) {
        AddAdvanceDialog(
            workerName = worker.name,
            onDismiss = { showAddAdvanceDialog = false },
            onSave = { date, amount, remarks ->
                viewModel.addAdvance(workerId, date, amount, remarks)
                showAddAdvanceDialog = false
            }
        )
    }

    if (showEditWorkerSheet) {
        EditMistryBottomSheet(
            worker = worker,
            onDismiss = { showEditWorkerSheet = false },
            onUpdate = { updatedWorker ->
                viewModel.updateWorker(updatedWorker)
                showEditWorkerSheet = false
            }
        )
    }
}

@Composable
private fun AttendanceTab(
    attendances: List<Attendance>,
    onMarkAttendanceClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = onMarkAttendanceClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("हाजिरी जनाउनुहोस् (Mark Attendance)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (attendances.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("कुनै हाजिरी रेकर्ड छैन।", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(attendances) { att ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CalendarMonth,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = att.date,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = when (att.status) {
                                            "PRESENT" -> "१.० दिन (Full Day)"
                                            "HALF_DAY" -> "०.५ दिन (Half Day)"
                                            else -> "० दिन (Absent)"
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            val (statusText, statusBg, statusTextColor) = when (att.status) {
                                "PRESENT" -> Triple("उपस्थित", Color(0xFFE8F5E9), Color(0xFF2E7D32))
                                "HALF_DAY" -> Triple("आधा दिन", Color(0xFFFFF3E0), Color(0xFFE65100))
                                else -> Triple("अनुपस्थित", Color(0xFFFFEBEE), Color(0xFFC62828))
                            }

                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = statusBg,
                                modifier = Modifier.padding(4.dp)
                            ) {
                                Text(
                                    text = statusText,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusTextColor,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdvanceTab(
    advances: List<Advance>,
    onAddAdvanceClick: () -> Unit,
    onDeleteAdvance: (Long) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = onAddAdvanceClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Add, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("पेस्की रकम थप्नुहोस् (Give Advance)")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (advances.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("कुनै पेस्की दिइएको छैन।", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(advances) { adv ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = adv.date,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = NepaliFormatter.formatMoney(adv.amount),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFC62828)
                                )
                                if (adv.remarks.isNotBlank()) {
                                    Text(
                                        text = adv.remarks,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            IconButton(onClick = { onDeleteAdvance(adv.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SalaryCalculationTab(summary: com.example.data.repository.WorkerSalarySummary) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text(
                    text = "स्वतः तलब गणना सूत्र (Formula)",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "काम गरेको दिन × दैनिक ज्याला - जम्मा पेस्की = बाँकी तलब",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(16.dp))

                CalcDetailRow(label = "जम्मा काम गरेको दिन", value = "${summary.totalDays} दिन")
                CalcDetailRow(label = "दैनिक ज्याला दर", value = NepaliFormatter.formatMoney(summary.worker.dailyWage))
                CalcDetailRow(
                    label = "जम्मा कमाएको तलब",
                    value = NepaliFormatter.formatMoney(summary.totalEarnedWage),
                    isBold = true
                )
                Spacer(modifier = Modifier.height(10.dp))
                CalcDetailRow(
                    label = "Minus (-) जम्मा पेस्की",
                    value = NepaliFormatter.formatMoney(summary.totalAdvance),
                    color = Color(0xFFC62828)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "= दिन बाँकी तलब",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = NepaliFormatter.formatMoney(summary.remainingSalary),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BalanceSummaryTab(
    summary: com.example.data.repository.WorkerSalarySummary,
    onAddAdvanceClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "मिस्त्रीको बाँकी तलब विवरण",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = NepaliFormatter.formatMoney(summary.remainingSalary),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (summary.remainingSalary > 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                )
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = if (summary.remainingSalary > 0)
                        "मिस्त्रीलाई ${NepaliFormatter.formatMoney(summary.remainingSalary)} दिन बाँकी छ।"
                    else
                        "मिस्त्रीको कुनै तलब बाँकी छैन।",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onAddAdvanceClick,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.AttachMoney, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("पेस्की/फरफारक रकम थप्नुहोस्")
        }
    }
}

@Composable
private fun CalcDetailRow(
    label: String,
    value: String,
    isBold: Boolean = false,
    color: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = if (color != Color.Unspecified) color else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun MarkAttendanceDialog(
    workerName: String,
    onDismiss: () -> Unit,
    onSave: (date: String, status: String) -> Unit
) {
    var dateText by remember { mutableStateOf(NepaliFormatter.getCurrentDate()) }
    var selectedStatus by remember { mutableStateOf("PRESENT") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "$workerName - हाजिरी",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("मिति (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
                Text("उपस्थिति स्थिति छान्नुहोस्:", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusOptionButton(
                        label = "उपस्थित",
                        isSelected = selectedStatus == "PRESENT",
                        selectedBg = Color(0xFFE8F5E9),
                        selectedText = Color(0xFF1B5E20),
                        onClick = { selectedStatus = "PRESENT" },
                        modifier = Modifier.weight(1f)
                    )
                    StatusOptionButton(
                        label = "आधा दिन",
                        isSelected = selectedStatus == "HALF_DAY",
                        selectedBg = Color(0xFFFFF3E0),
                        selectedText = Color(0xFFE65100),
                        onClick = { selectedStatus = "HALF_DAY" },
                        modifier = Modifier.weight(1f)
                    )
                    StatusOptionButton(
                        label = "अनुपस्थित",
                        isSelected = selectedStatus == "ABSENT",
                        selectedBg = Color(0xFFFFEBEE),
                        selectedText = Color(0xFFC62828),
                        onClick = { selectedStatus = "ABSENT" },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("रद्द") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(dateText, selectedStatus) },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("सुरक्षित गर्नुहोस्")
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusOptionButton(
    label: String,
    isSelected: Boolean,
    selectedBg: Color,
    selectedText: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) selectedBg else MaterialTheme.colorScheme.surfaceVariant,
        onClick = onClick,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) selectedText else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AddAdvanceDialog(
    workerName: String,
    onDismiss: () -> Unit,
    onSave: (date: String, amount: Double, remarks: String) -> Unit
) {
    var dateText by remember { mutableStateOf(NepaliFormatter.getCurrentDate()) }
    var amountText by remember { mutableStateOf("") }
    var remarks by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "$workerName - पेस्की दिनुहोस्",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = dateText,
                    onValueChange = { dateText = it },
                    label = { Text("मिति (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("पेस्की रकम (रु.) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("टिप्पणी / कारण") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("रद्द") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountText.toDoubleOrNull() ?: 0.0
                            if (amt > 0) onSave(dateText, amt, remarks)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Text("सुरक्षित गर्नुहोस्")
                    }
                }
            }
        }
    }
}
