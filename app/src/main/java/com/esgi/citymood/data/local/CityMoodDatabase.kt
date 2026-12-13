package com.esgi.citymood.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.esgi.citymood.data.local.dao.UserDao
import com.esgi.citymood.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class CityMoodDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var instance: CityMoodDatabase? = null

        fun getInstance(context: Context): CityMoodDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CityMoodDatabase::class.java,
                    "citymood.db"
                ).build().also { instance = it }
            }
        }
    }
}
