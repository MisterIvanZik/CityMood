package com.esgi.citymood.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.esgi.citymood.model.Mood

@Entity(
    tableName = "evening_plans",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"])]
)
data class EveningPlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val userId: Long,
    val title: String,
    val step1PlaceName: String,
    val step1PlaceAddress: String,
    val step1MoodName: String,
    val step2PlaceName: String,
    val step2PlaceAddress: String,
    val step2MoodName: String,
    val createdAt: Long = System.currentTimeMillis()
) {
    val step1Mood: Mood
        get() = runCatching { Mood.valueOf(step1MoodName) }.getOrDefault(Mood.FOOD)

    val step2Mood: Mood
        get() = runCatching { Mood.valueOf(step2MoodName) }.getOrDefault(Mood.PARTY)
}
