package com.test.nextdrive

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true)
    var id: Int? = null,
    @ColumnInfo(name = "userId")
    val userId: Int,   // ID пользователя
    @ColumnInfo(name = "carId")
    val carId: Int     // ID автомобиля
)