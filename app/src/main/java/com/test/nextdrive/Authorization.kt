package com.test.nextdrive

import android.content.Intent

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.widget.Button
//сли нет подключения
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.constraintlayout.widget.ConstraintLayout
import android.os.Handler
import android.os.Looper

class Authorization : AppCompatActivity() {

    private lateinit var noConnectionLayout: ConstraintLayout
    private lateinit var retryButton: Button

    private fun showNoConnectionScreen() {
        val intent = Intent(this, No_connect::class.java)
        startActivity(intent)
    }

    private val handler = Handler(Looper.getMainLooper())
    private val checkConnectionRunnable = object : Runnable {
        override fun run() {
            if (!isInternetAvailable(this@Authorization)) {
                showNoConnectionScreen()
            } else {
                handler.postDelayed(this, 2000) // проверять каждые 2 секунд
            }
        }
    }

    override fun onResume() {
        super.onResume()
        handler.postDelayed(checkConnectionRunnable, 0)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(checkConnectionRunnable)
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!isInternetAvailable(this)) {
            showNoConnectionScreen() // Показать экран поверх всех окон
            return
        }
        enableEdgeToEdge()
        setContentView(R.layout.activity_authorization)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        // Инициализация виджетов
        noConnectionLayout = findViewById(R.id.no_connect_layout)
        retryButton = findViewById(R.id.button_retry)
        // Находим кнопку по ее id
        val loginButton = findViewById<Button>(R.id.login_button)
        val registerButton = findViewById<Button>(R.id.register_button)


        // Устанавливаем обработчик нажатия на кнопку
        loginButton.setOnClickListener {
            // Переход на другую активность
            val intent = Intent(this, Settings::class.java)
            startActivity(intent)
        }
        // Обработка нажатия на кнопку "Зарегистрироваться"
        registerButton.setOnClickListener {
            val intent = Intent(this, SignUp1::class.java)
            startActivity(intent)
        }
    }

    private fun isInternetAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
        return networkCapabilities != null && networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}




