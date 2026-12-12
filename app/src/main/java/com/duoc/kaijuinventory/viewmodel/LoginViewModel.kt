package com.duoc.kaijuinventory.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.kaijuinventory.data.AlmacenSesion
import com.duoc.kaijuinventory.data.SesionDataStore
import com.duoc.kaijuinventory.data.remote.BackendCliente
import com.duoc.kaijuinventory.data.remote.LoginRequestDto
import com.duoc.kaijuinventory.data.remote.UsuariosApi
import com.duoc.kaijuinventory.data.remote.mensajeDeError
import com.duoc.kaijuinventory.model.LoginFormState
import com.duoc.kaijuinventory.model.Usuario
import com.duoc.kaijuinventory.repository.aUsuario
import com.duoc.kaijuinventory.util.validarCorreo
import com.duoc.kaijuinventory.util.validarPassword
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// AndroidViewModel porque la sesión se guarda en DataStore, que necesita el contexto
// En la app se crea solo con Application. En las pruebas se le pasa una sesión en memoria,
// una API falsa y una espera de bienvenida de 0 ms.
class LoginViewModel @JvmOverloads constructor(
    application: Application,
    sesionGuardada: AlmacenSesion? = null,
    api: UsuariosApi? = null,
    private val esperaBienvenidaMs: Long = 1200
) : AndroidViewModel(application) {

    private val sesion: AlmacenSesion = sesionGuardada ?: SesionDataStore(application)
    private val usuariosApi: UsuariosApi = api ?: BackendCliente.usuariosApi

    private val _formState = MutableStateFlow(LoginFormState())
    val formState: StateFlow<LoginFormState> = _formState.asStateFlow()

    // Usuario con sesión iniciada (null si no hay sesión)
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    // false mientras se lee la sesión guardada al abrir la app
    private val _sesionCargada = MutableStateFlow(false)
    val sesionCargada: StateFlow<Boolean> = _sesionCargada.asStateFlow()

    init {
        viewModelScope.launch {
            _usuario.value = sesion.usuario.first()
            delay(esperaBienvenidaMs) // para que alcance a verse la pantalla de bienvenida
            _sesionCargada.value = true
        }
    }

    fun onEmailChange(value: String) {
        _formState.update { it.copy(email = value, emailError = null, errorServidor = null) }
    }

    fun onPasswordChange(value: String) {
        _formState.update { it.copy(password = value, passwordError = null, errorServidor = null) }
    }

    // 1) valida los campos, 2) consulta a ms-usuarios, 3) guarda la sesión
    fun iniciarSesion(alIngresar: () -> Unit) {
        val estado = _formState.value
        val emailError = validarCorreo(estado.email)
        val passwordError = validarPassword(estado.password)

        _formState.update { it.copy(emailError = emailError, passwordError = passwordError) }
        if (emailError != null || passwordError != null) return

        viewModelScope.launch {
            _formState.update { it.copy(cargando = true, errorServidor = null) }
            try {
                val respuesta = usuariosApi.login(LoginRequestDto(estado.email.trim(), estado.password))
                val usuario = respuesta.aUsuario()
                sesion.guardar(usuario)
                _usuario.value = usuario
                _formState.value = LoginFormState() // limpia el formulario
                alIngresar()
            } catch (e: IOException) {
                _formState.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            } catch (e: HttpException) {
                _formState.update { it.copy(cargando = false, errorServidor = mensajeDeError(e)) }
            }
        }
    }

    // Después de editar el perfil: guarda los datos nuevos para que la barra superior se actualice
    fun actualizarSesion(usuarioNuevo: Usuario) {
        viewModelScope.launch {
            sesion.guardar(usuarioNuevo)
            _usuario.value = usuarioNuevo
        }
    }

    // Al crear una cuenta o recuperar la contraseña se vuelve al login con el correo ya escrito
    fun prellenarCorreo(email: String) {
        _formState.value = LoginFormState(email = email)
    }

    fun cerrarSesion(alSalir: () -> Unit) {
        viewModelScope.launch {
            sesion.cerrar()
            _usuario.value = null
            alSalir()
        }
    }
}
