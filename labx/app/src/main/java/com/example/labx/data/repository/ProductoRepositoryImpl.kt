package com.example.labx.data.repository

import android.util.Log
import com.example.labx.data.local.dao.ProductoDao
import com.example.labx.data.local.entity.ProductoEntity
import com.example.labx.data.remote.api.ProductoApiService
import com.example.labx.data.remote.dto.ProductoDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

class ProductoRepositoryImpl(
    private val apiService: ProductoApiService,
    private val productoDao: ProductoDao
) {

    private val TAG = "RepoProducto"

    // Obtiene productos combinando API y Base de Datos Local
    fun obtenerProductos(): Flow<List<ProductoEntity>> = flow {
        // 1. Intentar actualizar desde la API primero
        try {
            val respuesta = apiService.obtenerTodosLosProductos()

            if (respuesta.isSuccessful && respuesta.body() != null) {
                val listaDtos = respuesta.body()!!

                // Convertimos DTO (Red) -> Entity (Base de Datos)
                val entidades = listaDtos.map { dto ->
                    dto.toEntity()
                }

                // Guardamos en Base de Datos
                // Usamos un loop simple para evitar problemas con listas
                entidades.forEach { entidad ->
                    productoDao.insertarProducto(entidad)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error de Red: ${e.message} (Usando datos locales)")
        }

        // 2. Conectamos la UI a la Base de Datos Local
        emitAll(productoDao.obtenerTodosLosProductos())
    }

    suspend fun insertarProducto(entity: ProductoEntity) {
        try {
            apiService.agregarProducto(entity.toDto())
        } catch (e: Exception) {
            Log.e(TAG, "Falló creación en API")
        }
        productoDao.insertarProducto(entity)
    }

    suspend fun actualizarProducto(entity: ProductoEntity) {
        try {
            apiService.modificarProducto(entity.id, entity.toDto())
        } catch (e: Exception) {
            Log.e(TAG, "Falló actualización API")
        }
        productoDao.actualizarProducto(entity)
    }

    suspend fun eliminarProducto(entity: ProductoEntity) {
        try {
            apiService.borrarProducto(entity.id)
        } catch (e: Exception) {
            Log.e(TAG, "Falló eliminación API")
        }
        productoDao.eliminarProducto(entity)
    }

    suspend fun obtenerProductoPorId(id: Int): ProductoEntity? {
        return productoDao.obtenerProductoPorId(id)
    }

    suspend fun actualizarStock(id: Int, nuevoStock: Int) {
        productoDao.actualizarStock(id, nuevoStock)
    }

    // Funciones de Conversión (Mappers) para solucionar tus errores de "Unresolved reference"
    private fun ProductoDto.toEntity(): ProductoEntity {
        return ProductoEntity(
            id = this.id,
            nombre = this.title,
            precio = this.price,
            descripcion = this.description ?: "",
            imagenUrl = this.image ?: "",
            categoria = this.category ?: "General",
            stock = 10
        )
    }

    private fun ProductoEntity.toDto(): ProductoDto {
        return ProductoDto(
            id = this.id,
            title = this.nombre,
            price = this.precio,
            description = this.descripcion,
            image = this.imagenUrl,
            category = this.categoria
        )
    }
}