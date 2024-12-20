package com.test.nextdrive

import android.os.Bundle
import android.widget.EditText
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.Calendar
import java.util.Locale


class SignUp2 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Извлекаем email и password из Intent
        val email = intent.getStringExtra("email") ?: ""
        val password = intent.getStringExtra("password") ?: ""


        // Инициализация поля для ввода даты
        val birthdayInput = findViewById<EditText>(R.id.birthday_input)
        // Инициализация поля для ввода текста
        val firstName = findViewById<EditText>(R.id.first_name_input)
        val lastName = findViewById<EditText>(R.id.second_name_input)
        val middleName = findViewById<EditText>(R.id.third_name_input)
        val genderGroup = findViewById<RadioGroup>(R.id.gender_group)
        val nextButton = findViewById<Button>(R.id.login_button)
        // Инициализация области с кнопкой "назад"
        val backArea = findViewById<View>(R.id.back)

        // Отключаем ввод текста
        birthdayInput.isFocusable = false
        birthdayInput.isClickable = true

        // Установка слушателя нажатий
        birthdayInput.setOnClickListener {
            showDatePickerDialog(birthdayInput)
        }
        // Установка OnClickListener на область
        backArea.setOnClickListener {
            // Переход на экран "Authorization"
            val intent = Intent(this, SignUp1::class.java)
            startActivity(intent)
            finish() // Закрытие текущего Activity
        }


        // Проверка перед переходом на следующий экран
        nextButton.setOnClickListener {
            val firstNameText = firstName.text.toString().trim()
            val lastNameText = lastName.text.toString().trim()
            val middleNameText = middleName.text.toString().trim()
            val birthdayText = birthdayInput.text.toString().trim()

            // Получение выбранного пола
            val selectedGender = when (genderGroup.checkedRadioButtonId) {
                R.id.radio_male -> "Мужской"
                R.id.radio_female -> "Женский"
                else -> ""
            }

            // Сбрасываем ошибки
            resetError(firstName)
            resetError(lastName)
            resetError(middleName)
            resetError(birthdayInput)

            var isValid = true

            // Проверка: поле имени не должно быть пустым
            if (firstNameText.isEmpty()) {
                setError(firstName)
                isValid = false
            }

            // Проверка: поле фамилии не должно быть пустым
            if (lastNameText.isEmpty()) {
                setError(lastName)
                isValid = false
            }

            // Проверка: поле отчества не должно быть пустым
            if (middleNameText.isEmpty()) {
                setError(middleName)
                isValid = false
            }

            // Проверка: дата должна быть выбрана
            if (birthdayText.isEmpty()) {
                setError(birthdayInput)
                isValid = false
            }

            // Проверка: выбран ли пол
            if (genderGroup.checkedRadioButtonId == -1) {
                isValid = false
            }

            // Если все поля валидны, переход к следующему экрану
            if (isValid) {
                val intent = Intent(this, SignUp3::class.java)
                // Добавляем переданные данные
                intent.putExtra("email", email) // Передаем email
                intent.putExtra("password", password) // Передаем password
                intent.putExtra("firstName", firstNameText)
                intent.putExtra("lastName", lastNameText)
                intent.putExtra("middleName", middleNameText)
                intent.putExtra("birthday", birthdayText)
                intent.putExtra("gender", selectedGender)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Пожалуйста, заполните все поля корректно.", Toast.LENGTH_SHORT).show()
            }
        }

    }

    private fun showDatePickerDialog(birthdayInput: EditText) {
        // Получаем текущую дату
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        // Создаем DatePickerDialog
        val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            // Форматируем дату и устанавливаем в EditText
            val formattedDate = String.format(Locale("ru", "RU"),"%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
            birthdayInput.setText(formattedDate)
        }, year, month, day)

        // Показываем диалог выбора даты
        datePickerDialog.show()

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
        drawable.setStroke(3, Color.GRAY) // Верните цвет к исходному
        editText.background = drawable
    }
}