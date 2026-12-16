package com.esgi.citymood.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.esgi.citymood.data.local.entity.EveningPlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EveningPlanDao {

    @Query("SELECT * FROM evening_plans WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeByUser(userId: Long): Flow<List<EveningPlanEntity>>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(plan: EveningPlanEntity): Long

    @Query("DELETE FROM evening_plans WHERE id = :planId")
    suspend fun deleteById(planId: Long)
}
