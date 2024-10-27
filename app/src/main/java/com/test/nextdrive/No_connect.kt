package com.test.nextdrive

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
//виджеты
import android.widget.Button
//переход с активити
import android.content.Intent
import android.widget.Toast
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities


class No_connect : AppCompatActivity() {

    private lateinit var retryButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_no_connect)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Инициализация кнопки
        retryButton = findViewById(R.id.button_retry)

        // Установка обработчика нажатия на кнопку
        retryButton.setOnClickListener {
            if (isInternetAvailable(this)) {
                // Если интернет доступен, закрыть текущую активность
                Toast.makeText(this, "Интернет подключен!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                // Если нет подключения, показать сообщение
                showNoConnectionMessage()
            }
        }

    }

    // Метод проверки доступности интернета
    private fun isInternetAvailable(context: Context): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork
        val networkCapabilities = connectivityManager.getNetworkCapabilities(network)
        return networkCapabilities != null && networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // Метод показа сообщения об отсутствии подключения
    private fun showNoConnectionMessage() {
        Toast.makeText(this, "Проверьте подключение к интернету.", Toast.LENGTH_SHORT).show()
    }

}