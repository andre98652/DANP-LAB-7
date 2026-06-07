package com.example.lab7.ui.state

import com.example.lab7.data.model.Category

data class CategoryListUiState(
    val categories: List<Category> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
