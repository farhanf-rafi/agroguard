package com.example.agroguardai.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.agroguardai.data.database.dao.ScanHistoryDao
import com.example.agroguardai.data.database.dao.TreatmentDao
import com.example.agroguardai.data.database.entity.ScanHistory
import com.example.agroguardai.data.database.entity.Treatment
import com.example.agroguardai.data.database.entity.TreatmentStep

@Database(entities = [ScanHistory::class, Treatment::class, TreatmentStep::class], version = 3, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun scanHistoryDao(): ScanHistoryDao
    abstract fun treatmentDao(): TreatmentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "agroguard_database"
                )
                .fallbackToDestructiveMigration() // Simple for this stage, consider proper migrations later
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
