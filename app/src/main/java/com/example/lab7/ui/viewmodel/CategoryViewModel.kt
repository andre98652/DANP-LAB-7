package com.example.lab7.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab7.data.model.Category
import com.example.lab7.data.repository.CategoryRepository
import com.example.lab7.data.repository.ProductRepository
import com.example.lab7.ui.state.CategoryFormUiState
import com.example.lab7.ui.state.CategoryListUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CategoryViewModel(
    private val categoryRepository: CategoryRepository,
    private val productRepository: ProductRepository
) : ViewModel() {

    val listUiState: StateFlow<CategoryListUiState> = categoryRepository.getCategories()
        .map { categories ->
            CategoryListUiState(
                categories = categories,
                isLoading = false
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = CategoryListUiState(isLoading = true)
        )

    private val _formUiState = MutableStateFlow(CategoryFormUiState())
    val formUiState: StateFlow<CategoryFormUiState> = _formUiState.asStateFlow()

    fun updateName(name: String) {
        _formUiState.update { it.copy(name = name, nameError = null) }
    }

    fun loadCategoryForEditing(categoryId: String) {
        val category = categoryRepository.getCategoryById(categoryId)
        if (category != null) {
            _formUiState.value = CategoryFormUiState(
                name = category.name
            )
        } else {
            _formUiState.update { it.copy(errorMessage = "Categoría no encontrada") }
        }
    }

    fun resetForm() {
        _formUiState.value = CategoryFormUiState()
    }

    fun saveCategory(categoryId: String?): Boolean {
        val state = _formUiState.value
        val nameErr = if (state.name.isBlank()) "El nombre es obligatorio" else null

        if (nameErr != null) {
            _formUiState.update { it.copy(nameError = nameErr) }
            return false
        }

        val finalCategoryId = categoryId ?: "cat_${System.currentTimeMillis()}"
        val category = Category(
            id = finalCategoryId,
            name = state.name.trim()
        )

        if (categoryId == null) {
            categoryRepository.addCategory(category)
        } else {
            categoryRepository.updateCategory(category)
        }

        _formUiState.update { it.copy(isSaved = true) }
        return true
    }

    fun deleteCategory(id: String, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val products = productRepository.getProducts().first()
            val isUsed = products.any { it.categoryId == id }
            if (isUsed) {
                onError("No se puede eliminar la categoría. Actualmente está asociada a productos.")
            } else {
                categoryRepository.deleteCategory(id)
                onSuccess()
            }
        }
    }
}
