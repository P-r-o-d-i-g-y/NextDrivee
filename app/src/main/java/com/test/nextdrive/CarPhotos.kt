package com.test.nextdrive

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CarPhotos : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_car_photos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val carLocation = intent.getStringExtra("car_location")
        val year = intent.getStringExtra("year")
        val brand = intent.getStringExtra("brand")
        val name = intent.getStringExtra("name")
        val gearbox = intent.getStringExtra("gearbox")
        val mileage = intent.getStringExtra("mileage")
        val description = intent.getStringExtra("description")








    }
}