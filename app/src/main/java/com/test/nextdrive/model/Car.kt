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
    var isFavourite: Boolean = false
)