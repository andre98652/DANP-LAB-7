package com.example.lab7.di

import com.example.lab7.data.repository.CategoryRepository
import com.example.lab7.data.repository.InMemoryCategoryRepository
import com.example.lab7.data.repository.InMemoryProductRepository
import com.example.lab7.data.repository.ProductRepository

interface AppContainer {
    val categoryRepository: CategoryRepository
    val productRepository: ProductRepository
}

class AppContainerImpl : AppContainer {
    override val categoryRepository: CategoryRepository by lazy {
        InMemoryCategoryRepository()
    }
    
    override val productRepository: ProductRepository by lazy {
        InMemoryProductRepository()
    }
}
