package com.esgi.citymood.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.esgi.citymood.data.local.entity.SavedPlaceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedPlaceDao {

    @Query("SELECT * FROM saved_places WHERE notebookId = :notebookId ORDER BY id DESC")
    fun observeByNotebook(notebookId: Long): Flow<List<SavedPlaceEntity>>

    @Query(
        """
        SELECT saved_places.* FROM saved_places
        INNER JOIN notebooks ON saved_places.notebookId = notebooks.id
        WHERE notebooks.userId = :userId
        ORDER BY saved_places.id DESC
        """
    )
    fun observeAllForUser(userId: Long): Flow<List<SavedPlaceEntity>>

    @Query(
        """
        SELECT saved_places.notebookId FROM saved_places
        INNER JOIN notebooks ON saved_places.notebookId = notebooks.id
        WHERE notebooks.userId = :userId AND saved_places.placeId = :placeId
        """
    )
    fun observeNotebookIdsForPlace(userId: Long, placeId: String): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(place: SavedPlaceEntity): Long

    @Query("DELETE FROM saved_places WHERE notebookId = :notebookId AND placeId = :placeId")
    suspend fun deleteFromNotebook(notebookId: Long, placeId: String)
}
