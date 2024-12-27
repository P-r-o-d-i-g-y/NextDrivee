package com.test.nextdrive

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddCar1 : AppCompatActivity() {

    private var priceValue: Int? = null  // Переменная для хранения цены

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_car1)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Находим кнопку и поле ввода
        val nextButton = findViewById<Button>(R.id.login_button)
        val locationInput: EditText = findViewById(R.id.location_input)
        val priceInput: EditText = findViewById(R.id.price_input)


        // Делаем кнопку серой и неактивной по умолчанию
        disableButton(nextButton)

        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            finish()  // Закрывает текущую активность и возвращает к предыдущей
        }


        // Слушатель текста для поля локации
        locationInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                checkFields(locationInput, priceInput, nextButton)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
        // Слушатель текста для поля цены
        priceInput.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val priceText = s.toString().trim()

                if (priceText.isNotEmpty() && priceText.all { it.isDigit() }) {
                    priceValue = priceText.toInt()  // Преобразуем в Int
                } else {
                    priceValue = null
                }

                checkFields(locationInput, priceInput, nextButton)
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })


        // Обработчик нажатия на кнопку "Далее"
        nextButton.setOnClickListener {
            val location = locationInput.text.toString().trim()

            // Переход на следующую активность с передачей введенного адреса
            val intent = Intent(this, AddCar2::class.java)
            intent.putExtra("car_location", location)  // Передаем текст адреса
            intent.putExtra("car_price", priceValue)
            startActivity(intent)
        }
    }
    // Проверка заполненности полей
    private fun checkFields(locationInput: EditText, priceInput: EditText, nextButton: Button) {
        val isLocationFilled = locationInput.text.toString().trim().isNotEmpty()
        val isPriceValid = priceInput.text.toString().trim().isNotEmpty() &&
                priceInput.text.toString().all { it.isDigit() }

        if (isLocationFilled && isPriceValid) {
            enableButton(nextButton)
        } else {
            disableButton(nextButton)
        }
    }
    // Метод для отключения и перекраски кнопки в серый
    private fun disableButton(button: Button) {
        button.isEnabled = false
        button.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        button.backgroundTintList = ContextCompat.getColorStateList(this, android.R.color.darker_gray)
    }

    // Метод для активации кнопки и возврата к изначальному цвету
    private fun enableButton(button: Button) {
        button.isEnabled = true
        button.setTextColor(ContextCompat.getColor(this, android.R.color.white))
        button.backgroundTintList = ContextCompat.getColorStateList(this, R.color.purple_700) // Изначальный цвет
    }

}