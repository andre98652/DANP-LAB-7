package com.example.lab7.data.repository

import com.example.lab7.data.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class InMemoryCategoryRepository : CategoryRepository {
    private val _categories = MutableStateFlow<List<Category>>(emptyList())
    
    init {
        // Pre-populate categories
        val defaultCategories = listOf(
            Category(id = "cat_1", name = "Electrónica"),
            Category(id = "cat_2", name = "Moda y Ropa"),
            Category(id = "cat_3", name = "Hogar y Cocina"),
            Category(id = "cat_4", name = "Libros y Juguetes")
        )
        _categories.value = defaultCategories
    }

    override fun getCategories(): Flow<List<Category>> {
        return _categories.asStateFlow()
    }

    override fun getCategoryById(id: String): Category? {
        return _categories.value.find { it.id == id }
    }

    override fun addCategory(category: Category) {
        _categories.update { list ->
            list + category
        }
    }

    override fun updateCategory(category: Category) {
        _categories.update { list ->
            list.map { if (it.id == category.id) category else it }
        }
    }

    override fun deleteCategory(id: String) {
        _categories.update { list ->
            list.filter { it.id != id }
        }
    }
}
