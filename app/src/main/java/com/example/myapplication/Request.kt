package com.example.myapplication

data class Request(
    val id: String = "",

    val babysitterUid: String = "",
    val babysitterName: String = "",
    val details: String = "",
    val status: String = "Pending",

    val parentUid: String = "",
    val parentName: String = "",
    val parentEmail: String = "",

    val kidsCount: Int = 0,
    val kidsAgesText: String = "",

    val requestDate: String = "",
    val fromHour: String = "",
    val toHour: String = "",

    val createdAt: Long = 0L
)