package com.test.nextdrive

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface RentalDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
     fun insertRental(rental: RentalEntity)

    @Query("SELECT * FROM rentals WHERE userId = :userId ORDER BY startDate DESC")
     fun getRentalsByUserId(userId: Int): List<RentalEntity>

    @Update
     fun updateRental(rental: RentalEntity)

    @Query("SELECT * FROM rentals WHERE rentalId = :rentalId")
    fun getRentalById(rentalId: Int): RentalEntity?

    @Query("DELETE FROM rentals WHERE rentalId = :rentalId")
     fun deleteRental(rentalId: Int)
}