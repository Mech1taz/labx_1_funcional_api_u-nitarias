package com.example.labx.data.remote.dto

import com.example.labx.domain.model.Producto

fun ProductoDto.aModelo(): Producto {
    return Producto(
        id = this.id,
        nombre = this.title,
        descripcion = this.description ?: "",
        precio = this.price,
        imagenUrl = this.image ?: "",
        categoria = this.category ?: "",
        stock = 10 // Valor por defecto como se indica en el test
    )
}