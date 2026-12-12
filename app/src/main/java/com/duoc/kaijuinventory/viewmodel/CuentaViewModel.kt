package com.duoc.kaijuinventory.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.kaijuinventory.data.remote.BackendCliente
import com.duoc.kaijuinventory.data.remote.mensajeDeError
import com.duoc.kaijuinventory.model.CrearCuentaState
import com.duoc.kaijuinventory.model.PerfilState
import com.duoc.kaijuinventory.model.RecuperarPasswordState
import com.duoc.kaijuinventory.model.Usuario
import com.duoc.kaijuinventory.repository.CuentaRepository
import com.duoc.kaijuinventory.util.validarCodigoRecuperacion
import com.duoc.kaijuinventory.util.validarConfirmacion
import com.duoc.kaijuinventory.util.validarCorreo
import com.duoc.kaijuinventory.util.validarNombrePersona
import com.duoc.kaijuinventory.util.validarPassword
import com.duoc.kaijuinventory.util.validarRolElegido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Maneja los tres formularios de cuenta: crear cuenta, recuperar contraseña y mi perfil.
// Recibe el repositorio por el constructor (con @JvmOverloads Compose lo puede crear sin parámetros
// y en las pruebas se le pasa un repositorio con una API falsa).
class CuentaViewModel @JvmOverloads constructor(
    private val repository: CuentaRepository = CuentaRepository(BackendCliente.usuariosApi)
) : ViewModel() {

    // ---------------- Crear cuenta ----------------

    private val _crearCuenta = MutableStateFlow(CrearCuentaState())
    val crearCuenta: StateFlow<CrearCuentaState> = _crearCuenta.asStateFlow()

    fun onCrearNombre(valor: String) = _crearCuenta.update { it.copy(nombre = valor, nombreError = null, errorServidor = null) }
    fun onCrearEmail(valor: String) = _crearCuenta.update { it.copy(email = valor, emailError = null, errorServidor = null) }
    fun onCrearPassword(valor: String) = _crearCuenta.update { it.copy(password = valor, passwordError = null, errorServidor = null) }
    fun onCrearConfirmacion(valor: String) = _crearCuenta.update { it.copy(confirmacion = valor, confirmacionError = null, errorServidor = null) }
    fun onCrearRol(valor: String) = _crearCuenta.update { it.copy(rol = valor, rolError = null, errorServidor = null) }

    // alCrear recibe el correo para dejarlo escrito en el login
    fun crearCuenta(alCrear: (email: String) -> Unit) {
        val estado = _crearCuenta.value
        val conErrores = estado.copy(
            nombreError = validarNombrePersona(estado.nombre),
            emailError = validarCorreo(estado.email),
            passwordError = validarPassword(estado.password),
            confirmacionError = validarConfirmacion(estado.password, estado.confirmacion),
            rolError = validarRolElegido(estado.rol)
        )
        _crearCuenta.value = conErrores
        val hayErrores = listOf(
            conErrores.nombreError, conErrores.emailError, conErrores.passwordError,
            conErrores.confirmacionError, conErrores.rolError
        ).any { it != null }
        if (hayErrores) return

        viewModelScope.launch {
            _crearCuenta.update { it.copy(cargando = true, errorServidor = null) }
            try {
                val usuario = repository.registrar(estado.nombre, estado.email, estado.password, estado.rol!!)
                _crearCuenta.value = CrearCuentaState()
                alCrear(usuario.email)
            } catch (e: IOException) {
                _crearCuenta.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            } catch (e: HttpException) {
                _crearCuenta.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            }
        }
    }

    // ---------------- Recuperar contraseña ----------------

    private val _recuperar = MutableStateFlow(RecuperarPasswordState())
    val recuperar: StateFlow<RecuperarPasswordState> = _recuperar.asStateFlow()

    fun onRecuperarEmail(valor: String) = _recuperar.update { it.copy(email = valor, emailError = null, errorServidor = null) }
    fun onRecuperarCodigo(valor: String) = _recuperar.update { it.copy(codigo = valor, codigoError = null, errorServidor = null) }
    fun onRecuperarPassword(valor: String) = _recuperar.update { it.copy(nuevaPassword = valor, passwordError = null, errorServidor = null) }
    fun onRecuperarConfirmacion(valor: String) = _recuperar.update { it.copy(confirmacion = valor, confirmacionError = null, errorServidor = null) }

    // Paso 1: pide el código al backend
    fun solicitarCodigo() {
        val estado = _recuperar.value
        val emailError = validarCorreo(estado.email)
        _recuperar.update { it.copy(emailError = emailError) }
        if (emailError != null) return

        viewModelScope.launch {
            _recuperar.update { it.copy(cargando = true, errorServidor = null) }
            try {
                val codigo = repository.solicitarCodigo(estado.email)
                _recuperar.update { it.copy(cargando = false, codigoEnviado = true, codigoDemo = codigo) }
            } catch (e: IOException) {
                _recuperar.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            } catch (e: HttpException) {
                _recuperar.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            }
        }
    }

    // Paso 2: envía el código y la contraseña nueva
    fun restablecerPassword(alTerminar: (email: String) -> Unit) {
        val estado = _recuperar.value
        val conErrores = estado.copy(
            codigoError = validarCodigoRecuperacion(estado.codigo),
            passwordError = validarPassword(estado.nuevaPassword),
            confirmacionError = validarConfirmacion(estado.nuevaPassword, estado.confirmacion)
        )
        _recuperar.value = conErrores
        if (conErrores.codigoError != null || conErrores.passwordError != null || conErrores.confirmacionError != null) return

        viewModelScope.launch {
            _recuperar.update { it.copy(cargando = true, errorServidor = null) }
            try {
                repository.restablecerPassword(estado.email, estado.codigo, estado.nuevaPassword)
                _recuperar.value = RecuperarPasswordState()
                alTerminar(estado.email.trim())
            } catch (e: IOException) {
                _recuperar.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            } catch (e: HttpException) {
                _recuperar.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            }
        }
    }

    // Volver al paso 1 (por ejemplo si se escribió mal el correo)
    fun volverAPedirCodigo() = _recuperar.update { RecuperarPasswordState(email = it.email) }

    // ---------------- Mi perfil ----------------

    private val _perfil = MutableStateFlow(PerfilState())
    val perfil: StateFlow<PerfilState> = _perfil.asStateFlow()

    // Llena el formulario con los datos de la sesión actual
    fun cargarPerfil(usuario: Usuario) {
        _perfil.value = PerfilState(nombre = usuario.nombre, email = usuario.email)
    }

    fun onPerfilNombre(valor: String) = _perfil.update { it.copy(nombre = valor, nombreError = null, errorServidor = null) }
    fun onPerfilEmail(valor: String) = _perfil.update { it.copy(email = valor, emailError = null, errorServidor = null) }
    fun onPerfilPasswordActual(valor: String) = _perfil.update { it.copy(passwordActual = valor, passwordActualError = null, errorServidor = null) }
    fun onPerfilNuevaPassword(valor: String) = _perfil.update { it.copy(nuevaPassword = valor, nuevaPasswordError = null, errorServidor = null) }
    fun onPerfilConfirmacion(valor: String) = _perfil.update { it.copy(confirmacion = valor, confirmacionError = null, errorServidor = null) }

    fun guardarPerfil(usuario: Usuario, alGuardar: (Usuario) -> Unit) {
        // Las sesiones guardadas antes de esta versión no tienen el id del usuario
        if (usuario.id == 0L) {
            _perfil.update { it.copy(errorServidor = "Cierra sesión y vuelve a entrar para editar tu perfil") }
            return
        }
        val estado = _perfil.value
        // La contraseña solo se valida si se quiere cambiar
        val cambiaPassword = estado.nuevaPassword.isNotBlank() || estado.passwordActual.isNotBlank()
        val conErrores = estado.copy(
            nombreError = validarNombrePersona(estado.nombre),
            emailError = validarCorreo(estado.email),
            passwordActualError = if (cambiaPassword && estado.passwordActual.isBlank()) "Ingresa tu contraseña actual" else null,
            nuevaPasswordError = if (cambiaPassword) validarPassword(estado.nuevaPassword) else null,
            confirmacionError = if (cambiaPassword) validarConfirmacion(estado.nuevaPassword, estado.confirmacion) else null
        )
        _perfil.value = conErrores
        val hayErrores = listOf(
            conErrores.nombreError, conErrores.emailError, conErrores.passwordActualError,
            conErrores.nuevaPasswordError, conErrores.confirmacionError
        ).any { it != null }
        if (hayErrores) return

        viewModelScope.launch {
            _perfil.update { it.copy(cargando = true, errorServidor = null) }
            try {
                val actualizado = repository.actualizarPerfil(
                    usuario.id, estado.nombre, estado.email, estado.passwordActual, estado.nuevaPassword
                )
                _perfil.value = PerfilState(nombre = actualizado.nombre, email = actualizado.email)
                alGuardar(actualizado)
            } catch (e: IOException) {
                _perfil.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            } catch (e: HttpException) {
                _perfil.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            }
        }
    }
}
