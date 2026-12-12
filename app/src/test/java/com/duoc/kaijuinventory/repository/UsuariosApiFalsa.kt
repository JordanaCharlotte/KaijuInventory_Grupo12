package com.duoc.kaijuinventory.repository

import com.duoc.kaijuinventory.data.remote.ActualizarPerfilDto
import com.duoc.kaijuinventory.data.remote.CodigoRecuperacionDto
import com.duoc.kaijuinventory.data.remote.LoginRequestDto
import com.duoc.kaijuinventory.data.remote.MensajeDto
import com.duoc.kaijuinventory.data.remote.RegistroRequestDto
import com.duoc.kaijuinventory.data.remote.RestablecerPasswordDto
import com.duoc.kaijuinventory.data.remote.SolicitarCodigoDto
import com.duoc.kaijuinventory.data.remote.UsuarioDto
import com.duoc.kaijuinventory.data.remote.UsuariosApi

// API falsa de ms-usuarios para las pruebas: guarda lo que recibe y responde sin usar la red.
// Si se le pasa un error, lo lanza en cualquier llamada.
class UsuariosApiFalsa(private val error: Exception? = null) : UsuariosApi {

    var ultimoRegistro: RegistroRequestDto? = null
    var ultimoPerfil: ActualizarPerfilDto? = null
    var ultimoIdPerfil: Long? = null
    var ultimoRestablecer: RestablecerPasswordDto? = null
    var llamadas = 0

    override suspend fun login(datos: LoginRequestDto): UsuarioDto {
        llamadas++
        error?.let { throw it }
        return UsuarioDto(1, "Administrador Kaiju", datos.email, "ADMINISTRADOR")
    }

    override suspend fun registrar(datos: RegistroRequestDto): UsuarioDto {
        llamadas++
        error?.let { throw it }
        ultimoRegistro = datos
        return UsuarioDto(10, datos.nombre, datos.email, datos.rol)
    }

    override suspend fun actualizarPerfil(id: Long, datos: ActualizarPerfilDto): UsuarioDto {
        llamadas++
        error?.let { throw it }
        ultimoIdPerfil = id
        ultimoPerfil = datos
        return UsuarioDto(id, datos.nombre, datos.email, "VENDEDOR")
    }

    override suspend fun solicitarCodigo(datos: SolicitarCodigoDto): CodigoRecuperacionDto {
        llamadas++
        error?.let { throw it }
        return CodigoRecuperacionDto("Código generado", "123456")
    }

    override suspend fun restablecerPassword(datos: RestablecerPasswordDto): MensajeDto {
        llamadas++
        error?.let { throw it }
        ultimoRestablecer = datos
        return MensajeDto("Contraseña actualizada. Ya puedes iniciar sesión.")
    }
}
