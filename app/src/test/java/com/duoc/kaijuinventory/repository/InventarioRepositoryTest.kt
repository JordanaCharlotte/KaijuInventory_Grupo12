package com.duoc.kaijuinventory.repository

import com.duoc.kaijuinventory.data.local.toEntity
import com.duoc.kaijuinventory.model.Movimiento
import com.duoc.kaijuinventory.model.Producto
import com.duoc.kaijuinventory.model.TipoMovimiento
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException

// Pruebas del repositorio de inventario con Room y microservicios falsos
class InventarioRepositoryTest {

    private val productoDao = ProductoDaoFalso()
    private val movimientoDao = MovimientoDaoFalso()
    private val productosApi = ProductosApiFalsa(productoDto(1, "Café Espresso"), productoDto(2, "Café Latte"))
    private val movimientosApi = MovimientosApiFalsa(productosApi)
    private val repository = InventarioRepository(productoDao, movimientoDao, productosApi, movimientosApi)

    @Test
    fun productosRemotos_conservanLaFotoGuardadaEnElTelefono() = runTest {
        productoDao.guardados.add(
            Producto(1, "Café Espresso", "Bebidas", 10, 5, 1000.0, fotoPath = "foto_espresso.jpg").toEntity()
        )

        val productos = repository.obtenerProductosRemotos()

        assertEquals(2, productos.size)
        assertEquals("foto_espresso.jpg", productos.first { it.id == 1 }.fotoPath)
        assertEquals("", productos.first { it.id == 2 }.fotoPath)
    }

    @Test
    fun copiaLocalVacia_cargaLos12ProductosIniciales() = runTest {
        val locales = repository.obtenerProductosLocales()

        assertEquals(12, locales.size)
        assertEquals(12, productoDao.guardados.size)
    }

    @Test
    fun copiaLocalConDatos_devuelveLoGuardado() = runTest {
        productoDao.guardados.add(Producto(7, "Muffin", "Repostería", 3, 2, 1800.0).toEntity())

        val locales = repository.obtenerProductosLocales()

        assertEquals(listOf("Muffin"), locales.map { it.nombre })
    }

    @Test
    fun crearProducto_noEnviaIdYDevuelveElIdDelServidor() = runTest {
        val creado = repository.crearProducto(Producto(0, "Té Verde", "Bebidas", 8, 2, 1900.0))

        assertNull(productosApi.ultimoEnviado?.id)
        assertNull(productosApi.ultimoEnviado?.codigoBarra) // código vacío viaja como null
        assertEquals(3, creado.id)
    }

    @Test
    fun actualizarProducto_enviaElIdDelProducto() = runTest {
        repository.actualizarProducto(Producto(2, "Café Latte Grande", "Bebidas", 10, 5, 3200.0, codigoBarra = "780002"))

        assertEquals(2L, productosApi.ultimoEnviado?.id)
        assertEquals("Café Latte Grande", productosApi.productos.first { it.id == 2L }.nombre)
    }

    @Test
    fun eliminarProducto_loQuitaDelServidor() = runTest {
        repository.eliminarProducto(1)

        assertEquals(listOf(2L), productosApi.productos.map { it.id })
    }

    @Test(expected = HttpException::class)
    fun eliminarProducto_siElServidorNoResponde204_lanzaError() = runTest {
        productosApi.codigoAlEliminar = 404
        repository.eliminarProducto(99)
    }

    @Test
    fun registrarVenta_enviaElTipoYConvierteLaFecha() = runTest {
        val movimiento = repository.registrarMovimiento(1, TipoMovimiento.VENTA, 3)

        assertEquals(TipoMovimiento.VENTA, movimiento.tipo)
        assertEquals("Café Espresso", movimiento.productoNombre)
        assertTrue(movimiento.fecha > 0)
        assertEquals(7, repository.obtenerProductoRemoto(1, "").stock)
    }

    @Test
    fun movimientoConFechaInvalida_usaLaHoraActual() = runTest {
        movimientosApi.fecha = "fecha-rara"
        val antes = System.currentTimeMillis()

        repository.registrarMovimiento(1, TipoMovimiento.ENTRADA, 1)
        val movimientos = repository.obtenerMovimientosRemotos()

        assertTrue(movimientos.first().fecha >= antes)
    }

    @Test
    fun guardarCopiaLocal_reemplazaLoAnterior() = runTest {
        productoDao.guardados.add(Producto(9, "Viejo", "X", 1, 1, 1.0).toEntity())
        val productos = listOf(Producto(1, "Café Espresso", "Bebidas", 10, 5, 1000.0))
        val movimientos = listOf(Movimiento(1, 1, "Café Espresso", TipoMovimiento.ENTRADA, 5, 1000L))

        repository.guardarCopiaLocal(productos, movimientos)

        assertEquals(listOf("Café Espresso"), repository.obtenerProductosLocales().map { it.nombre })
        assertEquals(1, repository.obtenerMovimientosLocales().size)
    }
}
