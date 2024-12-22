package com.test.nextdrive

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.view.View
import android.widget.ImageView
import android.widget.Button
import android.widget.TextView

class Checkout : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_checkout)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Получение данных из Intent
        val carName = intent.getStringExtra("car_name")
        val carDetails = intent.getStringExtra("car_details")
        val carImageResId = intent.getIntExtra("car_image", 0)
        val carPrice = intent.getIntExtra("car_price", 0)

        // Установка данных в элементы интерфейса
        val carTitleTextView: TextView = findViewById(R.id.carName)
        val carBrandTextView: TextView = findViewById(R.id.carBrand)
        val carPriceTextView: TextView = findViewById(R.id.carPrice)
        val carPriceTextView2: TextView = findViewById(R.id.carPrice_2)
        val carImageView: ImageView = findViewById(R.id.carImage)

        carTitleTextView.text = carName
        carBrandTextView.text = carDetails
        carImageView.setImageResource(carImageResId)

        // Устанавливаем цену в оба TextView
        carPriceTextView.text = "$carPrice₽/день"
        carPriceTextView2.text = "$carPrice₽/день"

        // Обработчик нажатия на кнопку "Назад"
        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            finish()  // Закрываем CheckoutActivity и возвращаемся назад
        }

        // Переход на SuccessfulActivity по кнопке "Продолжить"
        val continueButton: Button = findViewById(R.id.continue_button)
        continueButton.setOnClickListener {
            val intent = Intent(this, Successful::class.java)
            startActivity(intent)
            finish()  // Закрываем текущую активити
        }
    }
}