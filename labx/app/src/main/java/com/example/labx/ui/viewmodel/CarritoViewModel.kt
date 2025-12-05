package com.example.labx.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.labx.data.local.entity.CarritoItemEntity
import com.example.labx.data.repository.CarritoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CarritoViewModel(
    private val repository: CarritoRepository
) : ViewModel() {

    val estadoCarrito: StateFlow<List<CarritoItemEntity>> = repository.itemsCarrito
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val totalPagar: StateFlow<Double> = repository.itemsCarrito.map { lista ->
        lista.sumOf { it.precioTotal }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0.0
    )

    fun aumentarCantidad(item: CarritoItemEntity) {
        viewModelScope.launch {
            repository.aumentarCantidad(item)
        }
    }

    fun disminuirCantidad(item: CarritoItemEntity) {
        viewModelScope.launch {
            repository.disminuirCantidad(item)
        }
    }

    fun eliminarProducto(item: CarritoItemEntity) {
        viewModelScope.launch {
            repository.eliminarDelCarrito(item)
        }
    }

    fun pagar() {
        viewModelScope.launch {
            repository.vaciarCarrito()
        }
    }
}

class CarritoViewModelFactory(private val repository: CarritoRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CarritoViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CarritoViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}