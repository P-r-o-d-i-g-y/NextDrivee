package com.test.nextdrive

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class Splash : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_splash)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Задержка на 3 секунды перед переходом на экран онбординга
        Handler(Looper.getMainLooper()).postDelayed({
            val intent = Intent(this, Onboarding::class.java) // Переход на OnboardingActivity
            startActivity(intent)
            finish() // Завершаем SplashActivity, чтобы не возвращаться на него при нажатии "назад"
        }, 2000) // 3000 миллисекунд = 3 секунды
    }
}