package com.test.nextdrive

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.content.Intent
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.view.ViewGroup

class AddCar2 : AppCompatActivity() {
    private lateinit var yearInput: EditText
    private lateinit var brandInput: EditText
    private lateinit var nameInput: EditText
    private lateinit var mileageInput: EditText
    private lateinit var descriptionInput: EditText
    private lateinit var nextButton: Button
    private lateinit var gearboxSpinner: Spinner
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_car2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        // Получение переданного значения из Intent
        val carLocation = intent.getStringExtra("car_location")

        // Инициализация полей ввода
        yearInput = findViewById(R.id.year_input)
        brandInput = findViewById(R.id.brand_input)
        nameInput = findViewById(R.id.name_input)
        mileageInput = findViewById(R.id.mileage_input)
        descriptionInput = findViewById(R.id.description_input)
        nextButton = findViewById(R.id.login_button)

        // Слушатель для проверки заполнения полей
        val textWatcher = object : android.text.TextWatcher {
            override fun afterTextChanged(s: android.text.Editable?) {
                checkFields()
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        }

        val gearboxSpinner: Spinner = findViewById(R.id.gearbox_spinner)
        // Создаем список с hint и вариантами
        val gearboxOptions = arrayOf("Трансмиссия", "M/T", "A/T")

        // Создаем адаптер
        val adapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            gearboxOptions
        ) {
            override fun isEnabled(position: Int): Boolean {
                return position != 0  // Делаем первый элемент (hint) неактивным
            }

            override fun getDropDownView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getDropDownView(position, convertView, parent)
                val textView = view as TextView
                if (position == 0) {
                    textView.setTextColor(Color.GRAY)  // Серый цвет для подсказки
                } else {
                    textView.setTextColor(Color.BLACK)
                }
                return view
            }
        }

        // Применяем адаптер к Spinner
        gearboxSpinner.adapter = adapter

        // Устанавливаем подсказку по умолчанию
        gearboxSpinner.setSelection(0)



        // Привязываем слушатель к каждому полю
        yearInput.addTextChangedListener(textWatcher)
        brandInput.addTextChangedListener(textWatcher)
        nameInput.addTextChangedListener(textWatcher)
        mileageInput.addTextChangedListener(textWatcher)
        descriptionInput.addTextChangedListener(textWatcher)

        // Кнопка перехода на следующую активность
        nextButton.setOnClickListener {
            val isValid = validateFields()
            if (isValid) {
                val intent = Intent(this, CarPhotos::class.java)
                intent.putExtra("car_location", carLocation)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Пожалуйста, заполните все поля.", Toast.LENGTH_SHORT).show()
            }
        }

        val backButton: View = findViewById(R.id.back)
        backButton.setOnClickListener {
            finish()
        }

    }
    // Проверка, что все поля заполнены
    private fun checkFields() {
        val isAllFilled = yearInput.text.toString().trim().isNotEmpty() &&
                brandInput.text.toString().trim().isNotEmpty() &&
                nameInput.text.toString().trim().isNotEmpty() &&
                gearboxSpinner.selectedItemPosition != 0 &&
                mileageInput.text.toString().trim().isNotEmpty() &&
                descriptionInput.text.toString().trim().isNotEmpty()

        if (isAllFilled) {
            enableButton(nextButton)
        } else {
            disableButton(nextButton)
        }
    }

    // Проверка и установка обводки в случае ошибки
    private fun validateFields(): Boolean {
        var isValid = true

        resetError(yearInput)
        resetError(brandInput)
        resetError(nameInput)
        resetError(mileageInput)
        resetError(descriptionInput)

        if (yearInput.text.toString().trim().isEmpty()) {
            setError(yearInput)
            isValid = false
        }
        if (brandInput.text.toString().trim().isEmpty()) {
            setError(brandInput)
            isValid = false
        }
        if (nameInput.text.toString().trim().isEmpty()) {
            setError(nameInput)
            isValid = false
        }
        if (gearboxSpinner.selectedItemPosition == 0) {
            Toast.makeText(this, "Выберите трансмиссию", Toast.LENGTH_SHORT).show()
            isValid = false
        }
        if (mileageInput.text.toString().trim().isEmpty()) {
            setError(mileageInput)
            isValid = false
        }
        if (descriptionInput.text.toString().trim().isEmpty()) {
            setError(descriptionInput)
            isValid = false
        }

        return isValid
    }

    // Установить красную обводку, если ошибка
    private fun setError(editText: EditText) {
        val drawable = editText.background as GradientDrawable
        drawable.setStroke(3, Color.RED)
        editText.background = drawable
    }

    // Сбросить обводку на исходную
    private fun resetError(editText: EditText) {
        val drawable = editText.background as GradientDrawable
        drawable.setStroke(3, Color.GRAY)
        editText.background = drawable
    }

    // Отключить кнопку и перекрасить в серый
    private fun disableButton(button: Button) {
        button.isEnabled = false
       // button.setTextColor(ContextCompat.getColor(this, android.R.color.white))
       // button.backgroundTintList = ContextCompat.getColorStateList(this, android.R.color.darker_gray)
    }

    // Активировать кнопку и вернуть цвет
    private fun enableButton(button: Button) {
        button.isEnabled = true
        //button.setTextColor(ContextCompat.getColor(this, android.R.color.white))
       // button.backgroundTintList = ContextCompat.getColorStateList(this, R.color.purple_700)
    }
}