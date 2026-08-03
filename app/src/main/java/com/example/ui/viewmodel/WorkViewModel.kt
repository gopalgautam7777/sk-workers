package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.db.AppDatabase
import com.example.data.model.WorkRecord
import com.example.data.repository.WorkRepository
import com.example.util.NepaliFormatter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class WorkViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    val workRepository = WorkRepository(db.workRecordDao())

    val searchQuery = MutableStateFlow("")

    @OptIn(ExperimentalCoroutinesApi::class)
    val workRecords: StateFlow<List<WorkRecord>> = searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            workRepository.allWorkRecords
        } else {
            workRepository.searchWorkRecords(query)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val totalWorkAmount: StateFlow<Double> = workRepository.totalWorkAmount.flatMapLatest { amount ->
        kotlinx.coroutines.flow.flowOf(amount ?: 0.0)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        0.0
    )

    fun addWorkRecord(
        date: String,
        workName: String,
        unit: String,
        quantity: Double,
        rate: Double,
        remarks: String
    ) {
        viewModelScope.launch {
            if (workName.isNotBlank() && quantity > 0 && rate > 0) {
                val total = quantity * rate
                val record = WorkRecord(
                    date = date.ifBlank { NepaliFormatter.getCurrentDate() },
                    workName = workName.trim(),
                    unit = unit,
                    quantity = quantity,
                    rate = rate,
                    totalAmount = total,
                    remarks = remarks.trim()
                )
                workRepository.insertWorkRecord(record)
            }
        }
    }

    fun updateWorkRecord(workRecord: WorkRecord) {
        viewModelScope.launch {
            val updated = workRecord.copy(totalAmount = workRecord.quantity * workRecord.rate)
            workRepository.updateWorkRecord(updated)
        }
    }

    fun deleteWorkRecord(workRecord: WorkRecord) {
        viewModelScope.launch {
            workRepository.deleteWorkRecord(workRecord)
        }
    }
}
