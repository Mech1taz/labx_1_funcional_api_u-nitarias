package com.example.labx.data.repository

import com.example.labx.data.local.dao.CarritoDao
import com.example.labx.data.local.entity.CarritoItemEntity
import kotlinx.coroutines.flow.Flow

class CarritoRepository(private val carritoDao: CarritoDao) {

    val itemsCarrito: Flow<List<CarritoItemEntity>> = carritoDao.obtenerCarrito()

    suspend fun agregarAlCarrito(item: CarritoItemEntity) {
        val existente = carritoDao.obtenerProductoPorId(item.productoId)
        if (existente != null) {
            // 🔵 MODIFICADO: Se crea un nuevo objeto actualizado y se pasa al DAO.
            val itemActualizado = existente.copy(
                cantidad = existente.cantidad + item.cantidad,
                precioTotal = existente.precioUnitario * (existente.cantidad + item.cantidad)
            )
            carritoDao.actualizarProducto(itemActualizado)
        } else {
            carritoDao.agregarProducto(item)
        }
    }

    suspend fun eliminarDelCarrito(item: CarritoItemEntity) {
        carritoDao.eliminarProducto(item)
    }

    suspend fun aumentarCantidad(item: CarritoItemEntity) {
        // 🔵 MODIFICADO: Se recalcula el precio total al aumentar.
        val itemActualizado = item.copy(
            cantidad = item.cantidad + 1,
            precioTotal = item.precioUnitario * (item.cantidad + 1)
        )
        carritoDao.actualizarProducto(itemActualizado)
    }

    suspend fun disminuirCantidad(item: CarritoItemEntity) {
        if (item.cantidad > 1) {
            // 🔵 MODIFICADO: Se recalcula el precio total al disminuir.
            val itemActualizado = item.copy(
                cantidad = item.cantidad - 1,
                precioTotal = item.precioUnitario * (item.cantidad - 1)
            )
            carritoDao.actualizarProducto(itemActualizado)
        }
    }

    suspend fun vaciarCarrito() {
        carritoDao.vaciarCarrito()
    }
}