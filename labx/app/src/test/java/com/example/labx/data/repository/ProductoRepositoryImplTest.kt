package com.example.labx.data.repository

import com.example.labx.data.local.entity.ProductoEntity
import com.example.labx.domain.model.Producto
import org.junit.Test
import org.junit.Assert.*

class ProductoRepositoryImplTest {

    @Test
    fun `ProductoEntity - creacion correcta`() {
        val entidad = ProductoEntity(
            id = 10,
            nombre = "Fertilizante Orgánico",
            precio = 8500.0,
            descripcion = "Saco de 5kg",
            imagenUrl = "url_fertilizante",
            categoria = "Sustratos",
            stock = 20
        )

        assertEquals(10, entidad.id)
        assertEquals("Fertilizante Orgánico", entidad.nombre)
        assertEquals(8500.0, entidad.precio, 0.0)
    }

    @Test
    fun `ProductoDomain - creacion correcta`() {
        val modelo = Producto(
            id = 5,
            nombre = "Macetero Greda",
            precio = 3000.0,
            descripcion = "Macetero mediano",
            imagenUrl = "url_macetero",
            categoria = "Macetas",
            stock = 15
        )

        assertEquals("Macetero Greda", modelo.nombre)
        assertEquals(15, modelo.stock)
    }

    @Test
    fun `ProductoDomain - copy funciona`() {
        val original = Producto(1, "Manzana Gala", "Fresca", 500.0, "url", "Frutas", 100)

        // Simulamos una oferta: bajamos el precio
        val copiaOferta = original.copy(precio = 250.0)

        assertEquals(500.0, original.precio, 0.0)    // El original sigue igual
        assertEquals(250.0, copiaOferta.precio, 0.0) // La copia tiene el precio nuevo
        assertEquals("Manzana Gala", copiaOferta.nombre)
    }
}