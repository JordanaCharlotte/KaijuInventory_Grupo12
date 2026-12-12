package com.duoc.kaijuinventory.data.remote

// Objetos que viajan en JSON entre la app y los microservicios (Kaiju_Backend)

// ms-productos: GET y POST /api/productos
data class ProductoDto(
    val id: Long?,
    val nombre: String,
    val categoria: String,
    val precio: Double,
    val stock: Int,
    val stockMinimo: Int,
    val codigoBarra: String?
)

// ms-movimientos: respuesta de GET y POST /api/movimientos
data class MovimientoDto(
    val id: Long,
    val productoId: Long,
    val productoNombre: String,
    val tipo: String,          // "ENTRADA", "SALIDA" o "VENTA"
    val cantidad: Int,
    val fecha: String          // ejemplo: "2026-11-23T17:59:20.460875"
)

// ms-movimientos: cuerpo del POST /api/movimientos
data class MovimientoRequestDto(
    val productoId: Long,
    val tipo: String,
    val cantidad: Int
)

// Cuerpo de los errores del backend: {"estado": 409, "mensaje": "Stock insuficiente..."}
// En los errores 400 también llega "errores": un mensaje por cada campo inválido
data class ErrorDto(
    val estado: Int?,
    val mensaje: String?,
    val errores: Map<String, String>? = null
)

// ms-usuarios: cuerpo del POST /api/auth/login
data class LoginRequestDto(
    val email: String,
    val password: String
)

// ms-usuarios: respuesta del login (nunca trae la contraseña)
data class UsuarioDto(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String
)

// ms-usuarios: cuerpo del POST /api/usuarios (crear cuenta)
data class RegistroRequestDto(
    val nombre: String,
    val email: String,
    val password: String,
    val rol: String
)

// ms-usuarios: cuerpo del PUT /api/usuarios/{id}
// Si no se cambia la contraseña, las dos van en null y Gson no las envía
data class ActualizarPerfilDto(
    val nombre: String,
    val email: String,
    val passwordActual: String? = null,
    val nuevaPassword: String? = null
)

// ms-usuarios: POST /api/auth/recuperar
data class SolicitarCodigoDto(val email: String)

// Respuesta del paso 1. En una app real el código llega por correo;
// como es una demo, el backend también lo devuelve para poder probarlo.
data class CodigoRecuperacionDto(
    val mensaje: String,
    val codigoDemo: String?
)

// ms-usuarios: POST /api/auth/restablecer
data class RestablecerPasswordDto(
    val email: String,
    val codigo: String,
    val nuevaPassword: String
)

data class MensajeDto(val mensaje: String)
