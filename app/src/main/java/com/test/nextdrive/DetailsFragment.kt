package com.test.nextdrive

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.viewpager2.widget.ViewPager2
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [DetailsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class DetailsFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null
    private var carId: Int = -1
    private var carName: String? = null
    private var carDetails: String? = null
    private var carImages: List<Any> = listOf()
    private var carPrice: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
            carId = it.getInt("car_id", -1)  // Получаем carId из аргументов
            carName = it.getString("car_name")
            carDetails = it.getString("car_details")
            carPrice = it.getInt("car_price", 0)

            // Извлекаем массив изображений
            carImages = listOf(
                it.getParcelable<Uri>("car_image") ?: it.getInt("car_image", 0),
                it.getParcelable<Uri>("car_image2") ?: it.getInt("car_image2", 0),
                it.getParcelable<Uri>("car_image3") ?: it.getInt("car_image3", 0),
                it.getParcelable<Uri>("car_image4") ?: it.getInt("car_image4", 0),
                it.getParcelable<Uri>("car_image5") ?: it.getInt("car_image5", 0)
            ).filter { image ->
                when (image) {
                    is Int -> image != 0  // Убираем заглушки (0)
                    is Uri -> image.toString().isNotEmpty()  // Убираем пустые Uri
                    else -> false
                }
            }



//            // Логируем загруженные изображения
//            carImages.forEach { resId ->
//                Log.d("DetailsFragment", "Loaded image: $resId")
//            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_details, container, false)

        val heartButton: ImageView = view.findViewById(R.id.mark_button)
        val isFavoriteFromArgs = arguments?.getBoolean("is_favorite", false) ?: false
        var isFavorite = isFavoriteFromArgs  // Сохраняем начальное состояние

        val carLocationTextView: TextView = view.findViewById(R.id.car_location)
        carLocationTextView.text = "Загрузка местоположения..."

        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(requireContext())
            val carDao = db.getCarDao()
            val location = carDao.getCarLocationById(carId) ?: "Не указано"

            CoroutineScope(Dispatchers.Main).launch {
                carLocationTextView.text = location
            }
        }


        // Устанавливаем начальное состояние сердечка
        heartButton.setImageResource(
            if (isFavorite) R.drawable.heart_mark_fill else R.drawable.heart_mark
        )

        // Устанавливаем данные автомобил
        val carTitleTextView: TextView = view.findViewById(R.id.car_title)
        val carImagePager: ViewPager2 = view.findViewById(R.id.car_image_pager)
        val carDescriptionTextView: TextView = view.findViewById(R.id.car_description)
        val carPriceTextView: TextView = view.findViewById(R.id.car_price)

        carTitleTextView.text = carName
        carDescriptionTextView.text = carDetails

        // Устанавливаем текст с ценой и "/день"
        carPriceTextView.text = "$carPrice₽/день"

        // Устанавливаем адаптер для ViewPager2
        carImagePager.adapter = CarImageAdapter(carImages)

        // Обработчик нажатия на кнопку "Назад" КРУТАЯ ШТУКА
        val backButton: View = view.findViewById(R.id.back)
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()  // Вернуться на предыдущий фрагмент
        }

        // Проверяем, является ли автомобиль избранным
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(requireContext())
            val favoriteDao = db.getFavoriteDao()
            val userId = getCurrentUserId()  // Функция для получения текущего пользователя
            val isInFavorites  = favoriteDao.isFavorite(userId, carId) != null

            isFavorite = isInFavorites

            CoroutineScope(Dispatchers.Main).launch {
                heartButton.setImageResource(
                    if (isFavorite) R.drawable.heart_mark_fill else R.drawable.heart_mark
                )
            }
        }


        // Обработка нажатия на сердечко
        heartButton.setOnClickListener {
            CoroutineScope(Dispatchers.IO).launch {
                val db = AppDatabase.getDatabase(requireContext())
                val favoriteDao = db.getFavoriteDao()
                val userId = getCurrentUserId()

                if (isFavorite) {
                    favoriteDao.removeFromFavorites(userId, carId)
                } else {
                    favoriteDao.addToFavorites(FavoriteEntity(userId = userId, carId = carId))
                }

                isFavorite = !isFavorite

                // Обновляем UI
                CoroutineScope(Dispatchers.Main).launch {
                    heartButton.setImageResource(
                        if (isFavorite) R.drawable.heart_mark_fill else R.drawable.heart_mark
                    )
                    val message = if (isFavorite) "Добавлено в избранное" else "Удалено из избранного"
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Обработчик нажатия на кнопку "Забронировать"
        val bookButton: Button = view.findViewById(R.id.book_button)
        bookButton.setOnClickListener {
            val intent = Intent(requireContext(), Checkout::class.java).apply {
                putExtra("car_id", carId)
                putExtra("car_name", carName)
                putExtra("car_details", carDetails)
                val firstImage = carImages[0]
                when (firstImage) {
                    is Int -> putExtra("car_image", firstImage)  // Int (drawable ресурс)
                    is Uri -> putExtra("car_image_uri", firstImage.toString())  // Uri (путь к файлу)
                }
                putExtra("car_price", carPrice)
            }
            startActivity(intent)
        }


        return view
    }

    private fun getImageResId(photoName: String?): Int {
        return if (photoName != null) {
            requireContext().resources.getIdentifier(photoName, "drawable", requireContext().packageName)
        } else {
            R.drawable.iris  // Заглушка для авто без фото
        }
    }
    // Пример получения текущего пользователя (можно заменить на свой метод)
    private fun getCurrentUserId(): Int {
        val sharedPref = requireContext().getSharedPreferences("NextDrivePrefs", Context.MODE_PRIVATE)
        return sharedPref.getInt("USER_ID", -1)  // Если ID нет, вернется -1
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment DetailsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String,
                        param2: String,
                        carId: Int,
                        carName: String,
                        carDetails: String,
                        carPrice: Int,
                        carImages: List<Any>
        ) = DetailsFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_PARAM1, param1)
                putString(ARG_PARAM2, param2)
                putInt("car_id", carId)
                putString("car_name", carName)
                putString("car_details", carDetails)
                putInt("car_price", carPrice)

                carImages.forEachIndexed { index, image ->
                    when (image) {
                        is Int -> putInt("car_image${if (index == 0) "" else index + 1}", image)
                        is Uri -> putParcelable(
                            "car_image${if (index == 0) "" else index + 1}",
                            image
                        )
                    }
                }
            }
        }
    }
}