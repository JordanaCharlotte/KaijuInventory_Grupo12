package com.duoc.kaijuinventory.repository

import com.duoc.kaijuinventory.data.remote.ActualizarPerfilDto
import com.duoc.kaijuinventory.data.remote.RegistroRequestDto
import com.duoc.kaijuinventory.data.remote.RestablecerPasswordDto
import com.duoc.kaijuinventory.data.remote.SolicitarCodigoDto
import com.duoc.kaijuinventory.data.remote.UsuarioDto
import com.duoc.kaijuinventory.data.remote.UsuariosApi
import com.duoc.kaijuinventory.model.Usuario

// Todo lo de la cuenta del usuario pasa por aquí y va a ms-usuarios.
// Recibe la API por el constructor para poder probarlo con una API falsa.
class CuentaRepository(private val api: UsuariosApi) {

    suspend fun registrar(nombre: String, email: String, password: String, rol: String): Usuario =
        api.registrar(RegistroRequestDto(nombre.trim(), email.trim(), password, rol)).aUsuario()

    // Devuelve el código de demostración que manda el backend (null si no viene)
    suspend fun solicitarCodigo(email: String): String? =
        api.solicitarCodigo(SolicitarCodigoDto(email.trim())).codigoDemo

    suspend fun restablecerPassword(email: String, codigo: String, nuevaPassword: String): String =
        api.restablecerPassword(RestablecerPasswordDto(email.trim(), codigo.trim(), nuevaPassword)).mensaje

    // Si nuevaPassword viene vacía no se cambia la contraseña
    suspend fun actualizarPerfil(
        id: Long,
        nombre: String,
        email: String,
        passwordActual: String,
        nuevaPassword: String
    ): Usuario {
        val cambiaPassword = nuevaPassword.isNotBlank()
        val datos = ActualizarPerfilDto(
            nombre = nombre.trim(),
            email = email.trim(),
            passwordActual = if (cambiaPassword) passwordActual else null,
            nuevaPassword = if (cambiaPassword) nuevaPassword else null
        )
        return api.actualizarPerfil(id, datos).aUsuario()
    }
}

fun UsuarioDto.aUsuario() = Usuario(nombre = nombre, email = email, rol = rol, id = id)
