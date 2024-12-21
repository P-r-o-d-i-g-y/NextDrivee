package com.test.nextdrive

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
            Booking("Mercedes-Benz S 500 Sedan", "Начало аренды: 08:00, 27 сентября 2024"),
            Booking("BMW 3 Series", "Аренда завершена, 22 сентября 2024"),
            Booking("Audi A4", "Аренда отменена, 17 сентября 2024")
        )

        bookingAdapter = BookingAdapter(bookingList)
        bookingsRecyclerView.adapter = bookingAdapter
    }
}