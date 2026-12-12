package com.duoc.kaijuinventory.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.ui.graphics.vector.ImageVector

// Rutas de la app definidas de forma segura con una sealed class
sealed class Screen(val route: String, val etiqueta: String, val icono: ImageVector) {

    data object Inventario : Screen("inventario_page", "Inventario", Icons.Default.Home)

    data object Agregar : Screen("agregar_page", "Agregar", Icons.Default.Add)

    data object Registro : Screen("registro_page", "Registro", Icons.Default.Refresh)

    data object Alertas : Screen("alertas_page", "Alertas", Icons.Default.Notifications)

    // Inicio de sesión: no va en la barra inferior
    data object Login : Screen("login_page", "Ingresar", Icons.Default.Lock)

    // Pantallas de cuenta: tampoco van en la barra inferior
    data object CrearCuenta : Screen("crear_cuenta_page", "Crear cuenta", Icons.Default.Person)

    data object Recuperar : Screen("recuperar_page", "Recuperar contraseña", Icons.Default.Lock)

    data object Perfil : Screen("perfil_page", "Mi perfil", Icons.Default.Person)

    // Pantalla de detalle: no va en la barra inferior, se abre al tocar un producto
    data object Detalle : Screen("detalle_page/{productoId}", "Detalle", Icons.Default.Info) {
        fun crearRuta(productoId: Int) = "detalle_page/$productoId"
    }

    companion object {
        // Destinos que aparecen en la barra de navegación inferior
        val items: List<Screen> = listOf(Inventario, Agregar, Registro, Alertas)
    }
}