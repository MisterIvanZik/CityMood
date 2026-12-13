package com.esgi.citymood.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.esgi.citymood.data.local.entity.NotebookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotebookDao {

    @Query("SELECT * FROM notebooks WHERE userId = :userId ORDER BY id ASC")
    fun observeByUser(userId: Long): Flow<List<NotebookEntity>>

    @Query("SELECT COUNT(*) FROM notebooks WHERE userId = :userId")
    suspend fun countByUser(userId: Long): Int

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(notebook: NotebookEntity): Long

    @Query("DELETE FROM notebooks WHERE id = :notebookId")
    suspend fun deleteById(notebookId: Long)
}
