package com.example.AksApp.Model

data class Order(
    val userId: String = "",
    val subtotal: Double = 0.0,
    val deliveryFee: Double = 0.0,
    val tax: Double = 0.0,
    val total: Double = 0.0,
    val items: ArrayList<ItemsModel> = arrayListOf()
)