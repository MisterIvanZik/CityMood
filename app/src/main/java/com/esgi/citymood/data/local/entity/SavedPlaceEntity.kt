package com.esgi.citymood.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.esgi.citymood.model.Budget
import com.esgi.citymood.model.Mood
import com.esgi.citymood.model.Place

@Entity(
    tableName = "saved_places",
    foreignKeys = [
        ForeignKey(
            entity = NotebookEntity::class,
            parentColumns = ["id"],
            childColumns = ["notebookId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["notebookId"]),
        Index(value = ["notebookId", "placeId"], unique = true)
    ]
)
data class SavedPlaceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val notebookId: Long,
    val placeId: String,
    val name: String,
    val moodName: String,
    val budgetName: String,
    val address: String,
    val latitude: Double,
    val longitude: Double,
    val openingHours: String? = null,
    val photoUrl: String? = null
) {
    fun toPlace(): Place = Place(
        id = placeId,
        name = name,
        mood = runCatching { Mood.valueOf(moodName) }.getOrDefault(Mood.FOOD),
        budget = runCatching { Budget.valueOf(budgetName) }.getOrDefault(Budget.MODERATE),
        address = address,
        latitude = latitude,
        longitude = longitude,
        openingHours = openingHours,
        photoUrl = photoUrl
    )

    companion object {
        fun fromPlace(notebookId: Long, place: Place): SavedPlaceEntity = SavedPlaceEntity(
            notebookId = notebookId,
            placeId = place.id,
            name = place.name,
            moodName = place.mood.name,
            budgetName = place.budget.name,
            address = place.address,
            latitude = place.latitude,
            longitude = place.longitude,
            openingHours = place.openingHours,
            photoUrl = place.photoUrl
        )
    }
}
