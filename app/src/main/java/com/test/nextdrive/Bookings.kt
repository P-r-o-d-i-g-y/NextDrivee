package com.test.nextdrive

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Booking

class Bookings : AppCompatActivity() {

    private lateinit var bookingsRecyclerView: RecyclerView
    private lateinit var bookingAdapter: BookingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_bookings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        bookingsRecyclerView = findViewById(R.id.carRecyclerView)
        bookingsRecyclerView.layoutManager = LinearLayoutManager(this)

        val bookingList = listOf(
            Booking("S 500 Sedan","Mercedes-Benz", "08:00, 27 сентября 2024", "Начало аренды"),
            Booking("3 Series","BMW", "22 сентября 2024", "Аренда завершена"),
            Booking("A4", "Audi", "17 сентября 2024", "Аренда отменена")
        )


        // Инициализация адаптера с обработкой кликов
        bookingAdapter = BookingAdapter(bookingList) { booking ->
            val intent = Intent(this, BookingCar::class.java).apply {
                putExtra("car_name", booking.carName)
                putExtra("car_brand", booking.carBrand)
                putExtra("booking_details", booking.bookingDetails)
                putExtra("booking_status", booking.bookingStatus)
            }
            startActivity(intent)
        }


        bookingsRecyclerView.adapter = bookingAdapter
    }
}