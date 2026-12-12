package com.duoc.kaijuinventory.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

// Pruebas de los privilegios de los 4 roles
class UsuarioPermisosTest {

    private fun usuarioCon(rol: String) = Usuario(nombre = "Prueba Kaiju", email = "prueba@kaiju.cl", rol = rol, id = 1)

    @Test
    fun administrador_puedeHacerTodo() {
        val admin = usuarioCon(Usuario.ROL_ADMIN)
        assertTrue(admin.puedeAgregarProductos)
        assertTrue(admin.puedeEditarProductos)
        assertTrue(admin.puedeEliminarProductos)
        assertEquals(TipoMovimiento.entries, admin.tiposMovimientoPermitidos)
    }

    @Test
    fun encargado_agregaYEditaPeroNoElimina() {
        val encargado = usuarioCon(Usuario.ROL_ENCARGADO)
        assertTrue(encargado.puedeAgregarProductos)
        assertTrue(encargado.puedeEditarProductos)
        assertFalse(encargado.puedeEliminarProductos)
        assertEquals(listOf(TipoMovimiento.ENTRADA, TipoMovimiento.SALIDA), encargado.tiposMovimientoPermitidos)
    }

    @Test
    fun vendedor_soloRegistraVentas() {
        val vendedor = usuarioCon(Usuario.ROL_VENDEDOR)
        assertFalse(vendedor.puedeAgregarProductos)
        assertFalse(vendedor.puedeEditarProductos)
        assertFalse(vendedor.puedeEliminarProductos)
        assertEquals(listOf(TipoMovimiento.VENTA), vendedor.tiposMovimientoPermitidos)
        assertTrue(vendedor.puedeRegistrarMovimientos)
    }

    @Test
    fun auditor_soloConsulta() {
        val auditor = usuarioCon(Usuario.ROL_AUDITOR)
        assertFalse(auditor.puedeAgregarProductos)
        assertFalse(auditor.puedeEditarProductos)
        assertFalse(auditor.puedeEliminarProductos)
        assertFalse(auditor.puedeRegistrarMovimientos)
    }

    @Test
    fun rolLegibleEIniciales() {
        val usuario = Usuario(nombre = "Encargado Inventario Kaiju", email = "x@kaiju.cl", rol = Usuario.ROL_ENCARGADO)
        assertEquals("Encargado inventario", usuario.rolLegible)
        assertEquals("EI", usuario.iniciales)
    }

    @Test
    fun administradorNoSePuedeElegirAlCrearCuenta() {
        assertFalse(Usuario.ROL_ADMIN in Usuario.rolesRegistrables)
        assertEquals(3, Usuario.rolesRegistrables.size)
    }
}
