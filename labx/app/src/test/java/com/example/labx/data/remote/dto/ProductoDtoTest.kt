package com.example.labx.data.remote.dto

import org.junit.Test
import org.junit.Assert.*

/**
 * Tests para ProductoDto con datos de HUERTO.
 */
class ProductoDtoTest {

    @Test
    fun `ProductoDto - creacion basica funciona correctamente`() {
        val productoDto = ProductoDto(
            id = 1,
            title = "Semillas de Tomate",
            description = "Tomate Limachino clásico",
            price = 1500.0,
            image = "http://img.com/tomate.jpg",
            category = "Semillas"
        )

        assertEquals(1, productoDto.id)
        assertEquals("Semillas de Tomate", productoDto.title)
        assertEquals(1500.0, productoDto.price, 0.01)
        assertEquals("Semillas", productoDto.category)
    }

    @Test
    fun `ProductoDto - conversion a modelo funciona`() {
        val productoDto = ProductoDto(
            id = 2,
            title = "Pala de Jardín",
            description = "Pala de mano acero inoxidable",
            price = 5990.0,
            image = "url_pala",
            category = "Herramientas"
        )

        // Usamos tu función mapper 'aModelo()'
        val producto = productoDto.aModelo()

        assertEquals(2, producto.id)
        assertEquals("Pala de Jardín", producto.nombre) // Mapeo de title -> nombre
        assertEquals(5990.0, producto.precio, 0.0)
        assertEquals("Herramientas", producto.categoria)
        assertEquals(10, producto.stock) // Stock por defecto
    }
}