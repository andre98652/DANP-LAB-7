package com.example.lab7.data.repository

import com.example.lab7.data.model.Product
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class InMemoryProductRepository : ProductRepository {
    private val _products = MutableStateFlow<List<Product>>(emptyList())

    init {
        // Pre-populate with beautiful default products
        val defaultProducts = listOf(
            Product(
                id = "prod_1",
                name = "Auriculares Inalámbricos",
                price = 99.99,
                description = "Auriculares inalámbricos circumaurales de alta calidad con cancelación activa de ruido y 30 horas de batería.",
                imageUrl = "headphones",
                categoryId = "cat_1"
            ),
            Product(
                id = "prod_2",
                name = "Teléfono Inteligente Pro",
                price = 899.99,
                description = "Teléfono inteligente de última generación con pantalla OLED de 6.7 pulgadas, triple cámara y 256 GB de almacenamiento.",
                imageUrl = "phone",
                categoryId = "cat_1"
            ),
            Product(
                id = "prod_3",
                name = "Reloj de Cuero Clásico",
                price = 149.50,
                description = "Reloj de pulsera analógico resistente al agua con correa de cuero genuino y caja de acero premium.",
                imageUrl = "watch",
                categoryId = "cat_2"
            ),
            Product(
                id = "prod_4",
                name = "Silla de Oficina Ergonómica",
                price = 249.00,
                description = "Silla de oficina premium con respaldo de malla de alta densidad, reposabrazos ajustables y soporte lumbar completo.",
                imageUrl = "chair",
                categoryId = "cat_3"
            ),
            Product(
                id = "prod_5",
                name = "Cafetera Espresso",
                price = 129.99,
                description = "Cafetera espresso con bomba de 15 bares de presión y boquilla de espumado manual para lattes y cappuccinos.",
                imageUrl = "coffee",
                categoryId = "cat_3"
            ),
            Product(
                id = "prod_6",
                name = "Guía de Desarrollo Android",
                price = 45.00,
                description = "Un manual completo para aprender desarrollo Android moderno usando Kotlin, Jetpack Compose y arquitectura limpia.",
                imageUrl = "book",
                categoryId = "cat_4"
            )
        )
        _products.value = defaultProducts
    }

    override fun getProducts(): Flow<List<Product>> {
        return _products.asStateFlow()
    }

    override fun getProductById(id: String): Product? {
        return _products.value.find { it.id == id }
    }

    override fun addProduct(product: Product) {
        _products.update { list ->
            list + product
        }
    }

    override fun updateProduct(product: Product) {
        _products.update { list ->
            list.map { if (it.id == product.id) product else it }
        }
    }

    override fun deleteProduct(id: String) {
        _products.update { list ->
            list.filter { it.id != id }
        }
    }

    override fun getProductsByCategory(categoryId: String): Flow<List<Product>> {
        return _products.map { list ->
            list.filter { it.categoryId == categoryId }
        }
    }
}
