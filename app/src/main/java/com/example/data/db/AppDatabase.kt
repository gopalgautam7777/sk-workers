package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.dao.AdvanceDao
import com.example.data.dao.AppSettingsDao
import com.example.data.dao.AttendanceDao
import com.example.data.dao.PaymentDao
import com.example.data.dao.WorkRecordDao
import com.example.data.dao.WorkerDao
import com.example.data.model.Advance
import com.example.data.model.AppSettings
import com.example.data.model.Attendance
import com.example.data.model.Payment
import com.example.data.model.WorkRecord
import com.example.data.model.Worker

@Database(
    entities = [
        Worker::class,
        Attendance::class,
        Advance::class,
        WorkRecord::class,
        Payment::class,
        AppSettings::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun workerDao(): WorkerDao
    abstract fun attendanceDao(): AttendanceDao
    abstract fun advanceDao(): AdvanceDao
    abstract fun workRecordDao(): WorkRecordDao
    abstract fun paymentDao(): PaymentDao
    abstract fun appSettingsDao(): AppSettingsDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sk_workers_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
