package com.test.nextdrive

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import android.util.Log
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [User::class, CarEntity::class,FavoriteEntity::class,RentalEntity::class ], version = 5)
abstract class AppDatabase : RoomDatabase() {
    abstract fun getDao(): UserDao
    abstract fun getCarDao(): CarDao
    abstract fun getFavoriteDao(): FavoriteDao
    abstract fun getRentalDao(): RentalDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this){
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "data"
                )
                    .fallbackToDestructiveMigration() // Разрешает удаление данных при изменении схемы
                    .addCallback(DatabaseCallback(context))  // ВАЖНО: добавляем callback сюда
                    .build()
                INSTANCE = instance
                instance
            }
        }
        // Callback для наполнения базы данных
        private class DatabaseCallback(
            private val context: Context
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                CoroutineScope(Dispatchers.IO).launch {
                    populateDatabase(db)
                }
            }
        }

        // Заполнение базы данных
        private fun populateDatabase(db: SupportSQLiteDatabase) {
            db.execSQL(
                "INSERT INTO cars (name, brand, price, description, location, transmission, fuel, year, photo1) " +
                        "VALUES ('BMW 7', 'BMW', 2500, 'Luxury sedan', 'Moscow', 'M/T', 'Бензин', 2021, 'bmw7')"
            )
            db.execSQL(
                "INSERT INTO cars (name, brand, price, description, location, transmission, fuel, year, photo1, photo2, photo3) " +
                        "VALUES ('Tesla Model 3', 'Tesla', 3000, 'Tesla Model 3 оснащена электрическим двигателем, который обеспечивает 460 лошадиных сил. Полный привод', 'Saint Petersburg', 'A/T', 'Электричество', 2019, 'tesla', 'tesla2', 'tesla4')"
            )
            // Добавляем автомобили из carList
            db.execSQL(
                "INSERT INTO cars (name, brand, price, description, location, transmission, fuel, year, photo1) " +
                        "VALUES ('S 500 Sedan', 'Mercedes-Benz', 2500, 'Luxury Sedan', 'Moscow', 'A/T', 'Бензин', 2022, 's500')"
            )
            db.execSQL(
                "INSERT INTO cars (name, brand, price, description, location, transmission, fuel, year, photo1) " +
                        "VALUES ('E 300 Sedan', 'Mercedes-Benz', 2000, 'Business Class Sedan', 'Moscow', 'M/T', 'Дизель', 2021, 'e300')"
            )
            db.execSQL(
                "INSERT INTO cars (name, brand, price, description, location, transmission, fuel, year, photo1) " +
                        "VALUES ('C 200 Sedan', 'Mercedes-Benz', 1500, 'Compact Executive Car', 'Moscow', 'A/T', 'Бензин', 2020, 'c200')"
            )
            db.execSQL(
                "INSERT INTO cars (name, brand, price, description, location, transmission, fuel, year, photo1) " +
                        "VALUES ('BMW X5', 'BMW', 2800, 'Luxury SUV', 'Moscow', 'A/T', 'Бензин', 2021, 'bmw_x5')"
            )
        }

    }
}