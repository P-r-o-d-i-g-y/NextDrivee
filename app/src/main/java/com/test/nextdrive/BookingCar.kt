package com.test.nextdrive

import android.content.Intent
import android.net.Uri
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
    private lateinit var total2DaysTextView: TextView
    private lateinit var totalPriceTextView: TextView
    private lateinit var priceTextView: TextView
    private lateinit var bookingIdTextView: TextView
    private lateinit var carImageView: ImageView
    private lateinit var cancelBookingButton: Button

    private var carId: Int = -1
    private var userId: Int = -1
    private var rentalId: Int = -1
    private var currentStatus: String = ""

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
        total2DaysTextView = findViewById(R.id.book_days_2)
        priceTextView = findViewById(R.id.car_price)
        totalPriceTextView = findViewById(R.id.total_price)
        bookingIdTextView = findViewById(R.id.login_title)
        carImageView = findViewById(R.id.carImage)
        cancelBookingButton = findViewById(R.id.continue_button)

        carId = intent.getIntExtra("car_id", -1)
        rentalId = intent.getIntExtra("rental_id", -1)
        userId = getCurrentUserId()

        loadBookingData()
        
        // Обработчик нажатия на кнопку "Назад"
        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            val intent = Intent(this, Bookings::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP // Закрываем все предыдущие активности, кроме Bookings
            startActivity(intent)
            finish() // Закрываем текущую активность, чтобы не добавлять её в стек
        }
        cancelBookingButton.setOnClickListener {
            cancelBooking()
        }

    }

    private fun loadBookingData() {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val car = db.getCarDao().getCarById(carId)
            val rental = db.getRentalDao().getRentalById(rentalId)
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
                total2DaysTextView.text = "Страховка  х${days} дня:                             300Р/день"
                priceTextView.text = "${car?.price ?: 0}₽"
                totalPriceTextView.text = "${(car?.price ?: 0) * days + (300 * days)}₽"

                bookingIdTextView.text = "Бронирование #${String.format("%06d", rental?.rentalId ?: 0)}"

                val photo = car?.photo1

                if (!photo.isNullOrEmpty()) {
                    try {
                        val resId = resources.getIdentifier(photo, "drawable", packageName)
                        if (resId != 0) {
                            carImageView.setImageResource(resId)  // Drawable ресурс
                        } else {
                            carImageView.setImageURI(Uri.parse(photo))  // Uri
                        }
                    } catch (e: Exception) {
                        carImageView.setImageResource(R.drawable.iris)  // Заглушка
                    }
                } else {
                    carImageView.setImageResource(R.drawable.iris)
                }

                if (rental != null) {
                    rentalId = rental.rentalId
                    currentStatus = rental.status

                    CoroutineScope(Dispatchers.Main).launch {
                        carNameTextView.text = car?.name ?: "Неизвестный автомобиль"
                        bookingStatusTextView.text = currentStatus

                        when (currentStatus) {
                            "Активно" -> {
                                cancelBookingButton.isEnabled = true
                                cancelBookingButton.text = "Отменить бронирование"
                                cancelBookingButton.setTextColor(
                                    ContextCompat.getColor(
                                        this@BookingCar,
                                        android.R.color.white
                                    )
                                )
                                cancelBookingButton.backgroundTintList =
                                    ContextCompat.getColorStateList(
                                        this@BookingCar,
                                        android.R.color.holo_red_light
                                    )
                            }

                            "Аренда завершена" -> disableButton(cancelBookingButton, "Завершено")
                            "Аренда отменена" -> disableButton(cancelBookingButton, "Отменено")
                        }
                    }

                }
            }
        }
    }
    private fun cancelBooking() {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val rentalDao = db.getRentalDao()
            val existingRental = rentalDao.getRentalsByUserId(userId).firstOrNull { it.rentalId == rentalId }

            if (existingRental != null) {
                val updatedRental = existingRental.copy(
                    status = "Аренда отменена"
                )

                rentalDao.updateRental(updatedRental)

                CoroutineScope(Dispatchers.Main).launch {
                    bookingStatusTextView.text = "Аренда отменена"
                    disableButton(cancelBookingButton, "Отменено")
                }
            }
        }
    }

    private fun disableButton(button: Button, text: String) {
        button.apply {
            isEnabled = false
            this.text = text
            setTextColor(ContextCompat.getColor(context, android.R.color.white))
            backgroundTintList = ContextCompat.getColorStateList(context, android.R.color.darker_gray)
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