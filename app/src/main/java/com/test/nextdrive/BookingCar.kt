package com.test.nextdrive

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import java.text.SimpleDateFormat

//ДОРАБОТАТЬ
//показывать список "мои бронирования" в порядке возрастания по номеру бронирования
//занесение статуса в детали бронирования и возможность отмены бронирования с поставление статуса в бд





class BookingCar : AppCompatActivity() {
    private lateinit var carNameTextView: TextView
    private lateinit var carBrandTextView: TextView
    private lateinit var carPriceTextView: TextView
    private lateinit var locationTextView: TextView
    private lateinit var dateStartTextView: TextView
    private lateinit var dateEndTextView: TextView
    private lateinit var userNameTextView: TextView
    private lateinit var userNumberTextView: TextView
    private lateinit var bookingStatusTextView: TextView
    private lateinit var totalDaysTextView: TextView
    private lateinit var totalPriceTextView: TextView
    private lateinit var bookingIdTextView: TextView
    private lateinit var carImageView: ImageView

    private var carId: Int = -1
    private var userId: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_booking_car)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        // Получаем данные из Intent
        val carName = intent.getStringExtra("car_name")
        val carBrand = intent.getStringExtra("car_brand")
        val bookingStatus = intent.getStringExtra("booking_status")  // Получаем статус

        // Устанавливаем значения в TextView


        val cancelBookingButton: Button = findViewById(R.id.continue_button)

        carNameTextView = findViewById(R.id.tv_car_name)
        carBrandTextView = findViewById(R.id.tv_car_brand)
        carPriceTextView = findViewById(R.id.carPrice)
        locationTextView = findViewById(R.id.location)
        dateStartTextView = findViewById(R.id.date_start)
        dateEndTextView = findViewById(R.id.date_end)
        userNameTextView = findViewById(R.id.user_name)
        userNumberTextView = findViewById(R.id.user_number)
        bookingStatusTextView = findViewById(R.id.tv_booking_status)
        totalDaysTextView = findViewById(R.id.book_days)
        totalPriceTextView = findViewById(R.id.total_price)
        bookingIdTextView = findViewById(R.id.login_title)
        carImageView = findViewById(R.id.carImage)

        carId = intent.getIntExtra("car_id", -1)
        userId = getCurrentUserId()

        loadBookingData()
        
        // Обработчик нажатия на кнопку "Назад"
        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            finish()  // Закрываем CheckoutActivity и возвращаемся назад
        }

    }
    // Метод для деактивации кнопки и изменения её вида
    private fun disableCancelButton(button: Button) {
        button.apply {
            isEnabled = false
            text = "Отменено"
            setTextColor(ContextCompat.getColor(context, android.R.color.white))
            backgroundTintList = ContextCompat.getColorStateList(context, android.R.color.darker_gray)
        }
    }
    private fun disableButton(button: Button) {
        button.apply {
            isEnabled = false
            text = "Завершено"
            setTextColor(ContextCompat.getColor(context, android.R.color.white))
            backgroundTintList = ContextCompat.getColorStateList(context, android.R.color.darker_gray)
        }
    }
    private fun loadBookingData() {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val car = db.getCarDao().getCarById(carId)
            val rental = db.getRentalDao().getRentalsByUserId(userId).firstOrNull { it.carId == carId }
            val user = db.getDao().getUserById(userId)

            CoroutineScope(Dispatchers.Main).launch {
                carNameTextView.text = car?.name ?: "Неизвестный автомобиль"
                carBrandTextView.text = car?.brand ?: "Неизвестный бренд"
                carPriceTextView.text = "${car?.price ?: 0}₽ в день"
                locationTextView.text = car?.location ?: "Локация неизвестна"
                dateStartTextView.text = rental?.startDate ?: "Не указано"
                dateEndTextView.text = rental?.endDate ?: "Не указано"
                userNameTextView.text = "${user?.firstName ?: "Имя"} ${user?.lastName ?: "Фамилия"}"
                userNumberTextView.text = user?.driverLicenseNumber ?: "Не указан"

                val days = calculateDays(rental?.startDate, rental?.endDate)
                totalDaysTextView.text = "Аренда x${days} дней"
                totalPriceTextView.text = "${(car?.price ?: 0) * days + (300 * days)}₽"

                bookingIdTextView.text = "Бронирование #${String.format("%06d", rental?.rentalId ?: 0)}"

                val imageResId = car?.photo1?.let { getImageResId(it) } ?: R.drawable.iris
                carImageView.setImageResource(imageResId)
            }
        }
    }

    private fun getImageResId(photoName: String?): Int {
        return if (photoName != null) {
            resources.getIdentifier(photoName, "drawable", packageName)
        } else {
            R.drawable.iris
        }
    }

    private fun getCurrentUserId(): Int {
        val sharedPref = getSharedPreferences("NextDrivePrefs", MODE_PRIVATE)
        return sharedPref.getInt("USER_ID", -1)
    }

    private fun calculateDays(start: String?, end: String?): Int {
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val startDate = start?.let { sdf.parse(it.substringAfter("08:00, ")) }
        val endDate = end?.let { sdf.parse(it.substringAfter("08:00, ")) }
        return if (startDate != null && endDate != null) {
            ((endDate.time - startDate.time) / (1000 * 60 * 60 * 24)).toInt() + 1
        } else 0
    }

}