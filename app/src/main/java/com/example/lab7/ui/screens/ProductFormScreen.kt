package com.example.lab7.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.lab7.ui.components.CategoryDropdown
import com.example.lab7.ui.components.PresetImageSelector
import com.example.lab7.ui.components.ProductTextField
import com.example.lab7.ui.viewmodel.ProductViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductFormScreen(
    viewModel: ProductViewModel,
    productId: String?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formState by viewModel.formUiState.collectAsState()
    val listState by viewModel.listUiState.collectAsState()
    val categories = listState.categories

    // Load product for editing if productId is supplied
    LaunchedEffect(productId) {
        if (productId != null) {
            viewModel.loadProductForEditing(productId)
        } else {
            viewModel.resetForm()
        }
    }

    // React to successful save
    LaunchedEffect(formState.isSaved) {
        if (formState.isSaved) {
            onNavigateBack()
            viewModel.resetForm()
        }
    }

    val isEditMode = productId != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode) "Editar Producto" else "Agregar Producto",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.resetForm()
                        onNavigateBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Regresar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            ProductTextField(
                value = formState.name,
                onValueChange = { viewModel.updateName(it) },
                label = "Nombre del Producto",
                errorText = formState.nameError
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProductTextField(
                value = formState.price,
                onValueChange = { viewModel.updatePrice(it) },
                label = "Precio (ej. 19.99)",
                errorText = formState.priceError,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )

            Spacer(modifier = Modifier.height(16.dp))

            CategoryDropdown(
                categories = categories,
                selectedCategoryId = formState.categoryId,
                onCategorySelected = { viewModel.updateCategoryId(it) },
                errorText = formState.categoryError
            )

            Spacer(modifier = Modifier.height(16.dp))

            PresetImageSelector(
                selectedIconName = formState.imageUrl,
                onIconSelected = { viewModel.updateImageUrl(it) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            ProductTextField(
                value = formState.description,
                onValueChange = { viewModel.updateDescription(it) },
                label = "Descripción",
                errorText = null,
                singleLine = false,
                maxLines = 5,
                modifier = Modifier.heightIn(min = 100.dp)
            )

            if (formState.errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = formState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.saveProduct(productId) },
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Save,
                    contentDescription = "Icono de Guardar",
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = if (isEditMode) "Actualizar Producto" else "Guardar Producto",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }
    }
}
