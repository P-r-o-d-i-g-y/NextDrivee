package com.test.nextdrive

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Car
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HomeFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var searchEditText: EditText
    private lateinit var carRecyclerView: RecyclerView
    private lateinit var carAdapter: CarAdapter
    private var allCars: List<Car> = listOf()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        carRecyclerView = view.findViewById(R.id.carRecyclerView)
        carRecyclerView.layoutManager = LinearLayoutManager(requireContext())



        // Инициализация UI-компонентов
        searchEditText = view.findViewById(R.id.search)
        carRecyclerView = view.findViewById(R.id.carRecyclerView)
        carRecyclerView.layoutManager = LinearLayoutManager(requireContext())

        // Инициализация адаптера
        carAdapter = CarAdapter(
            listOf(),// Пустой список на старте
            onBookClick = { car ->
                val intent = Intent(requireContext(), Checkout::class.java).apply {
                    putExtra("car_name", car.name)
                    putExtra("car_details", car.details)
                    putExtra("car_price", car.price)
                    putExtra("car_id", car.id)

                    when (car.imageResId) {
                        is Int -> putExtra("car_image", car.imageResId as Int)
                        is Uri -> putExtra("car_image_uri", (car.imageResId as Uri).toString())
                    }
                }
                startActivity(intent)
            },
            onDetailsClick = { car ->
                val fragment = DetailsFragment().apply {
                    arguments = Bundle().apply {
                        putString("car_name", car.name)
                        putString("car_details", car.details)
                        when (car.imageResId) {
                            is Int -> putInt("car_image", car.imageResId)
                            is Uri -> putParcelable("car_image", car.imageResId)
                        }
                        // Передаем остальные изображения как в BookmarksFragment
                        car.images.forEachIndexed { index, res ->
                            when (res) {
                                is Int -> putInt("car_image${index + 1}", res)
                                is Uri -> putParcelable("car_image${index + 1}", res)
                            }
                        }
                        putInt("car_id", car.id)  // Добавляем car_id для проверки
                        putInt("car_price", car.price)
                    }
                }
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        )
        carRecyclerView.adapter = carAdapter

        // Загружаем автомобили из базы данных
        loadCarsFromDb()

        // Настройка слушателя изменений текста в поисковой строке
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().lowercase()
                filterCars(query)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        return view
    }
    private fun filterCars(query: String) {
        val filteredList = allCars.filter { it.name.lowercase().contains(query) }
        carAdapter.updateList(filteredList)
    }
    private fun loadCarsFromDb() {
        val database = AppDatabase.getDatabase(requireContext())
        val carDao = database.getCarDao()

        CoroutineScope(Dispatchers.IO).launch {
            val carsFromDb = carDao.getAllCars()
            val carList = carsFromDb.map { carEntity ->
                val carImages = mutableListOf<Any>()

                listOf(
                    carEntity.photo1,
                    carEntity.photo2,
                    carEntity.photo3,
                    carEntity.photo4,
                    carEntity.photo5
                ).filterNotNull().forEach { photo ->
                    carImages.add(getImageResId(photo))
                }

                Car(
                    id = carEntity.id,
                    name = carEntity.name,
                    details = carEntity.brand,
                    price = carEntity.price,
                    imageResId = getImageResId(carEntity.photo1),
                    transmission = carEntity.transmission,
                    fuel = carEntity.fuel,
                    images = carImages,
                    description = carEntity.description,
                    year = carEntity.year
                )
            }

            allCars = carList
            CoroutineScope(Dispatchers.Main).launch {
                carAdapter.updateList(carList) // Только обновляем список
            }

//            // Обновляем адаптер в главном потоке
//            CoroutineScope(Dispatchers.Main).launch {
//                carAdapter = CarAdapter(
//                    carList,
//                    onBookClick = { car ->
//                        val intent = Intent(requireContext(), Checkout::class.java)
//                        intent.putExtra("car_id", car.id)
//                        intent.putExtra("car_name", car.name)
//                        intent.putExtra("car_details", car.details)
//                        //intent.putExtra("car_image", car.imageResId)
//                        intent.putExtra("car_price", car.price)
//                        startActivity(intent)
//                    },
//                    onDetailsClick = { car ->
//                        val fragment = DetailsFragment.newInstance(
//                            param1 = "param1",
//                            param2 = "param2",
//                            carId = car.id,
//                            carName = "${car.name} (${car.year})",
//                            carDetails = car.description,
//                            carPrice = car.price,
//                            carImages = car.images  // Передаем все фото
//                        )
//                        parentFragmentManager.beginTransaction()
//                            .replace(R.id.fragment_container, fragment)
//                            .addToBackStack(null)
//                            .commit()
//                    }
//                )
//                carRecyclerView.adapter = carAdapter
//            }
        }
    }

    // Функция для получения ID изображения из drawable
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

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}