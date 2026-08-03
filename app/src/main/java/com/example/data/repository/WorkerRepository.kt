package com.example.data.repository

import com.example.data.dao.AdvanceDao
import com.example.data.dao.AttendanceDao
import com.example.data.dao.WorkerDao
import com.example.data.model.Advance
import com.example.data.model.Attendance
import com.example.data.model.Worker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class WorkerSalarySummary(
    val worker: Worker,
    val totalDays: Double, // total present days + 0.5 * half days
    val totalEarnedWage: Double,
    val totalAdvance: Double,
    val remainingSalary: Double
)

class WorkerRepository(
    private val workerDao: WorkerDao,
    private val attendanceDao: AttendanceDao,
    private val advanceDao: AdvanceDao
) {
    val allWorkers: Flow<List<Worker>> = workerDao.getAllWorkers()
    val workerCount: Flow<Int> = workerDao.getWorkerCount()

    fun getWorkerById(id: Long): Flow<Worker?> = workerDao.getWorkerById(id)

    fun searchWorkers(query: String): Flow<List<Worker>> = workerDao.searchWorkers(query)

    fun getAttendanceForWorker(workerId: Long): Flow<List<Attendance>> =
        attendanceDao.getAttendanceForWorker(workerId)

    fun getAdvancesForWorker(workerId: Long): Flow<List<Advance>> =
        advanceDao.getAdvancesForWorker(workerId)

    fun getTodayPresentCount(todayDate: String): Flow<Int> =
        attendanceDao.getPresentWorkerCountForDate(todayDate)

    fun getAllAttendance(): Flow<List<Attendance>> = attendanceDao.getAllAttendance()
    fun getAllAdvances(): Flow<List<Advance>> = advanceDao.getAllAdvances()

    suspend fun insertWorker(worker: Worker): Long = workerDao.insertWorker(worker)
    suspend fun updateWorker(worker: Worker) = workerDao.updateWorker(worker)
    suspend fun deleteWorker(worker: Worker) = workerDao.deleteWorker(worker)

    suspend fun recordAttendance(attendance: Attendance) =
        attendanceDao.insertOrUpdateAttendance(attendance)

    suspend fun addAdvance(advance: Advance) = advanceDao.insertAdvance(advance)
    suspend fun deleteAdvance(id: Long) = advanceDao.deleteAdvanceById(id)

    fun getWorkerSalarySummary(workerId: Long): Flow<WorkerSalarySummary?> {
        val workerFlow = workerDao.getWorkerById(workerId)
        val attendanceFlow = attendanceDao.getAttendanceForWorker(workerId)
        val advanceFlow = advanceDao.getAdvancesForWorker(workerId)

        return combine(workerFlow, attendanceFlow, advanceFlow) { worker, attendances, advances ->
            if (worker == null) null
            else {
                var totalDays = 0.0
                attendances.forEach { att ->
                    when (att.status) {
                        "PRESENT" -> totalDays += 1.0
                        "HALF_DAY" -> totalDays += 0.5
                        else -> {}
                    }
                }
                val totalEarned = totalDays * worker.dailyWage
                val totalAdv = advances.sumOf { it.amount }
                val remaining = totalEarned - totalAdv

                WorkerSalarySummary(
                    worker = worker,
                    totalDays = totalDays,
                    totalEarnedWage = totalEarned,
                    totalAdvance = totalAdv,
                    remainingSalary = remaining
                )
            }
        }
    }

    // Calculates overall pending salary to be paid across all workers
    fun getTotalPendingSalaryAll(): Flow<Double> {
        val workersFlow = workerDao.getAllWorkers()
        val attendanceFlow = attendanceDao.getAllAttendance()
        val advancesFlow = advanceDao.getAllAdvances()

        return combine(workersFlow, attendanceFlow, advancesFlow) { workers, attendances, advances ->
            val attendanceByWorker = attendances.groupBy { it.workerId }
            val advancesByWorker = advances.groupBy { it.workerId }

            var totalPending = 0.0
            for (worker in workers) {
                val workerAtts = attendanceByWorker[worker.id] ?: emptyList()
                var days = 0.0
                workerAtts.forEach { att ->
                    if (att.status == "PRESENT") days += 1.0
                    else if (att.status == "HALF_DAY") days += 0.5
                }
                val earned = days * worker.dailyWage
                val advSum = (advancesByWorker[worker.id] ?: emptyList()).sumOf { it.amount }
                totalPending += (earned - advSum)
            }
            totalPending
        }
    }

    // Today's wage expense for present/half-day workers
    fun getTodayWageExpense(todayDate: String): Flow<Double> {
        val workersFlow = workerDao.getAllWorkers()
        val todayAttFlow = attendanceDao.getAttendanceForDate(todayDate)

        return combine(workersFlow, todayAttFlow) { workers, todayAtts ->
            val workerMap = workers.associateBy { it.id }
            var totalExpense = 0.0
            todayAtts.forEach { att ->
                val worker = workerMap[att.workerId]
                if (worker != null) {
                    if (att.status == "PRESENT") totalExpense += worker.dailyWage
                    else if (att.status == "HALF_DAY") totalExpense += (worker.dailyWage * 0.5)
                }
            }
            totalExpense
        }
    }
}
