package com.test.nextdrive

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Delete

@Dao
interface FavoriteDao {
    @Insert
     fun addToFavorites(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND carId = :carId")
     fun removeFromFavorites(userId: Int, carId: Int)

    @Query("SELECT * FROM favorites WHERE userId = :userId")
     fun getFavoritesByUser(userId: Int): List<FavoriteEntity>

    @Query("SELECT * FROM favorites WHERE userId = :userId AND carId = :carId LIMIT 1")
     fun isFavorite(userId: Int, carId: Int): FavoriteEntity?

    @Query("SELECT * FROM favorites WHERE userId = :userId")
    fun getFavoritesByUserId(userId: Int): List<FavoriteEntity>
}