package com.test.nextdrive

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Car

class CarAdapter(private var carList: List<Car>, private val onBookClick: (Car) -> Unit) :
    RecyclerView.Adapter<CarAdapter.CarViewHolder>() {

    inner class CarViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val carImage: ImageView = itemView.findViewById(R.id.carImage)
        val carName: TextView = itemView.findViewById(R.id.carName)
        val carBrand: TextView = itemView.findViewById(R.id.carBrand) // Для бренда
        val carPrice: TextView = itemView.findViewById(R.id.carPrice) // Для цены
        val bookButton: Button = itemView.findViewById(R.id.bookButton)
        val detailsButton: Button = itemView.findViewById(R.id.detailsButton)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_car, parent, false)
        return CarViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarViewHolder, position: Int) {
        val car = carList[position]
        holder.carImage.setImageResource(car.imageResId)
        holder.carName.text = car.name
        holder.carBrand.text = car.name // Устанавливаем бренд автомобиля
        holder.carPrice.text = car.details // Устанавливаем цену автомобиля

        holder.bookButton.setOnClickListener { onBookClick(car) }

        holder.detailsButton.setOnClickListener {
            Toast.makeText(holder.itemView.context, "Детали: ${car.name}", Toast.LENGTH_SHORT).show()
        }
    }

    override fun getItemCount() = carList.size

    // Метод для обновления списка
    fun updateList(newList: List<Car>) {
        carList = newList
        notifyDataSetChanged()
    }
}