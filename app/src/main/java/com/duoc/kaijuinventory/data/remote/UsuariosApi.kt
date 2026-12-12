package com.duoc.kaijuinventory.data.remote

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del microservicio ms-usuarios (puerto 8083)
interface UsuariosApi {

    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequestDto): UsuarioDto

    // Crear cuenta nueva
    @POST("api/usuarios")
    suspend fun registrar(@Body datos: RegistroRequestDto): UsuarioDto

    // Modificar el perfil (nombre, correo y, si se quiere, la contraseña)
    @PUT("api/usuarios/{id}")
    suspend fun actualizarPerfil(@Path("id") id: Long, @Body datos: ActualizarPerfilDto): UsuarioDto

    // Recuperar contraseña, paso 1: pide un código de 6 dígitos
    @POST("api/auth/recuperar")
    suspend fun solicitarCodigo(@Body datos: SolicitarCodigoDto): CodigoRecuperacionDto

    // Recuperar contraseña, paso 2: valida el código y guarda la contraseña nueva
    @POST("api/auth/restablecer")
    suspend fun restablecerPassword(@Body datos: RestablecerPasswordDto): MensajeDto
}
