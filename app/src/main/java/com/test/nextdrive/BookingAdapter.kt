package com.test.nextdrive

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.test.nextdrive.model.Booking

class BookingAdapter(private var bookingList: List<Booking>,private val onItemClick: (Booking, Int) -> Unit ) :
    RecyclerView.Adapter<BookingAdapter.BookingViewHolder>() {

    inner class BookingViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val carName: TextView = itemView.findViewById(R.id.tv_car_name)
        val carBrand: TextView = itemView.findViewById(R.id.tv_car_brand)
        val bookingStatus: TextView = itemView.findViewById(R.id.tv_booking_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_booking, parent, false)
        return BookingViewHolder(view)
    }

    override fun onBindViewHolder(holder: BookingViewHolder, position: Int) {
        val booking = bookingList[position]
        holder.carName.text = booking.carName
        holder.carBrand.text = booking.carBrand  // Добавляем бренд
        holder.bookingStatus.text = "${booking.bookingStatus}: ${booking.bookingDetails}"

        // Обработчик нажатия на item
        holder.itemView.setOnClickListener {
            onItemClick(booking, booking.carId)
        }
    }

    override fun getItemCount() = bookingList.size

    fun updateList(newList: List<Booking>) {
        bookingList = newList
        notifyDataSetChanged()
    }

}