package com.duoc.kaijuinventory.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// Pruebas de las validaciones de crear cuenta, recuperar contraseña y perfil
class ValidacionesCuentaTest {

    @Test
    fun nombrePersona_vacioCortoYLargo_danError() {
        assertEquals("El nombre es obligatorio", validarNombrePersona("  "))
        assertEquals("Debe tener al menos 3 caracteres", validarNombrePersona("Jo"))
        assertEquals("Máximo 60 caracteres", validarNombrePersona("a".repeat(61)))
    }

    @Test
    fun nombrePersona_valido_noDaError() {
        assertNull(validarNombrePersona("Jordana Vásquez"))
    }

    @Test
    fun confirmacion_distintaOVacia_daError() {
        assertEquals("Repite la contraseña", validarConfirmacion("kaiju123", ""))
        assertEquals("Las contraseñas no coinciden", validarConfirmacion("kaiju123", "kaiju124"))
        assertNull(validarConfirmacion("kaiju123", "kaiju123"))
    }

    @Test
    fun codigoRecuperacion_soloAcepta6Digitos() {
        assertEquals("Ingresa el código", validarCodigoRecuperacion(""))
        assertEquals("El código tiene 6 dígitos", validarCodigoRecuperacion("12345"))
        assertEquals("El código tiene 6 dígitos", validarCodigoRecuperacion("12a456"))
        assertNull(validarCodigoRecuperacion("004512"))
    }

    @Test
    fun rolElegido_nuloDaError() {
        assertEquals("Elige un rol", validarRolElegido(null))
        assertNull(validarRolElegido("VENDEDOR"))
    }
}
