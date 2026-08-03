package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.Advance
import com.example.data.model.Attendance
import com.example.data.model.Worker
import com.example.data.repository.WorkerRepository
import com.example.data.repository.WorkerSalarySummary
import com.example.util.NepaliFormatter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkerViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val workerRepository = WorkerRepository(db.workerDao(), db.attendanceDao(), db.advanceDao())

    val searchQuery = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val workers: StateFlow<List<Worker>> = searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            workerRepository.allWorkers
        } else {
            workerRepository.searchWorkers(query)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val selectedWorkerId = MutableStateFlow<Long?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedWorkerSummary: StateFlow<WorkerSalarySummary?> = selectedWorkerId.flatMapLatest { id ->
        if (id == null) flowOf(null)
        else workerRepository.getWorkerSalarySummary(id)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        null
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedWorkerAttendance: StateFlow<List<Attendance>> = selectedWorkerId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else workerRepository.getAttendanceForWorker(id)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    @OptIn(ExperimentalCoroutinesApi::class)
    val selectedWorkerAdvances: StateFlow<List<Advance>> = selectedWorkerId.flatMapLatest { id ->
        if (id == null) flowOf(emptyList())
        else workerRepository.getAdvancesForWorker(id)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    fun addWorker(name: String, workType: String, dailyWage: Double, remarks: String) {
        viewModelScope.launch {
            if (name.isNotBlank() && dailyWage > 0) {
                val worker = Worker(
                    name = name.trim(),
                    workType = workType.ifBlank { "मिस्त्री" },
                    dailyWage = dailyWage,
                    remarks = remarks.trim()
                )
                workerRepository.insertWorker(worker)
            }
        }
    }

    fun updateWorker(worker: Worker) {
        viewModelScope.launch {
            workerRepository.updateWorker(worker)
        }
    }

    fun deleteWorker(worker: Worker) {
        viewModelScope.launch {
            workerRepository.deleteWorker(worker)
        }
    }

    fun markAttendance(workerId: Long, date: String, status: String) {
        viewModelScope.launch {
            val dayValue = when (status) {
                "PRESENT" -> 1.0
                "HALF_DAY" -> 0.5
                else -> 0.0
            }
            val attendance = Attendance(
                workerId = workerId,
                date = date.ifBlank { NepaliFormatter.getCurrentDate() },
                status = status,
                dayValue = dayValue
            )
            workerRepository.recordAttendance(attendance)
        }
    }

    fun addAdvance(workerId: Long, date: String, amount: Double, remarks: String) {
        viewModelScope.launch {
            if (amount > 0) {
                val advance = Advance(
                    workerId = workerId,
                    date = date.ifBlank { NepaliFormatter.getCurrentDate() },
                    amount = amount,
                    remarks = remarks.trim()
                )
                workerRepository.addAdvance(advance)
            }
        }
    }

    fun deleteAdvance(advanceId: Long) {
        viewModelScope.launch {
            workerRepository.deleteAdvance(advanceId)
        }
    }

    fun selectWorker(id: Long?) {
        selectedWorkerId.value = id
    }
}
