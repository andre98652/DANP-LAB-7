package com.example.lab7.ui.state

import com.example.lab7.data.model.Category
import com.example.lab7.data.model.Product

data class ProductListUiState(
    val products: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: String? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
