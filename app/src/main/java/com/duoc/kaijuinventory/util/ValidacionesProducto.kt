package com.duoc.kaijuinventory.util

// Validaciones del formulario para editar un producto.
// Están fuera de la pantalla para poder probarlas sin interfaz.
// Cada función devuelve el mensaje de error, o null si el dato está bien.

fun validarNombreProducto(nombre: String): String? = when {
    nombre.isBlank() -> "El nombre es obligatorio"
    nombre.trim().length < 3 -> "Debe tener al menos 3 caracteres"
    else -> null
}

fun validarCategoriaProducto(categoria: String): String? = when {
    categoria.isBlank() -> "La categoría es obligatoria"
    else -> null
}

fun validarPrecioProducto(precio: String): String? {
    val valor = precio.trim().toDoubleOrNull()
    return when {
        precio.isBlank() -> "El precio es obligatorio"
        valor == null -> "Ingresa solo números"
        valor <= 0 -> "Ingresa un precio mayor a 0"
        else -> null
    }
}

fun validarStockMinimoProducto(stockMinimo: String): String? {
    val valor = stockMinimo.trim().toIntOrNull()
    return when {
        stockMinimo.isBlank() -> "El stock mínimo es obligatorio"
        valor == null -> "Ingresa un número entero"
        valor < 0 -> "No puede ser negativo"
        else -> null
    }
}
