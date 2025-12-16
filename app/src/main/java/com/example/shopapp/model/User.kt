package com.example.shopapp.model

data class User(
    val uid: String = "",
    val email: String = "",
    val role: String = "user",
    val fullName: String = "",
    val phoneNumber: String = "",
    val address: String = ""
)