package com.example.lab7.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab7.data.model.Product
import com.example.lab7.data.repository.CategoryRepository
import com.example.lab7.data.repository.ProductRepository
import com.example.lab7.ui.state.ProductFormUiState
import com.example.lab7.ui.state.ProductListUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class ProductViewModel(
    private val productRepository: ProductRepository,
    private val categoryRepository: CategoryRepository
) : ViewModel() {

    private val _selectedCategoryId = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")

    val listUiState: StateFlow<ProductListUiState> = combine(
        productRepository.getProducts(),
        categoryRepository.getCategories(),
        _selectedCategoryId,
        _searchQuery
    ) { products, categories, selectedCatId, query ->
        val filteredProducts = products.filter { prod ->
            val matchesCategory = selectedCatId == null || prod.categoryId == selectedCatId
            val matchesSearch = query.isBlank() || 
                    prod.name.contains(query, ignoreCase = true) || 
                    prod.description.contains(query, ignoreCase = true)
            matchesCategory && matchesSearch
        }
        ProductListUiState(
            products = filteredProducts,
            categories = categories,
            selectedCategoryId = selectedCatId,
            searchQuery = query,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ProductListUiState(isLoading = true)
    )

    private val _formUiState = MutableStateFlow(ProductFormUiState())
    val formUiState: StateFlow<ProductFormUiState> = _formUiState.asStateFlow()

    fun updateName(name: String) {
        _formUiState.update { it.copy(name = name, nameError = null) }
    }

    fun updatePrice(price: String) {
        _formUiState.update { it.copy(price = price, priceError = null) }
    }

    fun updateDescription(description: String) {
        _formUiState.update { it.copy(description = description) }
    }

    fun updateImageUrl(imageUrl: String) {
        _formUiState.update { it.copy(imageUrl = imageUrl) }
    }

    fun updateCategoryId(categoryId: String) {
        _formUiState.update { it.copy(categoryId = categoryId, categoryError = null) }
    }

    fun selectCategory(categoryId: String?) {
        _selectedCategoryId.value = categoryId
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun loadProductForEditing(productId: String) {
        val product = productRepository.getProductById(productId)
        if (product != null) {
            _formUiState.value = ProductFormUiState(
                name = product.name,
                price = product.price.toString(),
                description = product.description,
                imageUrl = product.imageUrl,
                categoryId = product.categoryId
            )
        } else {
            _formUiState.update { it.copy(errorMessage = "Producto no encontrado") }
        }
    }

    fun resetForm() {
        _formUiState.value = ProductFormUiState()
    }

    fun saveProduct(productId: String?): Boolean {
        val state = _formUiState.value
        var hasError = false
        
        val nameErr = if (state.name.isBlank()) "El nombre es obligatorio" else null
        
        val priceDouble = state.price.toDoubleOrNull()
        val priceErr = when {
            state.price.isBlank() -> "El precio es obligatorio"
            priceDouble == null -> "El precio debe ser un número válido"
            priceDouble <= 0.0 -> "El precio debe ser mayor a 0"
            else -> null
        }
        
        val catErr = if (state.categoryId.isBlank()) "La categoría es obligatoria" else null
        
        if (nameErr != null || priceErr != null || catErr != null) {
            _formUiState.update { 
                it.copy(nameError = nameErr, priceError = priceErr, categoryError = catErr)
            }
            return false
        }
        
        val finalProductId = productId ?: "prod_${System.currentTimeMillis()}"
        val product = Product(
            id = finalProductId,
            name = state.name.trim(),
            price = priceDouble!!,
            description = state.description.trim(),
            imageUrl = state.imageUrl,
            categoryId = state.categoryId
        )
        
        if (productId == null) {
            productRepository.addProduct(product)
        } else {
            productRepository.updateProduct(product)
        }
        
        _formUiState.update { it.copy(isSaved = true) }
        return true
    }

    fun deleteProduct(id: String) {
        productRepository.deleteProduct(id)
    }
}
