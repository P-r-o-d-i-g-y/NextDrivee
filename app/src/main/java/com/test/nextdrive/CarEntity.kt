package com.test.nextdrive

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cars")
data class CarEntity(
    @PrimaryKey(autoGenerate = true)
    var id: Int? = null,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "brand")
    val brand: String,
    @ColumnInfo(name = "price")
    val price: Int,
    @ColumnInfo(name = "description")
    val description: String,
    @ColumnInfo(name = "photo1")
    val photo1: String? = null,
    @ColumnInfo(name = "photo2")
    val photo2: String? = null,
    @ColumnInfo(name = "photo3")
    val photo3: String? = null,
    @ColumnInfo(name = "photo4")
    val photo4: String? = null,
    @ColumnInfo(name = "photo5")
    val photo5: String? = null,
    @ColumnInfo(name = "location")
    val location: String,
    @ColumnInfo(name = "transmission")
    val transmission: String,  // A/T or M/T
    @ColumnInfo(name = "fuel")
    val fuel: String,          // бензин или электричество
    @ColumnInfo(name = "year")
    val year: Int
)