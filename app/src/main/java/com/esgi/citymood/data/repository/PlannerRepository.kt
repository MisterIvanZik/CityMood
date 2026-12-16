package com.esgi.citymood.data.repository

import com.esgi.citymood.data.local.dao.EveningPlanDao
import com.esgi.citymood.data.local.entity.EveningPlanEntity
import com.esgi.citymood.model.Place
import kotlinx.coroutines.flow.Flow

class PlannerRepository(
    private val eveningPlanDao: EveningPlanDao
) {

    fun observePlans(userId: Long): Flow<List<EveningPlanEntity>> {
        return eveningPlanDao.observeByUser(userId)
    }

    suspend fun createPlan(
        userId: Long,
        title: String,
        step1: Place,
        step2: Place
    ): Result<Long> {
        val cleanTitle = title.trim().ifEmpty { "${step1.name} → ${step2.name}" }
        val plan = EveningPlanEntity(
            userId = userId,
            title = cleanTitle,
            step1PlaceName = step1.name,
            step1PlaceAddress = step1.address,
            step1MoodName = step1.mood.name,
            step2PlaceName = step2.name,
            step2PlaceAddress = step2.address,
            step2MoodName = step2.mood.name
        )
        return Result.success(eveningPlanDao.insert(plan))
    }

    suspend fun deletePlan(planId: Long) {
        eveningPlanDao.deleteById(planId)
    }
}
