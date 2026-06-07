package com.example.lab7.data.model

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val description: String,
    val imageUrl: String, // Can store preset icon names like "laptop", "phone", "watch", "headphones", etc., or custom URLs
    val categoryId: String
)
