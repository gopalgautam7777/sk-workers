package com.example.data.repository

import com.example.data.dao.WorkRecordDao
import com.example.data.model.WorkRecord
import kotlinx.coroutines.flow.Flow

class WorkRepository(private val workRecordDao: WorkRecordDao) {
    val allWorkRecords: Flow<List<WorkRecord>> = workRecordDao.getAllWorkRecords()
    val totalWorkAmount: Flow<Double?> = workRecordDao.getTotalWorkAmount()

    fun searchWorkRecords(query: String): Flow<List<WorkRecord>> =
        workRecordDao.searchWorkRecords(query)

    suspend fun insertWorkRecord(workRecord: WorkRecord): Long =
        workRecordDao.insertWorkRecord(workRecord)

    suspend fun updateWorkRecord(workRecord: WorkRecord) =
        workRecordDao.updateWorkRecord(workRecord)

    suspend fun deleteWorkRecord(workRecord: WorkRecord) =
        workRecordDao.deleteWorkRecord(workRecord)
}
