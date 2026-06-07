package com.example.lab7.data.repository

import com.example.lab7.data.model.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getCategories(): Flow<List<Category>>
    fun getCategoryById(id: String): Category?
    fun addCategory(category: Category)
    fun updateCategory(category: Category)
    fun deleteCategory(id: String)
}
