package com.duoc.kaijuinventory.repository

import com.duoc.kaijuinventory.data.local.MovimientoDao
import com.duoc.kaijuinventory.data.local.MovimientoEntity
import com.duoc.kaijuinventory.data.local.ProductoDao
import com.duoc.kaijuinventory.data.local.ProductoEntity
import com.duoc.kaijuinventory.data.remote.MovimientoDto
import com.duoc.kaijuinventory.data.remote.MovimientoRequestDto
import com.duoc.kaijuinventory.data.remote.MovimientosApi
import com.duoc.kaijuinventory.data.remote.ProductoDto
import com.duoc.kaijuinventory.data.remote.ProductosApi
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

// Versiones falsas de Room y de los microservicios para probar sin emulador ni servidor.

class ProductoDaoFalso : ProductoDao {
    val guardados = mutableListOf<ProductoEntity>()
    override suspend fun obtenerTodos(): List<ProductoEntity> = guardados.toList()
    override suspend fun guardarTodos(productos: List<ProductoEntity>) { guardados.addAll(productos) }
    override suspend fun eliminarTodos() { guardados.clear() }
}

class MovimientoDaoFalso : MovimientoDao {
    val guardados = mutableListOf<MovimientoEntity>()
    override suspend fun obtenerTodos(): List<MovimientoEntity> = guardados.toList()
    override suspend fun guardarTodos(movimientos: List<MovimientoEntity>) { guardados.addAll(movimientos) }
    override suspend fun eliminarTodos() { guardados.clear() }
}

fun productoDto(id: Long, nombre: String, stock: Int = 10, stockMinimo: Int = 5, precio: Double = 1000.0) =
    ProductoDto(
        id = id, nombre = nombre, categoria = "Bebidas", precio = precio,
        stock = stock, stockMinimo = stockMinimo, codigoBarra = "78000$id"
    )

// ms-productos falso: guarda los productos en una lista. Si error no es null, lo lanza.
class ProductosApiFalsa(vararg iniciales: ProductoDto) : ProductosApi {
    val productos = iniciales.toMutableList()
    var error: Exception? = null
    var codigoAlEliminar = 204
    var ultimoEnviado: ProductoDto? = null

    override suspend fun listar(): List<ProductoDto> {
        error?.let { throw it }
        return productos.toList()
    }

    override suspend fun buscar(id: Long): ProductoDto {
        error?.let { throw it }
        return productos.first { it.id == id }
    }

    override suspend fun crear(producto: ProductoDto): ProductoDto {
        error?.let { throw it }
        ultimoEnviado = producto
        val creado = producto.copy(id = (productos.maxOfOrNull { it.id ?: 0L } ?: 0L) + 1)
        productos.add(creado)
        return creado
    }

    override suspend fun actualizar(id: Long, producto: ProductoDto): ProductoDto {
        error?.let { throw it }
        ultimoEnviado = producto
        productos.replaceAll { if (it.id == id) producto else it }
        return producto
    }

    override suspend fun eliminar(id: Long): Response<Unit> {
        error?.let { throw it }
        if (codigoAlEliminar != 204) {
            return Response.error(codigoAlEliminar, """{"estado":404,"mensaje":"Producto no encontrado"}""".toResponseBody())
        }
        productos.removeAll { it.id == id }
        return Response.success(204, Unit)
    }

    // Lo usa ms-movimientos falso para cambiar el stock, como hace el real
    fun cambiarStock(id: Long, diferencia: Int) {
        productos.replaceAll { if (it.id == id) it.copy(stock = it.stock + diferencia) else it }
    }
}

// ms-movimientos falso: registra el movimiento y suma o resta el stock en ms-productos falso
class MovimientosApiFalsa(private val productosApi: ProductosApiFalsa) : MovimientosApi {
    val movimientos = mutableListOf<MovimientoDto>()
    var error: Exception? = null
    var fecha = "2026-12-12T10:30:00"

    override suspend fun listar(): List<MovimientoDto> {
        error?.let { throw it }
        return movimientos.toList()
    }

    override suspend fun registrar(movimiento: MovimientoRequestDto): MovimientoDto {
        error?.let { throw it }
        val producto = productosApi.productos.first { it.id == movimiento.productoId }
        val diferencia = if (movimiento.tipo == "ENTRADA") movimiento.cantidad else -movimiento.cantidad
        productosApi.cambiarStock(movimiento.productoId, diferencia)
        val creado = MovimientoDto(
            id = movimientos.size + 1L,
            productoId = movimiento.productoId,
            productoNombre = producto.nombre,
            tipo = movimiento.tipo,
            cantidad = movimiento.cantidad,
            fecha = fecha
        )
        movimientos.add(creado)
        return creado
    }
}
