package com.duoc.kaijuinventory.viewmodel

import android.app.Application
import com.duoc.kaijuinventory.data.AlmacenSesion
import com.duoc.kaijuinventory.model.Usuario
import com.duoc.kaijuinventory.repository.UsuariosApiFalsa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

// Pruebas del inicio de sesión: validaciones, llamada a ms-usuarios y sesión guardada
@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    // Sesión en memoria en vez de DataStore
    private class SesionEnMemoria(inicial: Usuario? = null) : AlmacenSesion {
        val guardado = MutableStateFlow(inicial)
        override val usuario: Flow<Usuario?> = guardado
        override suspend fun guardar(usuario: Usuario) { guardado.value = usuario }
        override suspend fun cerrar() { guardado.value = null }
    }

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun crearViewModel(sesion: SesionEnMemoria = SesionEnMemoria(), api: UsuariosApiFalsa = UsuariosApiFalsa()) =
        LoginViewModel(Application(), sesion, api, esperaBienvenidaMs = 0)

    private fun LoginViewModel.escribir(email: String, password: String) {
        onEmailChange(email)
        onPasswordChange(password)
    }

    @Test
    fun sinSesionGuardada_terminaDeCargarSinUsuario() {
        val vm = crearViewModel()

        assertTrue(vm.sesionCargada.value)
        assertNull(vm.usuario.value)
    }

    @Test
    fun conSesionGuardada_entraDirecto() {
        val guardado = Usuario("Vendedor Kaiju", "vendedor@kaiju.cl", Usuario.ROL_VENDEDOR, id = 2)
        val vm = crearViewModel(SesionEnMemoria(guardado))

        assertEquals(guardado, vm.usuario.value)
    }

    @Test
    fun camposVacios_muestranErroresYNoLlamanAlServidor() {
        val api = UsuariosApiFalsa()
        val vm = crearViewModel(api = api)
        var ingreso = false

        vm.iniciarSesion { ingreso = true }

        assertNotNull(vm.formState.value.emailError)
        assertNotNull(vm.formState.value.passwordError)
        assertEquals(0, api.llamadas)
        assertFalse(ingreso)
    }

    @Test
    fun loginCorrecto_guardaLaSesionConElIdYLimpiaElFormulario() {
        val sesion = SesionEnMemoria()
        val vm = crearViewModel(sesion)
        vm.escribir("admin@kaiju.cl", "admin123")
        var ingreso = false

        vm.iniciarSesion { ingreso = true }

        assertTrue(ingreso)
        assertEquals(1L, vm.usuario.value?.id)
        assertEquals("admin@kaiju.cl", sesion.guardado.value?.email)
        assertEquals("", vm.formState.value.email)
    }

    @Test
    fun sinConexion_muestraElErrorYDejaDeCargar() {
        val vm = crearViewModel(api = UsuariosApiFalsa(IOException("sin red")))
        vm.escribir("admin@kaiju.cl", "admin123")

        vm.iniciarSesion { }

        assertTrue(vm.formState.value.errorServidor!!.startsWith("No se pudo conectar"))
        assertFalse(vm.formState.value.cargando)
        assertNull(vm.usuario.value)
    }

    @Test
    fun passwordIncorrecta_muestraElMensajeDelBackend() {
        val cuerpo = """{"estado":401,"mensaje":"Correo o contraseña incorrectos"}""".toResponseBody()
        val vm = crearViewModel(api = UsuariosApiFalsa(HttpException(Response.error<Any>(401, cuerpo))))
        vm.escribir("admin@kaiju.cl", "otra1234")

        vm.iniciarSesion { }

        assertEquals("Correo o contraseña incorrectos", vm.formState.value.errorServidor)
    }

    @Test
    fun escribirDeNuevo_borraLosErrores() {
        val vm = crearViewModel()
        vm.iniciarSesion { }

        vm.escribir("a", "b")

        assertNull(vm.formState.value.emailError)
        assertNull(vm.formState.value.passwordError)
    }

    @Test
    fun cerrarSesion_borraElUsuarioGuardado() {
        val sesion = SesionEnMemoria(Usuario("Admin", "admin@kaiju.cl", Usuario.ROL_ADMIN, id = 1))
        val vm = crearViewModel(sesion)
        var salio = false

        vm.cerrarSesion { salio = true }

        assertTrue(salio)
        assertNull(vm.usuario.value)
        assertNull(sesion.guardado.value)
    }

    @Test
    fun actualizarSesion_yPrellenarCorreo() {
        val sesion = SesionEnMemoria()
        val vm = crearViewModel(sesion)
        val nuevo = Usuario("Ana Kaiju", "ana@kaiju.cl", Usuario.ROL_VENDEDOR, id = 9)

        vm.actualizarSesion(nuevo)
        vm.prellenarCorreo("ana@kaiju.cl")

        assertEquals(nuevo, sesion.guardado.value)
        assertEquals(nuevo, vm.usuario.value)
        assertEquals("ana@kaiju.cl", vm.formState.value.email)
    }
}
