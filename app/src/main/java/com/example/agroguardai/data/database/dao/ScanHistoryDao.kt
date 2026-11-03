package com.example.agroguardai.data.database.dao

import androidx.room.*
import com.example.agroguardai.data.database.entity.ScanHistory
import com.example.agroguardai.data.database.entity.ScanHistoryWithTreatment
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanHistoryDao {
    @Insert
    suspend fun insertScan(scanHistory: ScanHistory): Long

    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAllScans(): Flow<List<ScanHistory>>

    @Transaction
    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun getAllScansWithTreatment(): Flow<List<ScanHistoryWithTreatment>>

    @Query("SELECT * FROM scan_history WHERE id = :id")
    suspend fun getScanById(id: Int): ScanHistory?

    @Delete
    suspend fun deleteScan(scanHistory: ScanHistory)

    @Query("DELETE FROM scan_history")
    suspend fun deleteAllScans()

    @Query("SELECT COUNT(*) FROM scan_history")
    fun getTotalScansCount(): Flow<Int>
}
