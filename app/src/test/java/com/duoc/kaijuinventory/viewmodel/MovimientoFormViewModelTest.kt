package com.duoc.kaijuinventory.viewmodel

import com.duoc.kaijuinventory.model.Producto
import com.duoc.kaijuinventory.model.TipoMovimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de las validaciones del formulario de movimientos
class MovimientoFormViewModelTest {

    private val productos = listOf(Producto(1, "Café Espresso", "Bebidas", 5, 2, 2200.0))

    private fun formulario(tipo: TipoMovimiento, cantidad: String, productoId: Int? = 1) =
        MovimientoFormViewModel().apply {
            productoId?.let { onProductoChange(it) }
            onTipoChange(tipo)
            onCantidadChange(cantidad)
        }

    @Test
    fun sinProducto_pideElegirUno() {
        val vm = formulario(TipoMovimiento.ENTRADA, "3", productoId = null)

        assertFalse(vm.registrar(productos) { _, _, _ -> })
        assertEquals("Selecciona un producto", vm.state.value.productoError)
    }

    @Test
    fun cantidadVaciaCeroOExcesiva_danError() {
        val vacia = formulario(TipoMovimiento.ENTRADA, "")
        vacia.registrar(productos) { _, _, _ -> }
        assertEquals("Ingresa una cantidad", vacia.state.value.cantidadError)

        val cero = formulario(TipoMovimiento.ENTRADA, "0")
        cero.registrar(productos) { _, _, _ -> }
        assertEquals("La cantidad debe ser mayor a 0", cero.state.value.cantidadError)

        val excesiva = formulario(TipoMovimiento.ENTRADA, "100001")
        excesiva.registrar(productos) { _, _, _ -> }
        assertTrue(excesiva.state.value.cantidadError!!.startsWith("La cantidad máxima"))
    }

    @Test
    fun ventaMayorAlStock_daStockInsuficiente() {
        val vm = formulario(TipoMovimiento.VENTA, "6")

        assertFalse(vm.registrar(productos) { _, _, _ -> })
        assertEquals("Stock insuficiente. Disponible: 5", vm.state.value.cantidadError)
    }

    @Test
    fun entradaMayorAlStock_esValida() {
        val vm = formulario(TipoMovimiento.ENTRADA, "50")

        assertTrue(vm.registrar(productos) { _, _, _ -> })
    }

    @Test
    fun movimientoValido_entregaLosDatosYLimpiaLaCantidad() {
        val vm = formulario(TipoMovimiento.SALIDA, "2")
        var recibido: Triple<Int, TipoMovimiento, Int>? = null

        val ok = vm.registrar(productos) { id, tipo, cantidad -> recibido = Triple(id, tipo, cantidad) }

        assertTrue(ok)
        assertEquals(Triple(1, TipoMovimiento.SALIDA, 2), recibido)
        assertEquals("", vm.state.value.cantidad)
        assertNull(vm.state.value.cantidadError)
    }

    @Test
    fun cantidad_soloAceptaNumeros() {
        val vm = MovimientoFormViewModel()
        vm.onCantidadChange("1a2-3")

        assertEquals("123", vm.state.value.cantidad)
    }
}
