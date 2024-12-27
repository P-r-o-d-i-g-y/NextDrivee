package com.test.nextdrive

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Car

class CarAdapter(private var carList: List<Car>, private val onBookClick: (Car) -> Unit, private val onDetailsClick: (Car) -> Unit) :
    RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    inner class CarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val carImage: ImageView = itemView.findViewById(R.id.carImage)
        val carName: TextView = itemView.findViewById(R.id.carName)
        val carBrand: TextView = itemView.findViewById(R.id.carBrand) // Для бренда
        val carPrice: TextView = itemView.findViewById(R.id.carPrice) // Для цены
        val tvGearbox: TextView = itemView.findViewById(R.id.tv_gearbox)  // для трансмиссии
        val tvFuel: TextView = itemView.findViewById(R.id.tv_fuel)
        val bookButton: Button = itemView.findViewById(R.id.bookButton)
        val detailsButton: Button = itemView.findViewById(R.id.detailsButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        val car = carList[position]

        // Проверяем тип imageResId и устанавливаем изображение соответствующим методом
        when (val image = car.imageResId) {
            is Int -> holder.carImage.setImageResource(image)  // Ресурс drawable
            is Uri -> holder.carImage.setImageURI(image)       // Uri из внутреннего хранилища
            is String -> holder.carImage.setImageURI(Uri.parse(image))  // Путь в виде строки
            else -> holder.carImage.setImageResource(R.drawable.iris)  // Заглушка по умолчанию
        }
        holder.carName.text = car.name
        holder.carBrand.text = car.details // Устанавливаем бренд автомобиля
        holder.carPrice.text = "${car.price}₽/день" // Устанавливаем цену автомобиля
        // Устанавливаем значения для трансмиссии и топлива
        holder.tvGearbox.text = car.transmission
        holder.tvFuel.text = car.fuel



        holder.bookButton.setOnClickListener { onBookClick(car) }
        holder.detailsButton.setOnClickListener { onDetailsClick(car) }
    }

    override fun getItemCount() = carList.size

    // Метод для обновления списка
    fun updateList(newList: List<Car>) {
        carList = newList
        notifyDataSetChanged()
    }
}