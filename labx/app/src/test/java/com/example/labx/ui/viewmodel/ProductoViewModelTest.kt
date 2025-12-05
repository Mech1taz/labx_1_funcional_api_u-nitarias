package com.example.labx.ui.viewmodel

import com.example.labx.data.local.entity.ProductoEntity
import org.junit.Test
import org.junit.Assert.*

class ProductoViewModelTest {

    @Test
    fun `UiState - Success guarda correctamente los datos del huerto`() {
        // Preparamos datos de prueba
        val listaProductos = listOf(
            ProductoEntity(1, "Lechuga Costina", "Hidroponicas", 800.0, "url", "Verduras", 50),
            ProductoEntity(2, "Naranjas", "Color naranja",1500.0, "url", "Frutas", 10)
        )

        // Simulamos el estado de Éxito
        val estadoExito = UiState.Success(listaProductos)

        // Verificamos
        assertEquals(2, estadoExito.productos.size)
        assertEquals("Lechuga Costina", estadoExito.productos[0].nombre)
        assertEquals("Naranjas", estadoExito.productos[1].nombre)
    }

    @Test
    fun `UiState - Error guarda el mensaje`() {
        val mensajeError = "No se pudo conectar al Huerto API"
        val estadoError = UiState.Error(mensajeError)

        assertEquals("No se pudo conectar al Huerto API", estadoError.mensaje)
    }

    @Test
    fun `UiState - Loading es un objeto singleton`() {
        val estado = UiState.Loading
        assertNotNull(estado)
    }
}