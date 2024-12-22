package com.test.nextdrive.model

data class Car(
    val name: String,
    val details: String,
    val price: Int,
    val imageResId: Int,
    var isFavourite: Boolean = false
)