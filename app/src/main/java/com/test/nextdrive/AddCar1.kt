package com.test.nextdrive

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AddCar1 : AppCompatActivity() {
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

        // Делаем кнопку серой и неактивной по умолчанию
        nextButton.isEnabled = false
//        nextButton.setBackgroundColor(Color.parseColor("#D3D3D3")) // Серый цвет

//        // Добавляем слушатель текста
//        locationInput.addTextChangedListener(object : TextWatcher {
//            override fun afterTextChanged(s: Editable?) {
//                val isNotEmpty = s.toString().trim().isNotEmpty()
//
//                // Активируем кнопку, если текст есть
//                nextButton.isEnabled = isNotEmpty
//
//            }
//
//            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
//            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
//        })
        // Обработчик нажатия на кнопку "Далее"
        nextButton.setOnClickListener {
            val location = locationInput.text.toString().trim()

            // Переход на следующую активность с передачей введенного адреса
            val intent = Intent(this, AddCar2::class.java)
            intent.putExtra("car_location", location)  // Передаем текст адреса
            startActivity(intent)
        }
    }
}