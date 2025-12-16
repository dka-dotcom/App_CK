package com.example.shopapp.model

data class Order(
    val id: String = "",
    val userId: String = "",
    val items: List<CartItem> = emptyList(),
    val totalPrice: Int = 0,
    val status: String = "pending",
    val createdAt: Long = System.currentTimeMillis(),
    val fullName: String = "",
    val phoneNumber: String = "",
    val address: String = ""
)