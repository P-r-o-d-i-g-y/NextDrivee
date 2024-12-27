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

class CarPhotos : AppCompatActivity() {

    private lateinit var selectedImageView: ImageView
    private lateinit var photoMain: ImageView
    private var isPhoto1Uploaded = false
    private var photoMainUri: Uri? = null
    private var photoUris: MutableList<Uri?> = mutableListOf(null, null, null, null)  // photo2-5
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
        val carLocation = intent.getStringExtra("car_location")
        val carPrice = intent.getIntExtra("car_price", 0)
        val year = intent.getStringExtra("year")
        val brand = intent.getStringExtra("brand")
        val name = intent.getStringExtra("name")
        val gearbox = intent.getStringExtra("gearbox")
        val fuel = intent.getStringExtra("fuel")
        val description = intent.getStringExtra("description")

        // Инициализация ImageView
        photoMain = findViewById(R.id.photo1)
        val photo2: ImageView = findViewById(R.id.photo2)
        val photo3: ImageView = findViewById(R.id.photo3)
        val photo4: ImageView = findViewById(R.id.photo4)
        val photo5: ImageView = findViewById(R.id.photo5)
        val nextButton: Button = findViewById(R.id.login_button)

        // Устанавливаем обработчик нажатия на каждое изображение
        setImagePicker(photoMain)
        setImagePicker(photo2)
        setImagePicker(photo3)
        setImagePicker(photo4)
        setImagePicker(photo5)


        // Обработка нажатия на кнопку "Далее"
        nextButton.setOnClickListener {
            if (isPhoto1Uploaded) {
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
    private fun setImagePicker(imageView: ImageView) {
        imageView.setOnClickListener {
            selectedImageView = imageView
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
                    selectedImageView.setImageBitmap(bitmap)  // Устанавливаем изображение в выбранный ImageView
                    // Проверяем, является ли это главное фото (photo1)
                    if (selectedImageView.id == R.id.photo1) {
                        isPhoto1Uploaded = true
                        clearError(photoMain)  // Убираем красную рамку
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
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