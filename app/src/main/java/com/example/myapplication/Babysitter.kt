package com.example.myapplication

data class Babysitter(
    val uid: String = "",
    val name: String = "",
    val city: String = "",
    val pricePerHour: Int = 0,
    val bio: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0
)