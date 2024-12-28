package com.test.nextdrive

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Car
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File


class BookmarksFragment : Fragment() {
    private lateinit var favouritesRecyclerView: RecyclerView
    private lateinit var carAdapter: CarAdapter
    private var favouritesList: List<Car> = listOf()

    // Список избранных автомобилей
//    private val favouritesList = listOf(
//        Car(1,"S 500 Sedan", "Mercedes-Benz", 2500, R.drawable.iris,"A/T", "Электричество"),
//        Car(2,"Tesla Model S", "Tesla", 3000, R.drawable.iris, "A/T","Бензин")
//    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Замените `R.layout.fragment_bookmarks` на ваш макет для закладок
        val view = inflater.inflate(R.layout.fragment_bookmark, container, false)

        // Инициализация RecyclerView
        favouritesRecyclerView = view.findViewById(R.id.carRecyclerView)
        favouritesRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Загружаем избранные машины из базы данных
        loadFavouriteCars()

        // Устанавливаем адаптер с двумя обработчиками
        carAdapter = CarAdapter(
            favouritesList,
            onBookClick = { car ->
                // Переход на Checkout активити
                val intent = Intent(requireContext(), Checkout::class.java).apply {
                    putExtra("car_id", car.id)
                    putExtra("car_name", car.name)
                    putExtra("car_details", car.details)
                    // Проверяем тип car.imageResId
                    when (car.imageResId) {
                        is Int -> putExtra("car_image", car.imageResId as Int)
                        is Uri -> putExtra("car_image_uri", car.imageResId.toString())  // Сохраняем Uri как строку
                    }
                    putExtra("car_price", car.price)
                }
                startActivity(intent)
            },
            onDetailsClick = { car ->
                val fragment = DetailsFragment().apply {
                    arguments = Bundle().apply {
                        putString("car_name", "${car.name} (${car.year})")
                        putString("car_details", car.description)
                        when (car.imageResId) {
                            is Int -> putInt("car_image", car.imageResId)
                            is Uri -> putParcelable("car_image", car.imageResId)
                        }
                        putInt("car_price", car.price)
                        putInt("car_id", car.id)  // Добавляем car_id для проверки
                        putBoolean("is_favorite", car.isFavorite)


                        // Передаем остальные изображения
                        car.images.forEachIndexed { index, res ->
                            when (res) {
                                is Int -> putInt("car_image${index + 1}", res)
                                is Uri -> putParcelable("car_image${index + 1}", res)
                            }
                        }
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
    private fun loadFavouriteCars() {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(requireContext())
            val favoriteDao = db.getFavoriteDao()
            val carDao = db.getCarDao()

            // Получаем все избранные машины пользователя
            val favoriteEntities = favoriteDao.getFavoritesByUserId(getCurrentUserId())

            // Достаем список ID машин
            val carIds = favoriteEntities.map { it.carId }

            if (carIds.isNotEmpty()) {
                // Запрашиваем машины по списку ID
                val carEntities = carDao.getCarsByIds(carIds)

                // Преобразуем CarEntity в Car
                val favouriteCars = carEntities.map { carEntity ->
                    val carImages = listOfNotNull(
                    carEntity.photo1?.let { getImageResId(it) },
                    carEntity.photo2?.let { getImageResId(it) },
                    carEntity.photo3?.let { getImageResId(it) },
                    carEntity.photo4?.let { getImageResId(it) },
                    carEntity.photo5?.let { getImageResId(it) }
                    )
                    // Проверяем избранное состояние
                    val isFavorite = favoriteDao.isFavorite(getCurrentUserId(), carEntity.id) != null

                    val carForCardName = carEntity.name
                    val carForDetailsName = "${carEntity.name} (${carEntity.year})"

                    Car(
                        id = carEntity.id,
                        name = carForCardName,
                        details = carEntity.brand,
                        price = carEntity.price,
                        imageResId = getImageResId(carEntity.photo1),
                        transmission = carEntity.transmission,
                        fuel = carEntity.fuel,
                        images = carImages,
                        description = carEntity.description,  // Передаем описание для Details
                        year = carEntity.year,
                        isFavorite = isFavorite
                    )
                }

                // Обновляем адаптер в главном потоке
                CoroutineScope(Dispatchers.Main).launch {
                    favouritesList = favouriteCars
                    carAdapter.updateList(favouritesList)
                }
            } else {
                // Обновляем адаптер пустым списком
                CoroutineScope(Dispatchers.Main).launch {
                    favouritesList = emptyList()
                    carAdapter.updateList(favouritesList)
                    Toast.makeText(requireContext(), "Избранных автомобилей нет", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // Получение ID текущего пользователя
    private fun getCurrentUserId(): Int {
        val sharedPref = requireContext().getSharedPreferences("NextDrivePrefs", Context.MODE_PRIVATE)
        return sharedPref.getInt("USER_ID", -1)  // -1 если ID не найден
    }
    private fun getImageResId(photoName: String?): Any {
        return if (photoName != null) {
            val resId = requireContext().resources.getIdentifier(photoName, "drawable", requireContext().packageName)
            if (resId != 0) {
                resId  // Возвращаем ID ресурса из drawable
            } else {
                val file = File(photoName)
                if (file.exists()) {
                    Uri.fromFile(file)  // Возвращаем Uri для файла из внутреннего хранилища
                } else {
                    R.drawable.tesla5  // Заглушка, если файл не найден
                }
            }
        } else {
            R.drawable.tesla5  // Заглушка по умолчанию
        }
    }
}