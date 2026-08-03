package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.AppSettings
import com.example.data.model.Attendance
import com.example.data.model.WorkRecord
import com.example.data.repository.PaymentRepository
import com.example.data.repository.SettingsRepository
import com.example.data.repository.WorkRepository
import com.example.data.repository.WorkerRepository
import com.example.util.NepaliFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardMetrics(
    val totalWorkers: Int = 0,
    val todayPresent: Int = 0,
    val todayWageExpense: Double = 0.0,
    val totalWorkAmount: Double = 0.0,
    val totalReceivedAmount: Double = 0.0,
    val remainingDueAmount: Double = 0.0, // (totalWorkAmount - totalReceivedAmount)
    val totalPendingSalary: Double = 0.0 // (Workers earned salary - advances)
)

data class ActivityItem(
    val title: String,
    val subtitle: String,
    val amount: String,
    val date: String,
    val isPositive: Boolean
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val workerRepository = WorkerRepository(db.workerDao(), db.attendanceDao(), db.advanceDao())
    val workRepository = WorkRepository(db.workRecordDao())
    val paymentRepository = PaymentRepository(db.paymentDao())
    val settingsRepository = SettingsRepository(db.appSettingsDao())

    val settings: StateFlow<AppSettings?> = settingsRepository.settings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        AppSettings()
    )

    private val todayDate = NepaliFormatter.getCurrentDate()

    private val workerStats = combine(
        workerRepository.workerCount,
        workerRepository.getTodayPresentCount(todayDate),
        workerRepository.getTodayWageExpense(todayDate)
    ) { count, present, todayWage ->
        Triple(count, present, todayWage)
    }

    private val financialStats = combine(
        workRepository.totalWorkAmount,
        paymentRepository.totalPaymentReceived,
        workerRepository.getTotalPendingSalaryAll()
    ) { workAmt, receivedAmt, pendingSalary ->
        Triple(workAmt ?: 0.0, receivedAmt ?: 0.0, pendingSalary)
    }

    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(
        workerStats,
        financialStats
    ) { wStats, fStats ->
        DashboardMetrics(
            totalWorkers = wStats.first,
            todayPresent = wStats.second,
            todayWageExpense = wStats.third,
            totalWorkAmount = fStats.first,
            totalReceivedAmount = fStats.second,
            remainingDueAmount = fStats.first - fStats.second,
            totalPendingSalary = fStats.third
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        DashboardMetrics()
    )

    val recentActivities: StateFlow<List<ActivityItem>> = combine(
        workRepository.allWorkRecords,
        paymentRepository.allPayments,
        workerRepository.getAllAdvances()
    ) { works, payments, advances ->
        val list = mutableListOf<ActivityItem>()

        works.take(5).forEach { w ->
            list.add(
                ActivityItem(
                    title = "काम: ${w.workName}",
                    subtitle = "${w.quantity} ${w.unit} @ ${w.rate}",
                    amount = NepaliFormatter.formatMoney(w.totalAmount),
                    date = w.date,
                    isPositive = true
                )
            )
        }

        payments.take(5).forEach { p ->
            list.add(
                ActivityItem(
                    title = "भुक्तानी प्राप्त",
                    subtitle = p.remarks.ifEmpty { "ग्राहकबाट भुक्तानी" },
                    amount = NepaliFormatter.formatMoney(p.amount),
                    date = p.date,
                    isPositive = true
                )
            )
        }

        advances.take(5).forEach { a ->
            list.add(
                ActivityItem(
                    title = "मिस्त्री पेस्की",
                    subtitle = a.remarks.ifEmpty { "पेस्की दिइएको" },
                    amount = NepaliFormatter.formatMoney(a.amount),
                    date = a.date,
                    isPositive = false
                )
            )
        }

        list.sortedByDescending { it.date }.take(10)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun toggleDarkMode(current: Boolean) {
        viewModelScope.launch {
            val currentSettings = settings.value ?: AppSettings()
            settingsRepository.updateSettings(currentSettings.copy(isDarkMode = !current))
        }
    }
}
