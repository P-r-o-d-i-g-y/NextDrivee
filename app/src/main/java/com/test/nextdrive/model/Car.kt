package com.test.nextdrive.model

data class Car(
    val id: Int,
    val name: String,
    val details: String,
    val price: Int,
    val imageResId: Int,
    val transmission: String,
    val fuel: String,
    val images: List<Int> = listOf(),
    var isFavorite: Boolean = false,
    val description: String,  // Добавляем описание для Details
    val year: Int  // Добавляем год

)