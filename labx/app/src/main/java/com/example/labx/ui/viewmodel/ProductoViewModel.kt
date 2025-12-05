package com.example.labx.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.labx.data.local.entity.ProductoEntity
import com.example.labx.data.repository.ProductoRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

// Definimos los estados de la pantalla
sealed class UiState {
    object Loading : UiState()
    data class Success(val productos: List<ProductoEntity>) : UiState()
    data class Error(val mensaje: String) : UiState()
}

class ProductoViewModel(
    private val repository: ProductoRepositoryImpl
) : ViewModel() {

    private val _uiState = MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    init {
        // Cargar productos al iniciar
        obtenerProductos()
    }

    fun obtenerProductos() {
        viewModelScope.launch {
            _uiState.value = UiState.Loading

            // Usamos el Flow del repositorio (Escucha cambios en BD)
            repository.obtenerProductos()
                .catch { e ->
                    _uiState.value = UiState.Error(e.message ?: "Error desconocido")
                }
                .collect { listaProductos ->
                    // Cada vez que la BD cambie, actualizamos la UI
                    _uiState.value = UiState.Success(listaProductos)
                }
        }
    }

    // --- MÉTODOS QUE EL NAVGRAPH ESTÁ BUSCANDO ---
    // Estos son los que te marcaba en rojo "Unresolved reference"

    fun agregarProducto(producto: ProductoEntity) = viewModelScope.launch {
        repository.insertarProducto(producto)
    }

    fun actualizarProducto(producto: ProductoEntity) = viewModelScope.launch {
        repository.actualizarProducto(producto)
    }

    fun eliminarProducto(producto: ProductoEntity) = viewModelScope.launch {
        repository.eliminarProducto(producto)
    }
}