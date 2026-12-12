package com.duoc.kaijuinventory.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del microservicio ms-productos (puerto 8081)
interface ProductosApi {

    @GET("api/productos")
    suspend fun listar(): List<ProductoDto>

    @GET("api/productos/{id}")
    suspend fun buscar(@Path("id") id: Long): ProductoDto

    @POST("api/productos")
    suspend fun crear(@Body producto: ProductoDto): ProductoDto

    // Actualiza nombre, categoría, precio, stock mínimo y código de un producto
    @PUT("api/productos/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body producto: ProductoDto): ProductoDto

    // Elimina el producto; el servidor responde 204 sin cuerpo, por eso se usa Response<Unit>
    @DELETE("api/productos/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
