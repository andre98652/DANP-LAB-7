package com.example.lab7.ui.state

data class ProductFormUiState(
    val name: String = "",
    val price: String = "",
    val description: String = "",
    val imageUrl: String = "laptop",
    val categoryId: String = "",
    val isSaved: Boolean = false,
    val nameError: String? = null,
    val priceError: String? = null,
    val categoryError: String? = null,
    val errorMessage: String? = null
)
