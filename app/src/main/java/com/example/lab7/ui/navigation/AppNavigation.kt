package com.example.lab7.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lab7.CatalogApplication
import com.example.lab7.ui.screens.CategoryFormScreen
import com.example.lab7.ui.screens.CategoryListScreen
import com.example.lab7.ui.screens.ProductFormScreen
import com.example.lab7.ui.screens.ProductListScreen
import com.example.lab7.ui.viewmodel.CategoryViewModel
import com.example.lab7.ui.viewmodel.ProductViewModel
import com.example.lab7.ui.viewmodel.ViewModelFactory

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current.applicationContext as CatalogApplication
    val container = context.container

    // Instantiate ViewModels using the ViewModelFactory and our DI Container repositories
    val factory = ViewModelFactory(container.productRepository, container.categoryRepository)
    val productViewModel: ProductViewModel = viewModel(factory = factory)
    val categoryViewModel: CategoryViewModel = viewModel(factory = factory)

    NavHost(
        navController = navController,
        startDestination = Screen.ProductList.route,
        modifier = modifier
    ) {
        // Product List Catalog Screen
        composable(route = Screen.ProductList.route) {
            ProductListScreen(
                viewModel = productViewModel,
                onAddProductClick = {
                    navController.navigate(Screen.ProductForm.createRoute())
                },
                onEditProductClick = { productId ->
                    navController.navigate(Screen.ProductForm.createRoute(productId))
                },
                onManageCategoriesClick = {
                    navController.navigate(Screen.CategoryList.route)
                }
            )
        }

        // Product CRUD Form Screen (Add or Edit)
        composable(
            route = Screen.ProductForm.route,
            arguments = listOf(
                navArgument("productId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")
            ProductFormScreen(
                viewModel = productViewModel,
                productId = productId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Category List Screen
        composable(route = Screen.CategoryList.route) {
            CategoryListScreen(
                viewModel = categoryViewModel,
                onAddCategoryClick = {
                    navController.navigate(Screen.CategoryForm.createRoute())
                },
                onEditCategoryClick = { categoryId ->
                    navController.navigate(Screen.CategoryForm.createRoute(categoryId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Category CRUD Form Screen (Add or Edit)
        composable(
            route = Screen.CategoryForm.route,
            arguments = listOf(
                navArgument("categoryId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val categoryId = backStackEntry.arguments?.getString("categoryId")
            CategoryFormScreen(
                viewModel = categoryViewModel,
                categoryId = categoryId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
