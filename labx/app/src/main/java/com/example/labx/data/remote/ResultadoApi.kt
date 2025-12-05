package com.example.labx.data.remote

sealed class ResultadoApi<out T> {
    data class Exito<T>(val datos: T) : ResultadoApi<T>()
    data class Error(val mensajeError: String, val codigoHttp: Int? = null) : ResultadoApi<Nothing>()
    object Cargando : ResultadoApi<Nothing>()
}