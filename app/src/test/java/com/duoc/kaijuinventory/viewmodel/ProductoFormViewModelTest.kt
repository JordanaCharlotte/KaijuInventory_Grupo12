package com.duoc.kaijuinventory.viewmodel

import com.duoc.kaijuinventory.model.Producto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas de las validaciones del formulario para agregar productos
class ProductoFormViewModelTest {

    private fun formularioValido() = ProductoFormViewModel().apply {
        onNombreChange("  Té Verde ")
        onCategoriaChange("Bebidas Calientes")
        onStockChange("20")
        onStockMinimoChange("5")
        onPrecioChange("1900")
        onCodigoBarraChange("780099")
        onFotoChange("foto.jpg")
    }

    @Test
    fun formularioVacio_marcaLosCamposObligatorios() {
        val vm = ProductoFormViewModel()
        var guardado: Producto? = null

        vm.guardarProducto(emptyList()) { guardado = it }

        val estado = vm.formState.value
        assertEquals("El nombre es obligatorio", estado.nombreError)
        assertEquals("La categoría es obligatoria", estado.categoriaError)
        assertEquals("Ingresa el stock inicial", estado.stockError)
        assertEquals("Ingresa el stock mínimo", estado.stockMinimoError)
        assertEquals("Ingresa un precio válido", estado.precioError)
        assertNull(estado.codigoBarraError) // el código es opcional
        assertNull(guardado)
    }

    @Test
    fun formularioValido_creaElProductoYLimpiaElFormulario() {
        val vm = formularioValido()
        var guardado: Producto? = null

        vm.guardarProducto(listOf("780001")) { guardado = it }

        assertEquals("Té Verde", guardado?.nombre)
        assertEquals(20, guardado?.stock)
        assertEquals(1900.0, guardado!!.precio, 0.0)
        assertEquals("foto.jpg", guardado?.fotoPath)
        assertEquals("", vm.formState.value.nombre)
    }

    @Test
    fun nombreCorto_daError() {
        val vm = formularioValido().apply { onNombreChange("Té") }
        vm.guardarProducto(emptyList()) { }

        assertEquals("Debe tener al menos 3 caracteres", vm.formState.value.nombreError)
    }

    @Test
    fun stockMinimoMayorAlStock_daError() {
        val vm = formularioValido().apply { onStockMinimoChange("30") }
        vm.guardarProducto(emptyList()) { }

        assertEquals("No puede superar el stock inicial", vm.formState.value.stockMinimoError)
    }

    @Test
    fun stockExcesivo_daError() {
        val vm = formularioValido().apply {
            onStockChange("100001")
            onStockMinimoChange("100001")
        }
        vm.guardarProducto(emptyList()) { }

        assertNotNull(vm.formState.value.stockError)
        assertNotNull(vm.formState.value.stockMinimoError)
    }

    @Test
    fun precioCeroOExcesivo_daError() {
        val cero = formularioValido().apply { onPrecioChange("0") }
        cero.guardarProducto(emptyList()) { }
        assertEquals("El precio debe ser mayor a 0", cero.formState.value.precioError)

        val excesivo = formularioValido().apply { onPrecioChange("20000000") }
        excesivo.guardarProducto(emptyList()) { }
        assertNotNull(excesivo.formState.value.precioError)
    }

    @Test
    fun codigoCortoORepetido_daError() {
        val corto = formularioValido().apply { onCodigoBarraChange("123") }
        corto.guardarProducto(emptyList()) { }
        assertEquals("Debe tener al menos 6 dígitos", corto.formState.value.codigoBarraError)

        val repetido = formularioValido()
        repetido.guardarProducto(listOf("780099")) { }
        assertEquals("Este código ya pertenece a otro producto", repetido.formState.value.codigoBarraError)
    }

    @Test
    fun camposNumericos_filtranLetras() {
        val vm = ProductoFormViewModel().apply {
            onStockChange("1a0")
            onPrecioChange("19x00.5")
            onCodigoBarraChange("78-00 01")
        }

        assertEquals("10", vm.formState.value.stock)
        assertEquals("1900.5", vm.formState.value.precio)
        assertEquals("780001", vm.formState.value.codigoBarra)
    }
}
