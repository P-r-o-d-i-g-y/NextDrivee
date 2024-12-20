package com.test.nextdrive

import android.Manifest
import android.app.Activity
import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.ImageView
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.app.ActivityCompat
import java.io.File
import java.io.FileOutputStream

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [ProfileFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class ProfileFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var avatarImageView: ImageView
    private lateinit var addPhotoButton: ImageView
    private lateinit var photoPickerLauncher: ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
        // Настройка launcher для выбора изображения
        photoPickerLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val imageUri: Uri? = result.data?.data
                if (imageUri != null) {
                    try {
                        // Копирование изображения в хранилище
                        val copiedImageUri = Uri.parse(copyFileToInternalStorage(imageUri, "picked_photo.jpg"))

                        // Установка изображения в ImageView
                        avatarImageView.setImageURI(copiedImageUri)

                        // Обновление фото профиля в базе данных
                        val sharedPref = requireActivity().getSharedPreferences("NextDrivePrefs", Context.MODE_PRIVATE)
                        val userId = sharedPref.getInt("USER_ID", -1)
                        if (userId != -1) {
                            CoroutineScope(Dispatchers.IO).launch {
                                try {
                                    val database = AppDatabase.getDatabase(requireContext())
                                    val userDao = database.getDao()

                                    // Обновление URI в БД
                                    userDao.updateProfilePhoto(userId, copiedImageUri.toString())

                                    requireActivity().runOnUiThread {
                                        Toast.makeText(requireContext(), "Фото профиля обновлено!", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    requireActivity().runOnUiThread {
                                        Toast.makeText(requireContext(), "Ошибка при обновлении фото в базе данных.", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        Toast.makeText(requireContext(), "Ошибка при сохранении изображения.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Не удалось выбрать изображение",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }

    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        // Инициализация виджетов
        avatarImageView = view.findViewById(R.id.avatar_image)
        addPhotoButton = view.findViewById(R.id.add_photo_button)
        val nameTextView = view.findViewById<TextView>(R.id.name_text_view)
        val joinedTextView = view.findViewById<TextView>(R.id.joined_date_text_view)
        val emailTextView = view.findViewById<TextView>(R.id.email_text_view)
        val genderTextView = view.findViewById<TextView>(R.id.gender_text_view)

        // Проверка разрешений
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_EXTERNAL_STORAGE)
            != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
                1
            )
        }



        // Извлечение USER_ID из SharedPreferences
        val sharedPref = requireActivity().getSharedPreferences("NextDrivePrefs", Context.MODE_PRIVATE)
        val userId = sharedPref.getInt("USER_ID", -1)

        if (userId != -1) {
            // Загрузка данных пользователя из базы данных
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val database = AppDatabase.getDatabase(requireContext())
                    val userDao = database.getDao()
                    val user = userDao.getUserById(userId)

                    if (user != null) {
                        // Обновляем UI на основном потоке
                        requireActivity().runOnUiThread {
                            // Устанавливаем фото профиля
                            if (!user.profilePhotoUri.isNullOrEmpty()) {
                                try {
                                    val file = File(user.profilePhotoUri)
                                    if (file.exists()) {
                                        val photoUri = Uri.fromFile(file)
                                        avatarImageView.setImageURI(photoUri) // Устанавливаем фото
                                    } else {
                                        Toast.makeText(requireContext(), "Файл не найден: ${file.absolutePath}", Toast.LENGTH_SHORT).show()
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                    Toast.makeText(requireContext(), "Ошибка при загрузке изображения.", Toast.LENGTH_SHORT).show()
                                }                             }

                            // Устанавливаем имя
                            nameTextView.text = "${user.firstName} ${user.lastName}"

                            // Устанавливаем дату присоединения
                            val joinedDate = parseDate(user.birthday)
                            joinedTextView.text = "Присоединился в $joinedDate"

                            // Устанавливаем email
                            emailTextView.text = user.email

                            // Устанавливаем пол
                            genderTextView.text = user.gender
                        }
                    } else {
                        requireActivity().runOnUiThread {
                            Toast.makeText(requireContext(), "Пользователь не найден", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    requireActivity().runOnUiThread {
                        Toast.makeText(requireContext(), "Ошибка загрузки данных", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            Toast.makeText(requireContext(), "Пользователь не авторизован", Toast.LENGTH_SHORT).show()
        }




        // Настройка обработчика для кнопки добавления фотографии
        addPhotoButton.setOnClickListener {
            openGallery()
        }



        // Найти TextView и установить обработчик клика
        val logoutTextView: TextView = view.findViewById(R.id.logout_text)
        logoutTextView.setOnClickListener {
            // Переход на LoginActivity
            val intent = Intent(activity, Login::class.java)
            startActivity(intent)
            // Завершить текущую активность, если нужно
            activity?.finish()
        }

        return view
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ProfileFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ProfileFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK).apply {
            type = "image/*"
        }
        photoPickerLauncher.launch(intent)
    }
    private fun parseDate(dateString: String): String {
        val inputFormat = SimpleDateFormat("MM/dd/yyyy", Locale.getDefault())
        val outputFormat = SimpleDateFormat("LLLL yyyy", Locale.getDefault())

        return try {
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            "неизвестно"
        }
    }
    private fun copyFileToInternalStorage(uri: Uri, fileName: String): String? {
        return try {
            val inputStream = requireContext().contentResolver.openInputStream(uri) ?: return null
            val file = File(requireContext().filesDir, fileName)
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
}