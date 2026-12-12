package com.duoc.kaijuinventory.model

// Usuario que inició sesión (datos que entrega ms-usuarios, sin la contraseña)
data class Usuario(
    val nombre: String,
    val email: String,
    val rol: String,   // "ADMINISTRADOR", "ENCARGADO_INVENTARIO", "VENDEDOR" o "AUDITOR"
    val id: Long = 0
) {
    // "ENCARGADO_INVENTARIO" -> "Encargado inventario"
    val rolLegible: String
        get() = rol.replace("_", " ").lowercase().replaceFirstChar { it.uppercase() }

    // "Administrador Kaiju" -> "AK" (se muestra en el círculo de la barra superior)
    val iniciales: String
        get() = nombre.split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }

    // ---- Privilegios de cada rol ----
    // Administrador: todo. Encargado de inventario: agrega, edita y registra entradas y salidas.
    // Vendedor: solo registra ventas. Auditor: solo consulta (no modifica nada).

    val puedeAgregarProductos: Boolean
        get() = rol == ROL_ADMIN || rol == ROL_ENCARGADO

    val puedeEditarProductos: Boolean
        get() = rol == ROL_ADMIN || rol == ROL_ENCARGADO

    val puedeEliminarProductos: Boolean
        get() = rol == ROL_ADMIN

    val tiposMovimientoPermitidos: List<TipoMovimiento>
        get() = when (rol) {
            ROL_ADMIN -> TipoMovimiento.entries
            ROL_ENCARGADO -> listOf(TipoMovimiento.ENTRADA, TipoMovimiento.SALIDA)
            ROL_VENDEDOR -> listOf(TipoMovimiento.VENTA)
            else -> emptyList()
        }

    val puedeRegistrarMovimientos: Boolean
        get() = tiposMovimientoPermitidos.isNotEmpty()

    companion object {
        const val ROL_ADMIN = "ADMINISTRADOR"
        const val ROL_ENCARGADO = "ENCARGADO_INVENTARIO"
        const val ROL_VENDEDOR = "VENDEDOR"
        const val ROL_AUDITOR = "AUDITOR"

        // Roles que se pueden elegir al crear una cuenta (el administrador no se crea desde la app)
        val rolesRegistrables = listOf(ROL_VENDEDOR, ROL_ENCARGADO, ROL_AUDITOR)
    }
}
