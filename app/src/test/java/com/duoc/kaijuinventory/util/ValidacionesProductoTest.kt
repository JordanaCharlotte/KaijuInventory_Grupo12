package com.duoc.kaijuinventory.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas de las validaciones del formulario para editar un producto
class ValidacionesProductoTest {

    @Test
    fun nombreVacio_esObligatorio() {
        assertEquals("El nombre es obligatorio", validarNombreProducto("  "))
    }

    @Test
    fun nombreCorrecto_noTieneError() {
        assertNull(validarNombreProducto("Café Espresso"))
    }

    @Test
    fun precioCero_esInvalido() {
        assertEquals("Ingresa un precio mayor a 0", validarPrecioProducto("0"))
    }

    @Test
    fun precioConLetras_esInvalido() {
        assertEquals("Ingresa solo números", validarPrecioProducto("abc"))
    }

    @Test
    fun stockMinimoNegativo_esInvalido() {
        assertEquals("No puede ser negativo", validarStockMinimoProducto("-1"))
    }
}
