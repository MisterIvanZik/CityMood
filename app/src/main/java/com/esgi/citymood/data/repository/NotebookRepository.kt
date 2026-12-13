package com.esgi.citymood.data.repository

import com.esgi.citymood.data.local.dao.NotebookDao
import com.esgi.citymood.data.local.dao.SavedPlaceDao
import com.esgi.citymood.data.local.entity.NotebookEntity
import com.esgi.citymood.data.local.entity.SavedPlaceEntity
import com.esgi.citymood.model.Place
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NotebookRepository(
    private val notebookDao: NotebookDao,
    private val savedPlaceDao: SavedPlaceDao
) {

    fun observeNotebooks(userId: Long): Flow<List<NotebookEntity>> {
        return notebookDao.observeByUser(userId)
    }

    fun observePlacesInNotebook(notebookId: Long): Flow<List<Place>> {
        return savedPlaceDao.observeByNotebook(notebookId).map { entities ->
            entities.map { it.toPlace() }
        }
    }

    fun observeAllSavedPlaces(userId: Long): Flow<List<Place>> {
        return savedPlaceDao.observeAllForUser(userId).map { entities ->
            entities.map { it.toPlace() }.distinctBy { it.id }
        }
    }

    fun observeNotebookIdsForPlace(userId: Long, placeId: String): Flow<Set<Long>> {
        return savedPlaceDao.observeNotebookIdsForPlace(userId, placeId).map { it.toSet() }
    }

    suspend fun ensureDefaultNotebooks(userId: Long) {
        if (notebookDao.countByUser(userId) > 0) return

        DEFAULT_NOTEBOOKS.forEach { title ->
            notebookDao.insert(NotebookEntity(userId = userId, name = title))
        }
    }

    suspend fun createNotebook(userId: Long, name: String): Result<Long> {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) {
            return Result.failure(IllegalArgumentException("Le nom du carnet ne peut pas être vide."))
        }
        val id = notebookDao.insert(NotebookEntity(userId = userId, name = cleanName))
        return Result.success(id)
    }

    suspend fun deleteNotebook(notebookId: Long) {
        notebookDao.deleteById(notebookId)
    }

    suspend fun savePlaceToNotebook(notebookId: Long, place: Place) {
        savedPlaceDao.insert(SavedPlaceEntity.fromPlace(notebookId, place))
    }

    suspend fun removePlaceFromNotebook(notebookId: Long, placeId: String) {
        savedPlaceDao.deleteFromNotebook(notebookId, placeId)
    }

    companion object {
        private val DEFAULT_NOTEBOOKS = listOf(
            "Restos",
            "Bars avec les potes",
            "À tester"
        )
    }
}
