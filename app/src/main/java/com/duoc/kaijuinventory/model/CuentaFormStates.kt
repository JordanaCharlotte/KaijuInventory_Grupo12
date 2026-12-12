package com.duoc.kaijuinventory.model

// Estados de los formularios de cuenta. Los errores en null significan "campo correcto".

data class CrearCuentaState(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val rol: String? = null,
    val nombreError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val rolError: String? = null,
    val cargando: Boolean = false,
    val errorServidor: String? = null
)

data class RecuperarPasswordState(
    val email: String = "",
    // Cuando llega el código se pasa al paso 2
    val codigoEnviado: Boolean = false,
    val codigoDemo: String? = null,
    val codigo: String = "",
    val nuevaPassword: String = "",
    val confirmacion: String = "",
    val emailError: String? = null,
    val codigoError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val cargando: Boolean = false,
    val errorServidor: String? = null
)

data class PerfilState(
    val nombre: String = "",
    val email: String = "",
    // Cambio de contraseña: opcional, solo si se escribe una nueva
    val passwordActual: String = "",
    val nuevaPassword: String = "",
    val confirmacion: String = "",
    val nombreError: String? = null,
    val emailError: String? = null,
    val passwordActualError: String? = null,
    val nuevaPasswordError: String? = null,
    val confirmacionError: String? = null,
    val cargando: Boolean = false,
    val errorServidor: String? = null
)
