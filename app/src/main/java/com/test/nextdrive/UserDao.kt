package com.test.nextdrive

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert
    fun insertUser(user: User)
    @Query("SELECT * FROM users")
    fun getAllUser(): Flow<List<User>>
    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    fun getUserByEmail(email: String): User?
    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun getUserById(userId: Int): User?
    @Query("UPDATE users SET profilePhotoUri = :photoUri WHERE id = :userId")
    fun updateProfilePhoto(userId: Int, photoUri: String)




}