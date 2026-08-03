package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.Advance
import com.example.data.model.Attendance
import com.example.data.model.Payment
import com.example.data.model.WorkRecord
import com.example.data.model.Worker
import com.example.data.repository.PaymentRepository
import com.example.data.repository.WorkRepository
import com.example.data.repository.WorkerRepository
import com.example.util.PdfExporter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

enum class ReportType(val titleNepali: String) {
    WORKER("मिस्त्री रिपोर्ट"),
    ATTENDANCE("हाजिरी रिपोर्ट"),
    ADVANCE("पेस्की रिपोर्ट"),
    SALARY("तलब रिपोर्ट"),
    WORK("काम रिपोर्ट"),
    PAYMENT("भुक्तानी रिपोर्ट"),
    MONTHLY("मासिक रिपोर्ट")
}

class ReportViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val workerRepository = WorkerRepository(db.workerDao(), db.attendanceDao(), db.advanceDao())
    val workRepository = WorkRepository(db.workRecordDao())
    val paymentRepository = PaymentRepository(db.paymentDao())

    val selectedReportType = MutableStateFlow(ReportType.WORKER)

    val workers: StateFlow<List<Worker>> = workerRepository.allWorkers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val attendances: StateFlow<List<Attendance>> = workerRepository.getAllAttendance().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val advances: StateFlow<List<Advance>> = workerRepository.getAllAdvances().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val workRecords: StateFlow<List<WorkRecord>> = workRepository.allWorkRecords.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val payments: StateFlow<List<Payment>> = paymentRepository.allPayments.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun exportAndShareWorkPaymentPdf(context: Context) {
        viewModelScope.launch {
            val works = workRecords.value
            val pays = payments.value
            val totalWork = works.sumOf { it.totalAmount }
            val totalPay = pays.sumOf { it.amount }
            val remaining = totalWork - totalPay

            val pdfFile: File? = PdfExporter.generateWorkAndPaymentPdf(
                context = context,
                workRecords = works,
                payments = pays,
                totalWorkAmount = totalWork,
                totalPaymentReceived = totalPay,
                remainingDue = remaining
            )

            pdfFile?.let {
                PdfExporter.sharePdfFile(context, it)
            }
        }
    }

    fun exportAndShareWorkerPdf(context: Context, worker: Worker) {
        viewModelScope.launch {
            val atts = workerRepository.getAttendanceForWorker(worker.id).first()
            val advs = workerRepository.getAdvancesForWorker(worker.id).first()

            var totalDays = 0.0
            atts.forEach { a ->
                if (a.status == "PRESENT") totalDays += 1.0
                else if (a.status == "HALF_DAY") totalDays += 0.5
            }
            val earnedWage = totalDays * worker.dailyWage
            val totalAdv = advs.sumOf { it.amount }
            val remaining = earnedWage - totalAdv

            val file = PdfExporter.generateWorkerReportPdf(
                context = context,
                worker = worker,
                attendances = atts,
                advances = advs,
                totalDays = totalDays,
                earnedWage = earnedWage,
                totalAdvance = totalAdv,
                remainingSalary = remaining
            )

            file?.let {
                PdfExporter.sharePdfFile(context, it)
            }
        }
    }
}
