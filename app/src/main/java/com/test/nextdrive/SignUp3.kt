package com.test.nextdrive

import android.os.Bundle
//виджеты
import android.widget.EditText
import android.view.View
import android.widget.Button
import android.widget.Toast //всплывающие уведомления
import android.widget.ImageView
//интерактив с границами
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
//переход по формам
import android.content.Intent
//для галереи фото
import android.app.Activity
import android.provider.MediaStore
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
//для даты
import android.app.DatePickerDialog
import java.util.Calendar
import java.util.Locale
//для ограничения полей
import android.text.InputFilter
//бэк
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
//проверка доступа
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

class SignUp3 : AppCompatActivity() {
    private var avatarImageUri: Uri? = null // переменная изображения
    private var licensePhotoUri: Uri? = null // переменная для фото водительского удостоверения
    private var passportPhotoUri: Uri? = null // переменная для фото паспорта
    private var isLicensePhotoUploaded = false
    private var isPassportPhotoUploaded = false
    private lateinit var licenseImageView: ImageView
    private lateinit var passportImageView: ImageView


    private lateinit var licensePhotoLauncher: ActivityResultLauncher<Intent>
    private lateinit var passportPhotoLauncher: ActivityResultLauncher<Intent>
    //фото профиля
    private lateinit var avatarImageView: ImageView
    private lateinit var addAvatarButton: ImageView
    private lateinit var avatarPhotoLauncher: ActivityResultLauncher<Intent>
    private var isAvatarPhotoUploaded = false



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_sign_up3)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // бд

        // Получаем данные из Intent
        val email = intent.getStringExtra("email") ?: ""
        val password = intent.getStringExtra("password") ?: ""
        val firstName = intent.getStringExtra("firstName") ?: ""
        val lastName = intent.getStringExtra("lastName") ?: ""
        val middleName = intent.getStringExtra("middleName") ?: ""
        val birthday = intent.getStringExtra("birthday") ?: ""
        val gender = intent.getStringExtra("gender") ?: ""


        // Проверка и запрос разрешения
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 1)
        }

        // Настройка базы данных
        val database = AppDatabase.getDatabase(applicationContext)
        val userDao = database.getDao()

        // Инициализация полей
        val driverLicenseInput = findViewById<EditText>(R.id.driver_license_number)
        val issueDateInput = findViewById<EditText>(R.id.issue_date_input)
        // Инициализация виджетов с фото
        licenseImageView = findViewById(R.id.upload_license_photo)
        passportImageView = findViewById(R.id.upload_passport_photo)
        avatarImageView = findViewById(R.id.avatar_image)
        addAvatarButton = findViewById(R.id.add_photo_button)
        // Инициализация кнопки
        val nextButton = findViewById<Button>(R.id.login_button)
        val backArea = findViewById<View>(R.id.back)

        // Настройка launcher для аватара
        avatarPhotoLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageUri: Uri? = result.data?.data
                if (imageUri != null) {
                    avatarImageUri = Uri.parse(copyFileToInternalStorage(imageUri, "avatar_photo.jpg"))
                    avatarImageView.setImageURI(avatarImageUri)
                    isAvatarPhotoUploaded = true
                }
            }
        }


        // Настройка поля для номера водительского удостоверения: только цифры, максимум 10 символов
        driverLicenseInput.filters = arrayOf(InputFilter.LengthFilter(10))
        driverLicenseInput.inputType = android.text.InputType.TYPE_CLASS_NUMBER

        // Отключаем ввод текста для поля даты, чтобы можно было выбирать только через календарь
        issueDateInput.isFocusable = false
        issueDateInput.isClickable = true
        issueDateInput.setOnClickListener {
            showDatePickerDialog(issueDateInput)
        }

        // Переход на предыдущий экран при нажатии на область "Назад"
        backArea.setOnClickListener {
            val intent = Intent(this, SignUp2::class.java)
            startActivity(intent)
            finish()
        }


        // Настройка launchers для ВУ
        licensePhotoLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageUri: Uri? = result.data?.data
                if (imageUri != null) {
                    licensePhotoUri = Uri.parse(copyFileToInternalStorage(imageUri, "license_photo.jpg"))
                    licenseImageView.setImageURI(licensePhotoUri)
                    isLicensePhotoUploaded = true
                }
            }
        }
        // Настройка launcher для паспорта
        passportPhotoLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageUri: Uri? = result.data?.data
                if (imageUri != null) {
                    passportPhotoUri = Uri.parse(copyFileToInternalStorage(imageUri, "passport_photo.jpg"))
                    passportImageView.setImageURI(passportPhotoUri)
                    isPassportPhotoUploaded = true
                }
            }
        }

        // Обработка загрузки фото водительского удостоверения
        licenseImageView.setOnClickListener {
            openGallery(licensePhotoLauncher)
        }

        // Обработка загрузки фото паспорта
        passportImageView.setOnClickListener {
            openGallery(passportPhotoLauncher)
        }
        // Обработка нажатия на кнопку добавить фото
        addAvatarButton.setOnClickListener {
            openGallery(avatarPhotoLauncher)
        }


        // Проверка перед переходом на следующий экран
        nextButton.setOnClickListener {
            val driverLicense = driverLicenseInput.text.toString().trim()
            val issueDate = issueDateInput.text.toString().trim()

            // Сбрасываем ошибки
            resetError(driverLicenseInput)
            resetError(issueDateInput)

            var isValid = true

            // Проверка: номер ВУ должен быть заполнен и содержать ровно 10 цифр
            if (driverLicense.length != 10 || !driverLicense.matches(Regex("\\d{10}"))) {
                setError(driverLicenseInput)
                isValid = false
            }

            // Проверка: дата выдачи должна быть выбрана
            if (issueDate.isEmpty()) {
                setError(issueDateInput)
                isValid = false
            }

            // Проверка: фотографии должны быть загружены
            if (!isLicensePhotoUploaded) {
                isValid = false
            }
            if (!isPassportPhotoUploaded) {
                isValid = false
            }


            // Если все поля валидны, переход к следующему экрану
            if (isValid) {
                val intent = Intent(this, Congratulations::class.java)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Пожалуйста, заполните все поля корректно.", Toast.LENGTH_SHORT).show()
            }

            if (isValid) {
                CoroutineScope(Dispatchers.IO).launch {
                    // Создаем объект User
                    val user = User(
                        email = email,
                        password = password,
                        firstName = firstName,
                        lastName = lastName,
                        middleName = middleName,
                        birthday = birthday,
                        gender = gender,
                        profilePhotoUri  = avatarImageUri?.toString(),
                        driverLicenseNumber = driverLicense,
                        licenseIssueDate  = issueDate,
                        driverLicensePhotoUri = licensePhotoUri.toString(),
                        passportPhotoUri = passportPhotoUri.toString()
                    )

                    // Сохраняем в базу данных
                    userDao.insertUser(user)

                    // Переходим на следующий экран
                    runOnUiThread {
                        Toast.makeText(
                            this@SignUp3,
                            "Пользователь зарегистрирован!",
                            Toast.LENGTH_SHORT
                        ).show()
                        val intent = Intent(this@SignUp3, Congratulations::class.java)
                        startActivity(intent)
                    }
                }
            }
        }
    }

    // Копирование файла в локальное хранилище
    private fun copyFileToInternalStorage(uri: Uri, fileName: String): String? {
        return try {
            val inputStream: InputStream = contentResolver.openInputStream(uri) ?: return null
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



    private fun openGallery(launcher: ActivityResultLauncher<Intent>) {
        val intent = Intent().apply {
            action = Intent.ACTION_PICK
            setDataAndType(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, "image/*")
        }
        intent.type = "image/*" // Показываем только изображения
        launcher.launch(intent)
    }



    private fun showDatePickerDialog(issueDateInput: EditText) {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val formattedDate = String.format(Locale("ru", "RU"),"%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear)
            issueDateInput.setText(formattedDate)
        }, year, month, day)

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
        drawable.setStroke(3, Color.GRAY)
        editText.background = drawable
    }
}