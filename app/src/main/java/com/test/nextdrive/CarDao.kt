package com.test.nextdrive

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CarDao {
    @Query("SELECT * FROM cars")
    fun getAllCars(): List<CarEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertCar(car: CarEntity)

    @Query("SELECT * FROM cars WHERE id = :carId")
    fun getCarById(carId: Int): CarEntity?

    @Query("SELECT * FROM cars WHERE name = :name LIMIT 1")
    fun getCarByName(name: String): CarEntity?

    @Query("DELETE FROM cars WHERE id = :carId")
    fun deleteCarById(carId: Int)

    @Query("SELECT * FROM cars WHERE id IN (:carIds)")
    fun getCarsByIds(carIds: List<Int>): List<CarEntity>

    @Query("SELECT location FROM cars WHERE id = :carId")
    fun getCarLocationById(carId: Int): String?

}