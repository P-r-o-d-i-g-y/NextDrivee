package com.test.nextdrive

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class BookingCar : AppCompatActivity() {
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
        val carNameTextView: TextView = findViewById(R.id.tv_car_name)
        val carBrandTextView: TextView = findViewById(R.id.tv_car_brand)
        val bookingStatusTextView: TextView = findViewById(R.id.tv_booking_status)
        val cancelBookingButton: Button = findViewById(R.id.continue_button)

        carNameTextView.text = carName
        bookingStatusTextView.text = bookingStatus
        carBrandTextView.text = carBrand

        // Проверка на отменённое бронирование
        if (bookingStatus == "Аренда отменена") {
            disableCancelButton(cancelBookingButton)
        }
        if (bookingStatus == "Аренда завершена") {
            disableButton(cancelBookingButton)
        }
        // Обработчик нажатия на кнопку "Отменить бронирование"
        cancelBookingButton.setOnClickListener {
            bookingStatusTextView.text = "Аренда отменена"
            disableCancelButton(cancelBookingButton)
        }
        // Обработчик нажатия на кнопку "Назад"
        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            finish()  // Закрывает текущую активити и возвращает на предыдущий экран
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
}