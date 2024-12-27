package com.test.nextdrive

import android.app.Activity
import android.content.Intent
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.view.View
import android.widget.Button
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.io.InputStream
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream

class CarPhotos : AppCompatActivity() {

    private lateinit var selectedImageView: ImageView
    private lateinit var photoMain: ImageView
    private var isPhoto1Uploaded = false
    private var photoMainUri: String? = null  // Сохраняем путь к файлу как строку
    private var photoUris: MutableList<String?> = mutableListOf(null, null, null, null)  // photo2-5
    private val PICK_IMAGE_REQUEST = 1  // Уникальный код запроса
    private var selectedPhotoIndex = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_car_photos)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val carLocation = intent.getStringExtra("car_location")!!
        val price = intent.getIntExtra("car_price", 0)
        val yearString = intent.getStringExtra("year")!!  // Получаем строку
        val year = yearString.toIntOrNull() ?: 0
        val brand = intent.getStringExtra("brand")!!
        val name = intent.getStringExtra("name")!!
        val gearbox = intent.getStringExtra("gearbox")!!
        val fuel = intent.getStringExtra("fuel")!!
        val description = intent.getStringExtra("description")!!

        // Инициализация ImageView
        photoMain = findViewById(R.id.photo1)
        val photo2: ImageView = findViewById(R.id.photo2)
        val photo3: ImageView = findViewById(R.id.photo3)
        val photo4: ImageView = findViewById(R.id.photo4)
        val photo5: ImageView = findViewById(R.id.photo5)
        val nextButton: Button = findViewById(R.id.login_button)

        // Устанавливаем обработчики
        setImagePicker(photoMain, 0)
        setImagePicker(photo2, 1)
        setImagePicker(photo3, 2)
        setImagePicker(photo4, 3)
        setImagePicker(photo5, 4)


        // Обработка нажатия на кнопку "Далее"
        nextButton.setOnClickListener {
            if (isPhoto1Uploaded) {
                CoroutineScope(Dispatchers.IO).launch {
                    saveCarToDatabase(
                        name, brand, price, description, carLocation,
                        gearbox, fuel, year
                    )
                }
                val intent = Intent(this, Success::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Главное фото должно быть загружено", Toast.LENGTH_SHORT).show()
                highlightError(photoMain)  // Подсвечиваем рамку красным
            }
        }

        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            finish()
        }
    }
    // Функция для установки обработчика нажатия для выбора изображения
    private fun setImagePicker(imageView: ImageView, index: Int) {
        imageView.setOnClickListener {
            selectedImageView = imageView
            selectedPhotoIndex = index
            val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
            startActivityForResult(intent, PICK_IMAGE_REQUEST)
        }
    }

    // Обработка результата выбора изображения
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK) {
            val imageUri: Uri? = data?.data
            imageUri?.let {
                try {
                    val inputStream: InputStream? = contentResolver.openInputStream(it)
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    selectedImageView.setImageBitmap(bitmap)

                    val copiedUri = copyFileToInternalStorage(it, "photo_${System.currentTimeMillis()}.jpg")

                    if (selectedPhotoIndex == 0) {
                        isPhoto1Uploaded = true
                        photoMainUri = copiedUri  // Сохраняем путь к главному фото
                        clearError(photoMain)
                    } else {
                        photoUris[selectedPhotoIndex - 1] = copiedUri
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
    // Сохранение в базу данных
    private suspend fun saveCarToDatabase(
        name: String,
        brand: String,
        price: Int,
        description: String,
        location: String,
        transmission: String,
        fuel: String,
        year: Int
    ) {
        val carDao = AppDatabase.getDatabase(applicationContext).getCarDao()
        val carEntity = CarEntity(
            name = name,
            brand = brand,
            price = price,
            description = description,
            location = location,
            transmission = transmission,
            fuel = fuel,
            year = year,
            photo1 = photoMainUri,  // Сохраняем путь к файлу
            photo2 = photoUris[0],
            photo3 = photoUris[1],
            photo4 = photoUris[2],
            photo5 = photoUris[3]
        )
        carDao.insertCar(carEntity)
    }
    // Копирование файла во внутреннее хранилище
    private fun copyFileToInternalStorage(uri: Uri, fileName: String): String? {
        return try {
            val inputStream = contentResolver.openInputStream(uri) ?: return null
            val file = File(filesDir, fileName)
            val outputStream = FileOutputStream(file)

            val buffer = ByteArray(1024)
            var length: Int
            while (inputStream.read(buffer).also { length = it } > 0) {
                outputStream.write(buffer, 0, length)
            }

            inputStream.close()
            outputStream.close()

            file.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
    // Подсветка ошибки (тонкая красная рамка)
    private fun highlightError(imageView: ImageView) {
        val drawable = GradientDrawable()
        drawable.setStroke(5, Color.RED)  // Толщина рамки 5px
        drawable.setColor(Color.TRANSPARENT)  // Прозрачный фон
        imageView.background = drawable
    }

    // Удаление ошибки (убрать рамку)
    private fun clearError(imageView: ImageView) {
        imageView.background = null  // Убираем фоновый drawable
    }

}