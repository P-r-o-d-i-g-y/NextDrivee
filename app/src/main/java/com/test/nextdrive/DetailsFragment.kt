package com.test.nextdrive

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [DetailsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class DetailsFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private var carName: String? = null
    private var carDetails: String? = null
    private var carImageResId: Int = 0
    private var carPrice: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)

            carName = it.getString("car_name")
            carDetails = it.getString("car_details")
            carImageResId = it.getInt("car_image", 0)
            carPrice = it.getInt("car_price", 0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        val view =  inflater.inflate(R.layout.fragment_details, container, false)

        // Устанавливаем данные автомобиля
        val carTitleTextView: TextView = view.findViewById(R.id.car_title)
        val carImageView: ImageView = view.findViewById(R.id.car_image)
        val carDescriptionTextView: TextView = view.findViewById(R.id.car_description)
        val carPriceTextView: TextView = view.findViewById(R.id.car_price)

        carTitleTextView.text = carName
        carDescriptionTextView.text = carDetails
        carImageView.setImageResource(carImageResId)

        // Устанавливаем текст с ценой и "/день"
        carPriceTextView.text = "$carPrice₽/день"

        // Обработчик нажатия на кнопку "Назад" КРУТАЯ ШТУКА
        val backButton: View = view.findViewById(R.id.back)
        backButton.setOnClickListener {
            parentFragmentManager.popBackStack()  // Вернуться на предыдущий фрагмент
        }

        // Обработчик нажатия на кнопку "Забронировать"
        val bookButton: Button = view.findViewById(R.id.book_button)
        bookButton.setOnClickListener {
            val intent = Intent(requireContext(), Checkout::class.java).apply {
                putExtra("car_name", carName)
                putExtra("car_details", carDetails)
                putExtra("car_image", carImageResId)
                putExtra("car_price", carPrice)
            }
            startActivity(intent)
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
         * @return A new instance of fragment DetailsFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            DetailsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                    putString("car_name", carName)
                    putString("car_details", carDetails)
                    putInt("car_image", carImageResId)
                    putInt("car_price", carPrice)
                }
            }
    }
}