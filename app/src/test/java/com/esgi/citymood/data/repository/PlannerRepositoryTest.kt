package com.esgi.citymood.data.repository

import com.esgi.citymood.data.local.dao.EveningPlanDao
import com.esgi.citymood.data.local.entity.EveningPlanEntity
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class PlannerRepositoryTest {

    private lateinit var eveningPlanDao: EveningPlanDao
    private lateinit var repository: PlannerRepository

    private val resto = Place(
        id = "1",
        name = "Bistrot Paris",
        mood = Mood.FOOD,
        budget = Budget.MODERATE,
        address = "10 Rue de Lyon",
        latitude = 48.85,
        longitude = 2.35
    )

    private val bar = Place(
        id = "2",
        name = "Le Cocktail",
        mood = Mood.PARTY,
        budget = Budget.MODERATE,
        address = "20 Rue Oberkampf",
        latitude = 48.86,
        longitude = 2.37
    )

    @Before
    fun setUp() {
        eveningPlanDao = mock()
        repository = PlannerRepository(eveningPlanDao)
    }

    @Test
    fun createPlan_usesDefaultTitleWhenBlank() = runTest {
        whenever(eveningPlanDao.insert(any())).thenReturn(5L)

        val result = repository.createPlan(userId = 1L, title = "", step1 = resto, step2 = bar)

        assertTrue(result.isSuccess)
        val captor = argumentCaptor<EveningPlanEntity>()
        verify(eveningPlanDao).insert(captor.capture())
        assertEquals("Bistrot Paris → Le Cocktail", captor.firstValue.title)
    }

    @Test
    fun deletePlan_callsDaoDeleteById() = runTest {
        repository.deletePlan(5L)

        verify(eveningPlanDao).deleteById(5L)
    }
}
