package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.WorkRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkRecordDao {
    @Query("SELECT * FROM work_records ORDER BY date DESC, id DESC")
    fun getAllWorkRecords(): Flow<List<WorkRecord>>

    @Query("SELECT * FROM work_records WHERE workName LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchWorkRecords(query: String): Flow<List<WorkRecord>>

    @Query("SELECT SUM(totalAmount) FROM work_records")
    fun getTotalWorkAmount(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkRecord(workRecord: WorkRecord): Long

    @Update
    suspend fun updateWorkRecord(workRecord: WorkRecord)

    @Delete
    suspend fun deleteWorkRecord(workRecord: WorkRecord)
}
