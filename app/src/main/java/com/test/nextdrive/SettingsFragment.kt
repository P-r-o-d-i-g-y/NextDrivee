package com.test.nextdrive

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.widget.ImageView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.io.File


// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [SettingsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class SettingsFragment : Fragment() {

    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_settings, container, false)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        // Обработчик нажатия для add_car
        val addCarLayout = view.findViewById<LinearLayout>(R.id.add_car)
        addCarLayout.setOnClickListener {
            val intent = Intent(requireContext(), BecomeHost::class.java)
            startActivity(intent)
        }


        // Найти LinearLayout для "Мои бронирования"
        val reservationLayout = view.findViewById<LinearLayout>(R.id.reservation)

        reservationLayout.setOnClickListener {
            val intent = Intent(requireContext(), Bookings::class.java)
            startActivity(intent)
        }


        // Найти LinearLayout по ID
        val userLayout = view.findViewById<LinearLayout>(R.id.user_layout)
        val userNameTextView = view.findViewById<TextView>(R.id.user_name)
        val userEmailTextView = view.findViewById<TextView>(R.id.user_email)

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

                            // Устанавливаем имя и фамилию
                            userNameTextView.text = "${user.firstName} ${user.lastName}"

                            // Устанавливаем email
                            userEmailTextView.text = user.email
                        }
                    } else {
                        requireActivity().runOnUiThread {
                            Toast.makeText(requireContext(), "Пользователь не найден", Toast.LENGTH_SHORT).show()
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    requireActivity().runOnUiThread {
                        Toast.makeText(requireContext(), "Ошибка загрузки данных пользователя", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        } else {
            Toast.makeText(requireContext(), "Пользователь не авторизован", Toast.LENGTH_SHORT).show()
        }










        // Установите обработчик клика для перехода на другой фрагмент
        userLayout.setOnClickListener {
            // Переход на другой фрагмент, например, ProfileFragment
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ProfileFragment())
                .addToBackStack(null) // Добавление в стек возврата, если нужно вернуться назад
                .commit()
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment SettingsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            SettingsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

}