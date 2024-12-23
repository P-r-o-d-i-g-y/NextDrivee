package com.test.nextdrive

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rentals")
data class RentalEntity(
    @PrimaryKey(autoGenerate = true)
    val rentalId: Int = 0,
    @ColumnInfo(name = "userId")
    val userId: Int,
    @ColumnInfo(name = "carId")
    val carId: Int,
    @ColumnInfo(name = "startDate")
    val startDate: String,
    @ColumnInfo(name = "endDate")
    val endDate: String,
    @ColumnInfo(name = "status")
    val status: String  // Например, "Активна", "Завершена"
)