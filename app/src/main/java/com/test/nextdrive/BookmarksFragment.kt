package com.test.nextdrive

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Car
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager



class BookmarksFragment : Fragment() {
    private lateinit var favouritesRecyclerView: RecyclerView
    private lateinit var carAdapter: CarAdapter

    // Список избранных автомобилей
    private val favouritesList = listOf(
        Car(1,"S 500 Sedan", "Mercedes-Benz", 2500, R.drawable.iris,"A/T", "Электричество"),
        Car(2,"Tesla Model S", "Tesla", 3000, R.drawable.iris, "A/T","Бензин")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Замените `R.layout.fragment_bookmarks` на ваш макет для закладок
        val view = inflater.inflate(R.layout.fragment_bookmark, container, false)

        // Инициализация RecyclerView
        favouritesRecyclerView = view.findViewById(R.id.carRecyclerView)
        favouritesRecyclerView.layoutManager = LinearLayoutManager(requireContext())


        // Устанавливаем адаптер с двумя обработчиками
        carAdapter = CarAdapter(
            favouritesList,
            onBookClick = { car ->
                // Переход на Checkout активити
                val intent = Intent(requireContext(), Checkout::class.java).apply {
                    putExtra("car_name", car.name)
                    putExtra("car_details", car.details)
                    putExtra("car_image", car.imageResId)
                    putExtra("car_price", car.price)
                }
                startActivity(intent)
            },
            onDetailsClick = { car ->
                val fragment = DetailsFragment().apply {
                    arguments = Bundle().apply {
                        putString("car_name", car.name)
                        putString("car_details", car.details)
                        putInt("car_image", car.imageResId)
                        putInt("car_price", car.price)
                    }
                }
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        )
        favouritesRecyclerView.adapter = carAdapter

        return view


    }
}