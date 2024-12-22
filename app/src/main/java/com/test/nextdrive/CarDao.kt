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

    @Query("DELETE FROM cars WHERE id = :carId")
    fun deleteCarById(carId: Int)
}