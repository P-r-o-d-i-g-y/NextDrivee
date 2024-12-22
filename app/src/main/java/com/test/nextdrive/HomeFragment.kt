package com.test.nextdrive

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Car

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [HomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class HomeFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var searchEditText: EditText
    private lateinit var carRecyclerView: RecyclerView
    private lateinit var carAdapter: CarAdapter

    private val carList = listOf(
        Car("S 500 Sedan", "Mercedes-Benz", 2500, R.drawable.iris),
        Car("E 300 Sedan", "Mercedes-Benz", 2000, R.drawable.iris),
        Car("C 200 Sedan", "Mercedes-Benz", 1500, R.drawable.iris),
        Car("Tesla Model S", "Tesla", 3000, R.drawable.iris),
        Car("BMW X5", "BMW", 2800, R.drawable.iris)
    )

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
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        // Инициализация UI-компонентов
        searchEditText = view.findViewById(R.id.search)
        carRecyclerView = view.findViewById(R.id.carRecyclerView)

        // Настройка RecyclerView
        carRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        carAdapter = CarAdapter(
            carList,
            onBookClick = { car ->
                val intent = Intent(requireContext(), Checkout::class.java)
                intent.putExtra("car_name", car.name)
                intent.putExtra("car_details", car.details)
                intent.putExtra("car_image", car.imageResId)
                intent.putExtra("car_price", car.price)
                startActivity(intent)
            },
            onDetailsClick = { car ->
                val fragment = DetailsFragment().apply {
                    arguments = Bundle().apply {
                        putString("car_name", car.name)
                        putString("car_details", car.details)
                        putInt("car_image", car.imageResId)
                        putInt("car_price", car.price)
                    }
                }
                parentFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        )
        carRecyclerView.adapter = carAdapter

        // Настройка слушателя изменений текста в поисковой строке
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val query = s.toString().lowercase()
                filterCars(query)
            }

            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        return view
    }
    private fun filterCars(query: String) {
        val filteredList = carList.filter { it.name.lowercase().contains(query) }
        carAdapter.updateList(filteredList)
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment HomeFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            HomeFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}