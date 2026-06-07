package com.example.lab7.ui.state

data class CategoryFormUiState(
    val name: String = "",
    val isSaved: Boolean = false,
    val nameError: String? = null,
    val errorMessage: String? = null
)
