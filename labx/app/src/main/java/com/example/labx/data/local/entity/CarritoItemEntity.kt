package com.example.labx.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

/**
 * Entidad que representa un item en el carrito de compras.
 *
 * 🟢 MODIFICADO: Se añadió 'imagenUrl'.
 * 🔵 MODIFICADO: Se añadió 'precioUnitario' para facilitar los cálculos.
 */
@Entity(
    tableName = "carrito",
    foreignKeys = [
        ForeignKey(
            entity = ProductoEntity::class,
            parentColumns = ["id"],
            childColumns = ["productoId"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class CarritoItemEntity(
    @PrimaryKey
    val productoId: Int,
    val nombreProducto: String,
    val imagenUrl: String,
    val precioUnitario: Double,
    val cantidad: Int,
    val precioTotal: Double
)
