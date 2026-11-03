package com.example.agroguardai.data.database.dao

import androidx.room.*
import com.example.agroguardai.data.database.entity.Treatment
import com.example.agroguardai.data.database.entity.TreatmentStep
import kotlinx.coroutines.flow.Flow

@Dao
interface TreatmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreatment(treatment: Treatment): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTreatmentSteps(steps: List<TreatmentStep>)

    @Update
    suspend fun updateTreatment(treatment: Treatment)

    @Update
    suspend fun updateTreatmentStep(step: TreatmentStep)

    @Query("SELECT * FROM treatments WHERE historyId = :historyId LIMIT 1")
    suspend fun getTreatmentByHistoryId(historyId: Int): Treatment?

    @Query("SELECT * FROM treatments WHERE treatmentId = :treatmentId")
    fun getTreatmentById(treatmentId: Long): Flow<Treatment?>

    @Query("SELECT * FROM treatment_steps WHERE treatmentId = :treatmentId")
    fun getStepsForTreatment(treatmentId: Long): Flow<List<TreatmentStep>>

    @Query("SELECT * FROM treatment_steps WHERE id = :stepId")
    suspend fun getStepById(stepId: Long): TreatmentStep?

    @Transaction
    suspend fun insertTreatmentWithSteps(treatment: Treatment, steps: List<TreatmentStep>) {
        val id = insertTreatment(treatment)
        val stepsWithId = steps.map { it.copy(treatmentId = id) }
        insertTreatmentSteps(stepsWithId)
    }

    @Query("SELECT * FROM treatments WHERE historyId = :historyId")
    fun getTreatmentFlowByHistoryId(historyId: Int): Flow<Treatment?>
}
