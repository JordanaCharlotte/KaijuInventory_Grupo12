package com.duoc.kaijuinventory.viewmodel

import com.duoc.kaijuinventory.model.Usuario
import com.duoc.kaijuinventory.repository.CuentaRepository
import com.duoc.kaijuinventory.repository.UsuariosApiFalsa
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

// Pruebas del ViewModel de cuentas: validaciones, llamada al servidor y manejo de errores
@OptIn(ExperimentalCoroutinesApi::class)
class CuentaViewModelTest {

    // viewModelScope usa el hilo principal de Android; en las pruebas se reemplaza por uno de prueba
    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    private fun crearViewModel(api: UsuariosApiFalsa = UsuariosApiFalsa()) = CuentaViewModel(CuentaRepository(api))

    private fun llenarCrearCuentaValido(vm: CuentaViewModel) {
        vm.onCrearNombre("Ana Kaiju")
        vm.onCrearEmail("ana@kaiju.cl")
        vm.onCrearPassword("ana12345")
        vm.onCrearConfirmacion("ana12345")
        vm.onCrearRol(Usuario.ROL_VENDEDOR)
    }

    @Test
    fun crearCuenta_formularioVacio_muestraErroresYNoLlamaAlServidor() {
        val api = UsuariosApiFalsa()
        val vm = crearViewModel(api)
        var creada = false

        vm.crearCuenta { creada = true }

        val estado = vm.crearCuenta.value
        assertNotNull(estado.nombreError)
        assertNotNull(estado.emailError)
        assertNotNull(estado.passwordError)
        assertEquals("Elige un rol", estado.rolError)
        assertEquals(0, api.llamadas)
        assertFalse(creada)
    }

    @Test
    fun crearCuenta_valida_llamaAlServidorYLimpiaElFormulario() {
        val api = UsuariosApiFalsa()
        val vm = crearViewModel(api)
        llenarCrearCuentaValido(vm)
        var correoCreado: String? = null

        vm.crearCuenta { correoCreado = it }

        assertEquals("ana@kaiju.cl", correoCreado)
        assertEquals("VENDEDOR", api.ultimoRegistro?.rol)
        assertEquals("", vm.crearCuenta.value.nombre)
    }

    @Test
    fun crearCuenta_correoRepetido_muestraElMensajeDelBackend() {
        val cuerpo = """{"estado":409,"mensaje":"Ya existe un usuario con el correo ana@kaiju.cl"}""".toResponseBody()
        val vm = crearViewModel(UsuariosApiFalsa(HttpException(Response.error<Any>(409, cuerpo))))
        llenarCrearCuentaValido(vm)

        vm.crearCuenta { }

        assertEquals("Ya existe un usuario con el correo ana@kaiju.cl", vm.crearCuenta.value.errorServidor)
        assertFalse(vm.crearCuenta.value.cargando)
    }

    @Test
    fun recuperar_pidoCodigo_pasaAlPaso2ConElCodigo() {
        val vm = crearViewModel()
        vm.onRecuperarEmail("ana@kaiju.cl")

        vm.solicitarCodigo()

        assertTrue(vm.recuperar.value.codigoEnviado)
        assertEquals("123456", vm.recuperar.value.codigoDemo)
    }

    @Test
    fun recuperar_correoInvalido_noPideCodigo() {
        val api = UsuariosApiFalsa()
        val vm = crearViewModel(api)
        vm.onRecuperarEmail("ana@kaiju")

        vm.solicitarCodigo()

        assertNotNull(vm.recuperar.value.emailError)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun recuperar_passwordsDistintas_noRestablece() {
        val api = UsuariosApiFalsa()
        val vm = crearViewModel(api)
        vm.onRecuperarEmail("ana@kaiju.cl")
        vm.solicitarCodigo()
        vm.onRecuperarCodigo("123456")
        vm.onRecuperarPassword("nueva123")
        vm.onRecuperarConfirmacion("otra1234")

        vm.restablecerPassword { }

        assertEquals("Las contraseñas no coinciden", vm.recuperar.value.confirmacionError)
        assertNull(api.ultimoRestablecer)
    }

    @Test
    fun recuperar_completo_cambiaLaPasswordYVuelveConElCorreo() {
        val vm = crearViewModel()
        vm.onRecuperarEmail("ana@kaiju.cl")
        vm.solicitarCodigo()
        vm.onRecuperarCodigo("123456")
        vm.onRecuperarPassword("nueva123")
        vm.onRecuperarConfirmacion("nueva123")
        var correo: String? = null

        vm.restablecerPassword { correo = it }

        assertEquals("ana@kaiju.cl", correo)
        assertFalse(vm.recuperar.value.codigoEnviado)
    }

    @Test
    fun perfil_cambiaNombre_devuelveUsuarioActualizado() {
        val api = UsuariosApiFalsa()
        val vm = crearViewModel(api)
        val usuario = Usuario("Ana Kaiju", "ana@kaiju.cl", Usuario.ROL_VENDEDOR, id = 7)
        vm.cargarPerfil(usuario)
        vm.onPerfilNombre("Ana María Kaiju")
        var actualizado: Usuario? = null

        vm.guardarPerfil(usuario) { actualizado = it }

        assertEquals("Ana María Kaiju", actualizado?.nombre)
        assertEquals(7L, api.ultimoIdPerfil)
    }

    @Test
    fun perfil_nuevaPasswordSinLaActual_pideLaActual() {
        val api = UsuariosApiFalsa()
        val vm = crearViewModel(api)
        val usuario = Usuario("Ana Kaiju", "ana@kaiju.cl", Usuario.ROL_VENDEDOR, id = 7)
        vm.cargarPerfil(usuario)
        vm.onPerfilNuevaPassword("nueva123")
        vm.onPerfilConfirmacion("nueva123")

        vm.guardarPerfil(usuario) { }

        assertEquals("Ingresa tu contraseña actual", vm.perfil.value.passwordActualError)
        assertEquals(0, api.llamadas)
    }

    @Test
    fun perfil_sesionAntiguaSinId_pideVolverAEntrar() {
        val vm = crearViewModel()
        val usuario = Usuario("Ana Kaiju", "ana@kaiju.cl", Usuario.ROL_VENDEDOR, id = 0)
        vm.cargarPerfil(usuario)

        vm.guardarPerfil(usuario) { }

        assertEquals("Cierra sesión y vuelve a entrar para editar tu perfil", vm.perfil.value.errorServidor)
    }

    @Test
    fun perfil_sinConexion_muestraMensajeDeConexion() {
        val vm = crearViewModel(UsuariosApiFalsa(IOException("sin red")))
        val usuario = Usuario("Ana Kaiju", "ana@kaiju.cl", Usuario.ROL_VENDEDOR, id = 7)
        vm.cargarPerfil(usuario)

        vm.guardarPerfil(usuario) { }

        assertTrue(vm.perfil.value.errorServidor!!.startsWith("No se pudo conectar"))
    }
}
