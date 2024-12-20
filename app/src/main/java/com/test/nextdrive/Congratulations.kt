package com.test.nextdrive

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Congratulations : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_congratulations)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        // Находим кнопку по ID
        val nextButton = findViewById<Button>(R.id.login_button)

        // Устанавливаем обработчик нажатия
        nextButton.setOnClickListener {
            // Переход на Settings экран
            val intent = Intent(this, Login::class.java)
            startActivity(intent)
            finish() // Закрываем текущую активность, если нужно
        }
    }
}