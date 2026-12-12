package com.duoc.kaijuinventory.repository

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

// Pruebas del repositorio de cuentas con la API falsa (sin servidor)
class CuentaRepositoryTest {

    @Test
    fun registrar_quitaEspaciosYDevuelveElUsuario() = runTest {
        val api = UsuariosApiFalsa()
        val usuario = CuentaRepository(api).registrar("  Ana Kaiju ", " ana@kaiju.cl ", "ana12345", "VENDEDOR")

        assertEquals("Ana Kaiju", api.ultimoRegistro?.nombre)
        assertEquals("ana@kaiju.cl", api.ultimoRegistro?.email)
        assertEquals(10L, usuario.id)
        assertEquals("VENDEDOR", usuario.rol)
    }

    @Test
    fun actualizarPerfil_sinPasswordNueva_noEnviaPasswords() = runTest {
        val api = UsuariosApiFalsa()
        CuentaRepository(api).actualizarPerfil(5, "Ana", "ana@kaiju.cl", "", "")

        assertEquals(5L, api.ultimoIdPerfil)
        assertNull(api.ultimoPerfil?.passwordActual)
        assertNull(api.ultimoPerfil?.nuevaPassword)
    }

    @Test
    fun actualizarPerfil_conPasswordNueva_enviaAmbas() = runTest {
        val api = UsuariosApiFalsa()
        CuentaRepository(api).actualizarPerfil(5, "Ana", "ana@kaiju.cl", "vieja123", "nueva123")

        assertEquals("vieja123", api.ultimoPerfil?.passwordActual)
        assertEquals("nueva123", api.ultimoPerfil?.nuevaPassword)
    }

    @Test
    fun solicitarCodigo_devuelveElCodigoDeDemo() = runTest {
        assertEquals("123456", CuentaRepository(UsuariosApiFalsa()).solicitarCodigo("ana@kaiju.cl"))
    }

    @Test
    fun restablecer_enviaCodigoSinEspacios() = runTest {
        val api = UsuariosApiFalsa()
        val mensaje = CuentaRepository(api).restablecerPassword("ana@kaiju.cl", " 123456 ", "nueva123")

        assertEquals("123456", api.ultimoRestablecer?.codigo)
        assertEquals("Contraseña actualizada. Ya puedes iniciar sesión.", mensaje)
    }

    @Test(expected = IOException::class)
    fun sinConexion_elErrorLlegaAlQueLlama() = runTest {
        CuentaRepository(UsuariosApiFalsa(IOException("sin red"))).solicitarCodigo("ana@kaiju.cl")
    }
}
