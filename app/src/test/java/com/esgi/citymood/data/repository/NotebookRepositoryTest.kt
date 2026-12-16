package com.esgi.citymood.data.repository

import com.esgi.citymood.data.local.dao.NotebookDao
import com.esgi.citymood.data.local.dao.SavedPlaceDao
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

class NotebookRepositoryTest {

    private lateinit var notebookDao: NotebookDao
    private lateinit var savedPlaceDao: SavedPlaceDao
    private lateinit var repository: NotebookRepository

    @Before
    fun setUp() {
        notebookDao = mock()
        savedPlaceDao = mock()
        repository = NotebookRepository(notebookDao, savedPlaceDao)
    }

    @Test
    fun createNotebook_failsWhenNameIsBlank() = runTest {
        val result = repository.createNotebook(userId = 1L, name = "   ")

        assertTrue(result.isFailure)
        verify(notebookDao, never()).insert(any())
    }

    @Test
    fun createNotebook_insertsTrimmedName() = runTest {
        whenever(notebookDao.insert(any())).thenReturn(10L)

        val result = repository.createNotebook(userId = 1L, name = "  Mes Bars  ")

        assertTrue(result.isSuccess)
        assertEquals(10L, result.getOrThrow())
        verify(notebookDao).insert(any())
    }

    @Test
    fun ensureDefaultNotebooks_createsThreeDefaultsWhenEmpty() = runTest {
        whenever(notebookDao.countByUser(1L)).thenReturn(0)

        repository.ensureDefaultNotebooks(1L)

        verify(notebookDao, times(3)).insert(any())
    }
}
