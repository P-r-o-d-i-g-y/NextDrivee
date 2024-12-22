package com.test.nextdrive

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.MotionEvent
import android.widget.EditText
import android.widget.TextView
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Login : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Обработка видимости пароля
        val passwordInput = findViewById<EditText>(R.id.password_input)
        val emailInput = findViewById<EditText>(R.id.email_input)
        val loginButton = findViewById<Button>(R.id.login_button)
        val registerLink = findViewById<TextView>(R.id.register_link)
        var isPasswordVisible = false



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

        // Добавление обработки нажатия на кнопку "Войти"
        loginButton.setOnClickListener {
            val email = emailInput.text.toString().trim()
            val password = passwordInput.text.toString().trim()

            // Сбрасываем ошибки
            resetError(emailInput)
            resetError(passwordInput)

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

            // Если все поля валидны, можно выполнить дальнейшие действия
            if (isValid) {
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        val database = AppDatabase.getDatabase(applicationContext)
                        val userDao = database.getDao()

                        // Ищем пользователя по email
                        val user = userDao.getUserByEmail(email)

                        if (user != null) {
                            // Пользователь найден, проверяем пароль
                            if (user.password == password) {
                                // Сохраняем ID пользователя в SharedPreferences
                                val sharedPref = getSharedPreferences("NextDrivePrefs", Context.MODE_PRIVATE)
                                with(sharedPref.edit()) {
                                    putInt("USER_ID", user.id!!)
                                    apply()
                                }

                                // Переход на экран настроек
                                runOnUiThread {
                                    Toast.makeText(this@Login, "Успешный вход!", Toast.LENGTH_SHORT).show()
                                    val settingsIntent  = Intent(this@Login, Settings::class.java)
                                    // Переход сначала на LoadingActivity с передачей следующего экрана
                                    val loadingIntent = Intent(this@Login, LoadingActivity::class.java).apply {
                                        putExtra("nextScreenIntent", settingsIntent)
                                    }
                                    startActivity(loadingIntent)
                                    finish() // Завершаем Login Activity, чтобы не возвращаться назад
                                }
                            } else {
                                // Пароль неверный
                                runOnUiThread {
                                    Toast.makeText(this@Login, "Неверный пароль.", Toast.LENGTH_SHORT).show()
                                }
                            }
                        } else {
                            // Пользователь с таким email не найден
                            runOnUiThread {
                                Toast.makeText(this@Login, "Пользователь с таким email не найден.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        runOnUiThread {
                            Toast.makeText(this@Login, "Ошибка доступа к базе данных.", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            } else {
                Toast.makeText(this, "Заполните корректно все поля", Toast.LENGTH_SHORT).show()
            }
        }

        // Переход на экран регистрации
        registerLink.setOnClickListener {
            val intent = Intent(this, SignUp1::class.java)
            startActivity(intent)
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