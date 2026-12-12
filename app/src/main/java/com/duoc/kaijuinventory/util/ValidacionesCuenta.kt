package com.duoc.kaijuinventory.util

// Validaciones de los formularios de cuenta: crear cuenta, recuperar contraseña y mi perfil.
// Igual que las otras: devuelven el mensaje de error, o null si el dato está bien.

fun validarNombrePersona(nombre: String): String? = when {
    nombre.isBlank() -> "El nombre es obligatorio"
    nombre.trim().length < 3 -> "Debe tener al menos 3 caracteres"
    nombre.trim().length > 60 -> "Máximo 60 caracteres"
    else -> null
}

fun validarConfirmacion(password: String, confirmacion: String): String? = when {
    confirmacion.isBlank() -> "Repite la contraseña"
    confirmacion != password -> "Las contraseñas no coinciden"
    else -> null
}

fun validarCodigoRecuperacion(codigo: String): String? = when {
    codigo.isBlank() -> "Ingresa el código"
    !codigo.trim().matches(Regex("^\\d{6}$")) -> "El código tiene 6 dígitos"
    else -> null
}

fun validarRolElegido(rol: String?): String? =
    if (rol.isNullOrBlank()) "Elige un rol" else null
