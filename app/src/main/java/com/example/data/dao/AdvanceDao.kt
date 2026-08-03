package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.data.model.Advance
import kotlinx.coroutines.flow.Flow

@Dao
interface AdvanceDao {
    @Query("SELECT * FROM advances WHERE workerId = :workerId ORDER BY date DESC")
    fun getAdvancesForWorker(workerId: Long): Flow<List<Advance>>

    @Query("SELECT * FROM advances ORDER BY date DESC")
    fun getAllAdvances(): Flow<List<Advance>>

    @Query("SELECT SUM(amount) FROM advances WHERE workerId = :workerId")
    fun getTotalAdvanceForWorker(workerId: Long): Flow<Double?>

    @Query("SELECT SUM(amount) FROM advances")
    fun getTotalAdvancesAll(): Flow<Double?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdvance(advance: Advance): Long

    @Delete
    suspend fun deleteAdvance(advance: Advance)

    @Query("DELETE FROM advances WHERE id = :id")
    suspend fun deleteAdvanceById(id: Long)
}
