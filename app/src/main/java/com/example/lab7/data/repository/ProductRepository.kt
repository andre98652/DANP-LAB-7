package com.example.lab7.data.repository

import com.example.lab7.data.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getProducts(): Flow<List<Product>>
    fun getProductById(id: String): Product?
    fun addProduct(product: Product)
    fun updateProduct(product: Product)
    fun deleteProduct(id: String)
    fun getProductsByCategory(categoryId: String): Flow<List<Product>>
}
