package com.test.nextdrive

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView

class CarImageAdapter(private val images: List<Int>) :
    RecyclerView.Adapter<CarImageAdapter.CarImageViewHolder>() {

    inner class CarImageViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val carImage: ImageView = itemView.findViewById(R.id.pager_car_image)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarImageViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.pager_car_image_item, parent, false)
        return CarImageViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarImageViewHolder, position: Int) {
        holder.carImage.setImageResource(images[position])
    }

    override fun getItemCount(): Int = images.size
}