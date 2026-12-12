package com.duoc.kaijuinventory.viewmodel

import android.app.Application
import com.duoc.kaijuinventory.model.Producto
import com.duoc.kaijuinventory.model.TipoMovimiento
import com.duoc.kaijuinventory.repository.InventarioRepository
import com.duoc.kaijuinventory.repository.MovimientoDaoFalso
import com.duoc.kaijuinventory.repository.MovimientosApiFalsa
import com.duoc.kaijuinventory.repository.ProductoDaoFalso
import com.duoc.kaijuinventory.repository.ProductosApiFalsa
import com.duoc.kaijuinventory.repository.productoDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

// Pruebas del ViewModel principal: carga, copia local sin conexión, CRUD y movimientos
@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModelTest {

    private val productoDao = ProductoDaoFalso()
    private val movimientoDao = MovimientoDaoFalso()
    private val productosApi = ProductosApiFalsa(
        productoDto(1, "Café Espresso", stock = 20, stockMinimo = 5),
        productoDto(2, "Muffin de Chocolate", stock = 6, stockMinimo = 5)
    )
    private val movimientosApi = MovimientosApiFalsa(productosApi)
    private val avisosStockBajo = mutableListOf<Producto>()

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun crearViewModel() = InventoryViewModel(
        Application(),
        InventarioRepository(productoDao, movimientoDao, productosApi, movimientosApi)
    ) { producto -> avisosStockBajo.add(producto) }

    @Test
    fun alAbrir_cargaDelServidorYGuardaCopiaLocal() {
        val vm = crearViewModel()

        assertEquals(2, vm.productos.value.size)
        assertFalse(vm.cargando.value)
        assertFalse(vm.sinConexion.value)
        assertEquals(2, productoDao.guardados.size)
    }

    @Test
    fun sinServidor_muestraLaCopiaLocalYElAviso() {
        productosApi.error = IOException("sin red")

        val vm = crearViewModel()

        assertTrue(vm.sinConexion.value)
        assertEquals(12, vm.productos.value.size) // productos iniciales de Room
        assertTrue(vm.mensajeConexion.value.startsWith("No se pudo conectar"))
    }

    @Test
    fun actualizar_cuandoVuelveElServidor_quitaElAviso() {
        productosApi.error = IOException("sin red")
        val vm = crearViewModel()
        productosApi.error = null

        vm.actualizar()

        assertFalse(vm.sinConexion.value)
        assertFalse(vm.actualizando.value)
        assertEquals(2, vm.productos.value.size)
    }

    @Test
    fun agregarProducto_loSumaALaLista() {
        val vm = crearViewModel()
        var error: String? = "sin respuesta"

        vm.agregarProducto(Producto(0, "Té Verde", "Bebidas", 8, 2, 1900.0)) { error = it }

        assertNull(error)
        assertEquals(3, vm.productos.value.size)
    }

    @Test
    fun agregarProducto_sinConexion_devuelveMensaje() {
        val vm = crearViewModel()
        productosApi.error = IOException("sin red")
        var error: String? = null

        vm.agregarProducto(Producto(0, "Té Verde", "Bebidas", 8, 2, 1900.0)) { error = it }

        assertTrue(error!!.startsWith("No se pudo conectar"))
        assertEquals(2, vm.productos.value.size)
    }

    @Test
    fun editarProducto_reemplazaElProductoEnLaLista() {
        val vm = crearViewModel()
        val original = vm.productos.value.first { it.id == 1 }

        vm.editarProducto(original.copy(precio = 2500.0)) { }

        assertEquals(2500.0, vm.productos.value.first { it.id == 1 }.precio, 0.0)
    }

    @Test
    fun eliminarProducto_loQuitaDeLaLista() {
        val vm = crearViewModel()
        var error: String? = "sin respuesta"

        vm.eliminarProducto(1) { error = it }

        assertNull(error)
        assertEquals(listOf(2), vm.productos.value.map { it.id })
    }

    @Test
    fun eliminarProducto_noEncontrado_muestraElMensajeDelServidor() {
        val vm = crearViewModel()
        productosApi.codigoAlEliminar = 404
        var error: String? = null

        vm.eliminarProducto(1) { error = it }

        assertEquals("Producto no encontrado", error)
        assertEquals(2, vm.productos.value.size)
    }

    @Test
    fun registrarMovimiento_deProductoInexistente_avisaSinLlamarAlServidor() {
        val vm = crearViewModel()
        var error: String? = null

        vm.registrarMovimiento(99, TipoMovimiento.VENTA, 1) { error = it }

        assertEquals("No se encontró el producto", error)
        assertTrue(movimientosApi.movimientos.isEmpty())
    }

    @Test
    fun venta_queDejaElStockBajoElMinimo_enviaAlerta() {
        val vm = crearViewModel()

        vm.registrarMovimiento(2, TipoMovimiento.VENTA, 2) { }

        assertEquals(4, vm.productos.value.first { it.id == 2 }.stock)
        assertEquals(1, vm.movimientos.value.size)
        assertEquals(listOf("Muffin de Chocolate"), avisosStockBajo.map { it.nombre })
    }

    @Test
    fun entrada_sumaStockYNoEnviaAlerta() {
        val vm = crearViewModel()

        vm.registrarMovimiento(2, TipoMovimiento.ENTRADA, 10) { }

        assertEquals(16, vm.productos.value.first { it.id == 2 }.stock)
        assertTrue(avisosStockBajo.isEmpty())
    }

    @Test
    fun registrarMovimiento_sinConexion_devuelveMensaje() {
        val vm = crearViewModel()
        movimientosApi.error = IOException("sin red")
        var error: String? = null

        vm.registrarMovimiento(1, TipoMovimiento.VENTA, 1) { error = it }

        assertTrue(error!!.startsWith("No se pudo conectar"))
    }
}
