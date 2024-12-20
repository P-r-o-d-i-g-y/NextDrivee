package com.test.nextdrive

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.MotionEvent
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.view.View
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class SignUp1 : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up1)
        // Удаление базы данных
        //applicationContext.deleteDatabase("data")
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        //бд
        val database = AppDatabase.getDatabase(applicationContext)
        val userDao = database.getDao()

        val emailInput = findViewById<EditText>(R.id.email_input)
        val passwordInput = findViewById<EditText>(R.id.password_input)
        val passwordRepeatInput = findViewById<EditText>(R.id.password_repeat_input)
        val termsCheckbox = findViewById<CheckBox>(R.id.terms_checkbox)
        val nextButton = findViewById<Button>(R.id.login_button)
        // Инициализация области с кнопкой "назад"
        val backArea = findViewById<View>(R.id.back)

        var isPasswordVisible = false
        var isPasswordRepeatVisible = false

        // Установка OnClickListener на область
        backArea.setOnClickListener {
            // Переход на экран "Authorization"
            val intent = Intent(this, Authorization::class.java)
            startActivity(intent)
            finish() // Закрытие текущего Activity
        }

        // Переключение видимости пароля по нажатию на иконку
        @Suppress("ClickableViewAccessibility")
        passwordInput.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (passwordInput.right - passwordInput.compoundDrawablePadding - passwordInput.compoundDrawables[2].bounds.width())) {
                    if (isPasswordVisible) {
                        passwordInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        passwordInput.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility_off, 0)
                        isPasswordVisible = false
                    } else {
                        passwordInput.inputType = InputType.TYPE_CLASS_TEXT
                        passwordInput.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility, 0)
                        isPasswordVisible = true
                    }
                    passwordInput.setSelection(passwordInput.text.length)
                    v.performClick() // вызов метода для доступности
                    return@setOnTouchListener true
                }
            }
            false
        }
        // Переключение видимости для повторного пароля
        @Suppress("ClickableViewAccessibility")
        passwordRepeatInput.setOnTouchListener { v, event ->
            if (event.action == MotionEvent.ACTION_UP) {
                if (event.rawX >= (passwordRepeatInput.right - passwordRepeatInput.compoundDrawablePadding - passwordRepeatInput.compoundDrawables[2].bounds.width())) {
                    if (isPasswordRepeatVisible) {
                        passwordRepeatInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                        passwordRepeatInput.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility_off, 0)
                        isPasswordRepeatVisible = false
                    } else {
                        passwordRepeatInput.inputType = InputType.TYPE_CLASS_TEXT
                        passwordRepeatInput.setCompoundDrawablesWithIntrinsicBounds(0, 0, R.drawable.ic_visibility, 0)
                        isPasswordRepeatVisible = true
                    }
                    passwordRepeatInput.setSelection(passwordRepeatInput.text.length)
                    v.performClick() // вызов метода для доступности
                    return@setOnTouchListener true
                }
            }
            false
        }






        // Проверка перед переходом на следующий экран
        nextButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()
            val passwordRepeat = passwordRepeatInput.text.toString().trim()

            // Сбрасываем ошибки
            resetError(emailInput)
            resetError(passwordInput)
            resetError(passwordRepeatInput)

            var isValid = true

            // Проверка: поле email должно быть заполнено и содержать "@" символ
            if (email.isEmpty() || !email.contains("@")) {
                setError(emailInput)
                isValid = false
            }

            // Проверка: поле password должно быть заполнено
            if (password.isEmpty()) {
                setError(passwordInput)
                isValid = false
            }

            // Проверка: поля повторного пароля и основного должны совпадать
            if (passwordRepeat != password) {
                setError(passwordRepeatInput)
                isValid = false
            }

            // Проверка: флажок условий должен быть отмечен
            if (!termsCheckbox.isChecked) {
                isValid = false
            }

            // Если все поля валидны, переход к следующему экрану
            if (isValid) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {


                        // Проверяем, есть ли пользователь с таким email
                        Log.d("DatabaseQuery", "Ищем пользователя с email: $email")
                        val existingUser = userDao.getUserByEmail(email)
                        if (existingUser != null) {
                            // Пользователь с таким email уже существует
                            runOnUiThread {
                                Toast.makeText(this@SignUp1, "Пользователь с таким email уже зарегистрирован.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            // Email уникален, переходим на следующий экран
                            runOnUiThread {
                                val intent = Intent(this@SignUp1, SignUp2::class.java)
                                intent.putExtra("email", email)
                                intent.putExtra("password", password)
                                startActivity(intent)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("DatabaseError", "Ошибка при доступе к базе данных", e)
                        runOnUiThread {
                            Toast.makeText(this@SignUp1, "Ошибка доступа к базе данных.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Пожалуйста, заполните все поля корректно.", Toast.LENGTH_SHORT).show()
            }
        }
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