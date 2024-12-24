package com.test.nextdrive

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Booking
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.*
import java.text.SimpleDateFormat

class Bookings : AppCompatActivity() {

    private lateinit var bookingsRecyclerView: RecyclerView
    private lateinit var bookingAdapter: BookingAdapter
    private var bookingList: List<Booking> = listOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bookings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Обработчик нажатия на кнопку "Назад"
        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            finish()  // Закрываем CheckoutActivity и возвращаемся назад
        }

        bookingsRecyclerView = findViewById(R.id.carRecyclerView)
        bookingsRecyclerView.layoutManager = LinearLayoutManager(this)

        loadBookings()


         //Инициализация адаптера с обработкой кликов
        bookingAdapter = BookingAdapter(bookingList) { booking, carId ->
            val intent = Intent(this, BookingCar::class.java).apply {
                putExtra("car_id", carId)
                putExtra("car_name", booking.carName)
                putExtra("car_brand", booking.carBrand)
                putExtra("booking_details", booking.bookingDetails)
                putExtra("booking_status", booking.bookingStatus)
            }
            startActivity(intent)
        }


        bookingsRecyclerView.adapter = bookingAdapter
    }
    // Загрузка бронирований из базы данных
    private fun loadBookings() {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val rentalDao = db.getRentalDao()
            val userId = getCurrentUserId()


            // Если userId -1, значит пользователь не авторизован
            if (userId == -1) {
                runOnUiThread {
                    Toast.makeText(this@Bookings, "Войдите в аккаунт", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }

            // Загружаем бронирования пользователя
            val rentals = rentalDao.getRentalsByUserId(userId)

            // Формат даты для сравнения
            val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val currentDate = Calendar.getInstance().time

            val updatedRentals = rentals.map { rental ->
                // Преобразуем строку в дату
                val endDate = dateFormat.parse(rental.endDate.substringAfter("08:00, ").trim())

                // Проверяем статус аренды
                val status = if (endDate != null && endDate.before(currentDate)) {
                    "Аренда завершена"
                } else {
                    "Активна"
                }

                // Обновляем статус в базе данных, если он изменился
                if (rental.status != status) {
                    rentalDao.updateRental(rental.copy(status = status))
                }

                // Создаем объект для отображения
                Booking(
                    carName = getCarNameById(rental.carId),
                    carBrand = getCarBrandById(rental.carId),
                    bookingDetails = rental.startDate,
                    bookingStatus = status,
                    carId = rental.carId
                )
            }

            // Обновляем UI в главном потоке
            CoroutineScope(Dispatchers.Main).launch {
                bookingList = updatedRentals
                bookingAdapter = BookingAdapter(bookingList) { booking, carId ->
                    val intent = Intent(this@Bookings, BookingCar::class.java).apply {
                        putExtra("car_id", carId)
                        putExtra("car_name", booking.carName)
                        putExtra("car_brand", booking.carBrand)
                        putExtra("booking_details", booking.bookingDetails)
                        putExtra("booking_status", booking.bookingStatus)
                    }
                    startActivity(intent)
                }
                bookingsRecyclerView.adapter = bookingAdapter

                // Если список пустой, показываем уведомление
                if (updatedRentals.isEmpty()) {
                    Toast.makeText(this@Bookings, "У вас нет бронирований", Toast.LENGTH_SHORT).show()
                }

            }
        }
    }

    // Получение имени автомобиля по его ID
    private fun getCarNameById(carId: Int): String {
        val db = AppDatabase.getDatabase(applicationContext)
        val car = db.getCarDao().getCarById(carId)
        return car?.name ?: "Неизвестный автомобиль"
    }

    // Получение бренда автомобиля по его ID
    private fun getCarBrandById(carId: Int): String {
        val db = AppDatabase.getDatabase(applicationContext)
        val car = db.getCarDao().getCarById(carId)
        return car?.brand ?: "Неизвестный бренд"
    }

    // Получение ID текущего пользователя
    private fun getCurrentUserId(): Int {
        val sharedPref = getSharedPreferences("NextDrivePrefs", MODE_PRIVATE)
        return sharedPref.getInt("USER_ID", -1)
    }
}