package com.example.labx.data.remote.api

import com.example.labx.data.remote.dto.ProductoDto
import retrofit2.Response
import retrofit2.http.*

interface ProductoApiService {
    @GET("products")
    suspend fun obtenerTodosLosProductos(): Response<List<ProductoDto>>

    @GET("products/{id}")
    suspend fun obtenerProductoPorId(@Path("id") id: Int): Response<ProductoDto>

    @POST("products")
    suspend fun agregarProducto(@Body producto: ProductoDto): Response<ProductoDto>

    @PUT("products/{id}")
    suspend fun modificarProducto(@Path("id") id: Int, @Body producto: ProductoDto): Response<ProductoDto>

    @DELETE("products/{id}")
    suspend fun borrarProducto(@Path("id") id: Int): Response<Unit>
}