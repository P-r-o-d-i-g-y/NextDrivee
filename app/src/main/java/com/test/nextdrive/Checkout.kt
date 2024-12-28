package com.test.nextdrive

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.view.View
import android.widget.ImageView
import android.widget.Button
import android.widget.TextView
import android.app.DatePickerDialog
import android.content.Context
import android.net.Uri
import android.widget.Toast
import java.util.*
import java.text.SimpleDateFormat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch





class Checkout : AppCompatActivity() {

    private lateinit var startDateTextView: TextView
    private lateinit var endDateTextView: TextView
    private lateinit var daysBookTextView: TextView
    private lateinit var daysInsuranceTextView: TextView
    private lateinit var finalPriceTextView: TextView
    private lateinit var locationTextView: TextView
    private lateinit var carNameTextView: TextView
    private lateinit var carBrandTextView: TextView
    private lateinit var carImageView: ImageView
    private lateinit var carPriceTextView2: TextView
    private lateinit var carPriceTextView: TextView

    private var carId: Int = -1
    private var carPrice: Int = 0
    private var userId: Int = -1
    private var startDate: Calendar = Calendar.getInstance()
    private var endDate: Calendar = Calendar.getInstance()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_checkout)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Получение id автомобиля из Intent
        carId = intent.getIntExtra("car_id", -1)
        userId = getCurrentUserId()

        // Инициализация элементов
        startDateTextView = findViewById(R.id.start_date)
        endDateTextView = findViewById(R.id.end_date)
        daysBookTextView = findViewById(R.id.days_book)
        daysInsuranceTextView = findViewById(R.id.days_book_insurance)
        finalPriceTextView = findViewById(R.id.final_price)
        locationTextView = findViewById(R.id.location)
        // Новые элементы
        carNameTextView = findViewById(R.id.carName)
        carBrandTextView = findViewById(R.id.carBrand)
        carImageView = findViewById(R.id.carImage)
        carPriceTextView2 = findViewById(R.id.carPrice_2)
        carPriceTextView = findViewById(R.id.carPrice)


        // Устанавливаем слушатели для выбора даты
        startDateTextView.setOnClickListener { showDatePicker(true) }
        endDateTextView.setOnClickListener { showDatePicker(false) }

        // Загружаем данные автомобиля
        loadCarData(carId)

        // Обработчик нажатия на кнопку "Назад"
        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            finish()  // Закрываем CheckoutActivity и возвращаемся назад
        }

        // Переход на SuccessfulActivity по кнопке "Продолжить"
        val continueButton: Button = findViewById(R.id.continue_button)
        continueButton.setOnClickListener {
            saveRentalToDb()
            val intent = Intent(this, Successful::class.java)
            startActivity(intent)
            finish()  // Закрываем текущую активити
        }
    }

    // Функция для отображения DatePickerDialog
    private fun showDatePicker(isStart: Boolean) {
        val calendar = if (isStart) startDate else endDate
        DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(year, month, day)
                updateDates()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    // Функция для обновления дат в TextView
    private fun updateDates() {
        val dateFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        val timePrefix = "08:00, "  // Время перед датой
        startDateTextView.text = timePrefix + dateFormat.format(startDate.time)
        endDateTextView.text = timePrefix + dateFormat.format(endDate.time)

        // Подсчитываем количество дней
        val days = calculateDays()
        daysBookTextView.text = "Аренда автомобиля x${days} дней"
        daysInsuranceTextView.text = "Страховка x${days} дней"

        // Пересчитываем цену
        val finalPrice = (days * carPrice) + (days * 300)
        finalPriceTextView.text = "$finalPrice₽"
    }

    // Подсчет количества дней аренды
    private fun calculateDays(): Int {
        val diff = endDate.timeInMillis - startDate.timeInMillis
        return (diff / (1000 * 60 * 60 * 24)).toInt() + 1
    }

    // Загрузка данных автомобиля по его id
    private fun loadCarData(carId: Int) {
        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(applicationContext)
            val car = db.getCarDao().getCarById(carId)

            if (car != null) {
                carPrice = car.price
                val location = car.location

                runOnUiThread {
                    locationTextView.text = location
                    carNameTextView.text = car.name
                    carBrandTextView.text = car.brand
                    carPriceTextView2.text = "${car.price}₽/день"
                    carPriceTextView.text = "${car.price}₽ в день"

                    // Получаем car_image из Intent
                    val carImageResId = intent.getIntExtra("car_image", -1)
                    val carImageUri = intent.getStringExtra("car_image_uri")

                    if (carImageUri != null) {
                        carImageView.setImageURI(Uri.parse(carImageUri))  // Устанавливаем Uri как изображение
                    } else if (carImageResId != -1) {
                        carImageView.setImageResource(carImageResId)  // Устанавливаем drawable по ID
                    } else {
                        carImageView.setImageResource(R.drawable.iris)  // Заглушка, если ничего нет
                    }
                }
            } else {
                runOnUiThread {
                    Toast.makeText(this@Checkout, "Автомобиль не найден", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }

    // Сохранение аренды в базу данных
    private fun saveRentalToDb() {
        val days = calculateDays()

        val rental = RentalEntity(
            userId = userId,
            carId = carId,
            startDate = startDateTextView.text.toString(),
            endDate = endDateTextView.text.toString(),
            status = "Активна"
        )

        CoroutineScope(Dispatchers.IO).launch {
            val db = AppDatabase.getDatabase(applicationContext)
            db.getRentalDao().insertRental(rental)

            runOnUiThread {
                Toast.makeText(this@Checkout, "Аренда успешно оформлена!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // Получение ID текущего пользователя
    private fun getCurrentUserId(): Int {
        val sharedPref = getSharedPreferences("NextDrivePrefs", Context.MODE_PRIVATE)
        return sharedPref.getInt("USER_ID", -1)
    }
    // Функция для получения ID изображения из drawable
    private fun getImageResId(photoName: String?): Int {
        return if (photoName != null) {
            resources.getIdentifier(photoName, "drawable", packageName)
        } else {
            R.drawable.iris  // Фото по умолчанию
        }
    }
}