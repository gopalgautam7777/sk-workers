package com.example.util

import android.content.Context
import android.os.Environment
import com.example.data.db.AppDatabase
import com.example.data.model.Advance
import com.example.data.model.Attendance
import com.example.data.model.Payment
import com.example.data.model.WorkRecord
import com.example.data.model.Worker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object BackupManager {

    suspend fun createBackupJson(context: Context): File? = withContext(Dispatchers.IO) {
        val db = AppDatabase.getDatabase(context)

        val workers = db.workerDao().getAllWorkers().first()
        val attendances = db.attendanceDao().getAllAttendance().first()
        val advances = db.advanceDao().getAllAdvances().first()
        val workRecords = db.workRecordDao().getAllWorkRecords().first()
        val payments = db.paymentDao().getAllPayments().first()

        val root = JSONObject()

        val workerArray = JSONArray()
        workers.forEach { w ->
            val obj = JSONObject().apply {
                put("id", w.id)
                put("name", w.name)
                put("workType", w.workType)
                put("dailyWage", w.dailyWage)
                put("remarks", w.remarks)
                put("createdAt", w.createdAt)
            }
            workerArray.put(obj)
        }
        root.put("workers", workerArray)

        val attArray = JSONArray()
        attendances.forEach { a ->
            val obj = JSONObject().apply {
                put("id", a.id)
                put("workerId", a.workerId)
                put("date", a.date)
                put("status", a.status)
                put("dayValue", a.dayValue)
            }
            attArray.put(obj)
        }
        root.put("attendance", attArray)

        val advArray = JSONArray()
        advances.forEach { ad ->
            val obj = JSONObject().apply {
                put("id", ad.id)
                put("workerId", ad.workerId)
                put("date", ad.date)
                put("amount", ad.amount)
                put("remarks", ad.remarks)
            }
            advArray.put(obj)
        }
        root.put("advances", advArray)

        val workArray = JSONArray()
        workRecords.forEach { wr ->
            val obj = JSONObject().apply {
                put("id", wr.id)
                put("date", wr.date)
                put("workName", wr.workName)
                put("unit", wr.unit)
                put("quantity", wr.quantity)
                put("rate", wr.rate)
                put("totalAmount", wr.totalAmount)
                put("remarks", wr.remarks)
            }
            workArray.put(obj)
        }
        root.put("work_records", workArray)

        val payArray = JSONArray()
        payments.forEach { p ->
            val obj = JSONObject().apply {
                put("id", p.id)
                put("date", p.date)
                put("amount", p.amount)
                put("remarks", p.remarks)
            }
            payArray.put(obj)
        }
        root.put("payments", payArray)

        try {
            val fileDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
            val backupFile = File(fileDir, "SK_Workers_Backup_${System.currentTimeMillis()}.json")
            val fos = FileOutputStream(backupFile)
            fos.write(root.toString(2).toByteArray())
            fos.close()
            backupFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun restoreBackupJson(context: Context, jsonString: String): Boolean = withContext(Dispatchers.IO) {
        return@withContext try {
            val db = AppDatabase.getDatabase(context)
            val root = JSONObject(jsonString)

            if (root.has("workers")) {
                val array = root.getJSONArray("workers")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    db.workerDao().insertWorker(
                        Worker(
                            id = obj.optLong("id", 0),
                            name = obj.getString("name"),
                            workType = obj.getString("workType"),
                            dailyWage = obj.getDouble("dailyWage"),
                            remarks = obj.optString("remarks", ""),
                            createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                        )
                    )
                }
            }

            if (root.has("attendance")) {
                val array = root.getJSONArray("attendance")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    db.attendanceDao().insertOrUpdateAttendance(
                        Attendance(
                            id = obj.optLong("id", 0),
                            workerId = obj.getLong("workerId"),
                            date = obj.getString("date"),
                            status = obj.getString("status"),
                            dayValue = obj.optDouble("dayValue", 1.0)
                        )
                    )
                }
            }

            if (root.has("advances")) {
                val array = root.getJSONArray("advances")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    db.advanceDao().insertAdvance(
                        Advance(
                            id = obj.optLong("id", 0),
                            workerId = obj.getLong("workerId"),
                            date = obj.getString("date"),
                            amount = obj.getDouble("amount"),
                            remarks = obj.optString("remarks", "")
                        )
                    )
                }
            }

            if (root.has("work_records")) {
                val array = root.getJSONArray("work_records")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    db.workRecordDao().insertWorkRecord(
                        WorkRecord(
                            id = obj.optLong("id", 0),
                            date = obj.getString("date"),
                            workName = obj.getString("workName"),
                            unit = obj.getString("unit"),
                            quantity = obj.getDouble("quantity"),
                            rate = obj.getDouble("rate"),
                            totalAmount = obj.optDouble("totalAmount", obj.getDouble("quantity") * obj.getDouble("rate")),
                            remarks = obj.optString("remarks", "")
                        )
                    )
                }
            }

            if (root.has("payments")) {
                val array = root.getJSONArray("payments")
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    db.paymentDao().insertPayment(
                        Payment(
                            id = obj.optLong("id", 0),
                            date = obj.getString("date"),
                            amount = obj.getDouble("amount"),
                            remarks = obj.optString("remarks", "")
                        )
                    )
                }
            }
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
