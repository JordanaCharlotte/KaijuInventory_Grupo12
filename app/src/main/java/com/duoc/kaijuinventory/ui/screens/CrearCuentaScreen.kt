package com.duoc.kaijuinventory.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.kaijuinventory.model.Usuario
import com.duoc.kaijuinventory.ui.components.AvisoError
import com.duoc.kaijuinventory.ui.components.BotonCargando
import com.duoc.kaijuinventory.ui.components.CampoFormulario
import com.duoc.kaijuinventory.viewmodel.CuentaViewModel

// Registro de usuario nuevo: POST /api/usuarios en ms-usuarios
@Composable
fun CrearCuentaScreen(
    alCrear: (email: String) -> Unit,
    viewModel: CuentaViewModel = viewModel()
) {
    val estado by viewModel.crearCuenta.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Completa tus datos. La contraseña se guarda cifrada con BCrypt en el servidor.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CampoFormulario(estado.nombre, viewModel::onCrearNombre, "Nombre completo", Icons.Default.Person, estado.nombreError)
                CampoFormulario(estado.email, viewModel::onCrearEmail, "Correo", Icons.Default.Email, estado.emailError, KeyboardType.Email)
                CampoFormulario(
                    estado.password, viewModel::onCrearPassword, "Contraseña", Icons.Default.Lock,
                    estado.passwordError, KeyboardType.Password, esPassword = true
                )
                CampoFormulario(
                    estado.confirmacion, viewModel::onCrearConfirmacion, "Repetir contraseña", Icons.Default.Lock,
                    estado.confirmacionError, KeyboardType.Password, esPassword = true
                )

                Text(
                    text = "Rol",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                // El rol Administrador no se puede elegir desde la app
                Usuario.rolesRegistrables.forEach { rol ->
                    FilterChip(
                        selected = estado.rol == rol,
                        onClick = { viewModel.onCrearRol(rol) },
                        label = { Text(Usuario(nombre = "", email = "", rol = rol).rolLegible + " · " + descripcionRol(rol)) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                estado.rolError?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        AvisoError(estado.errorServidor)

        BotonCargando("Crear cuenta", estado.cargando) { viewModel.crearCuenta(alCrear) }
    }
}

// Qué puede hacer cada rol (se muestra al elegirlo)
fun descripcionRol(rol: String): String = when (rol) {
    Usuario.ROL_ADMIN -> "todo"
    Usuario.ROL_ENCARGADO -> "agrega, edita, entradas y salidas"
    Usuario.ROL_VENDEDOR -> "registra ventas"
    Usuario.ROL_AUDITOR -> "solo consulta"
    else -> ""
}
