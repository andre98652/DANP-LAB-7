package com.example.lab7.ui.navigation

sealed class Screen(val route: String) {
    object ProductList : Screen("product_list")
    
    object ProductForm : Screen("product_form?productId={productId}") {
        fun createRoute(productId: String? = null): String {
            return if (productId != null) "product_form?productId=$productId" else "product_form"
        }
    }
    
    object CategoryList : Screen("category_list")
    
    object CategoryForm : Screen("category_form?categoryId={categoryId}") {
        fun createRoute(categoryId: String? = null): String {
            return if (categoryId != null) "category_form?categoryId=$categoryId" else "category_form"
        }
    }
}
