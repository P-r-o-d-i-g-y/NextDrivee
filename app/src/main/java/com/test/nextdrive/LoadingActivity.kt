package com.test.nextdrive

import android.os.Handler
import android.content.Intent
import android.os.Bundle
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.bumptech.glide.Glide

class LoadingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_loading)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        Glide.with(this)
            .asGif()
            .load(R.drawable.car) // Замените "your_loading_gif" на имя вашего GIF файла
            .into(findViewById(R.id.loading_gif)) // Укажите ID вашего ImageView
        // Задержка на 3 секунды перед переходом
        Handler(Looper.getMainLooper()).postDelayed({
            val nextScreenIntent = intent.getParcelableExtra<Intent>("nextScreenIntent")
            if (nextScreenIntent != null) {
                startActivity(nextScreenIntent)
                finish()  // Завершаем LoadingActivity
            }
        }, 3000) // 3 секунд

    }
}