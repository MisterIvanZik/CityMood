package com.esgi.citymood.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.esgi.citymood.data.local.dao.EveningPlanDao
import com.esgi.citymood.data.local.dao.NotebookDao
import com.esgi.citymood.data.local.dao.SavedPlaceDao
import com.esgi.citymood.data.local.dao.UserDao
import com.esgi.citymood.data.local.entity.EveningPlanEntity
import com.esgi.citymood.data.local.entity.NotebookEntity
import com.esgi.citymood.data.local.entity.SavedPlaceEntity
import com.esgi.citymood.data.local.entity.UserEntity

@Database(
    entities = [
        UserEntity::class,
        NotebookEntity::class,
        SavedPlaceEntity::class,
        EveningPlanEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class CityMoodDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun notebookDao(): NotebookDao
    abstract fun savedPlaceDao(): SavedPlaceDao
    abstract fun eveningPlanDao(): EveningPlanDao

    companion object {
        @Volatile
        private var instance: CityMoodDatabase? = null

        fun getInstance(context: Context): CityMoodDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CityMoodDatabase::class.java,
                    "citymood.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
