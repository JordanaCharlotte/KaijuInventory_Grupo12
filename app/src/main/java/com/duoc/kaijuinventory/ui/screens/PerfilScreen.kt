package com.duoc.kaijuinventory.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.kaijuinventory.model.Usuario
import com.duoc.kaijuinventory.ui.components.AvisoError
import com.duoc.kaijuinventory.ui.components.BotonCargando
import com.duoc.kaijuinventory.ui.components.CampoFormulario
import com.duoc.kaijuinventory.viewmodel.CuentaViewModel

// Mi perfil: PUT /api/usuarios/{id} en ms-usuarios
@Composable
fun PerfilScreen(
    usuario: Usuario,
    alGuardar: (Usuario) -> Unit,
    viewModel: CuentaViewModel = viewModel()
) {
    val estado by viewModel.perfil.collectAsState()

    // Llena el formulario con los datos actuales al abrir la pantalla
    LaunchedEffect(usuario.id) { viewModel.cargarPerfil(usuario) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(usuario.iniciales, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onPrimary)
        }
        Text(
            text = "${usuario.rolLegible} · ${descripcionRol(usuario.rol)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Datos", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                CampoFormulario(estado.nombre, viewModel::onPerfilNombre, "Nombre", Icons.Default.Person, estado.nombreError)
                CampoFormulario(estado.email, viewModel::onPerfilEmail, "Correo", Icons.Default.Email, estado.emailError, KeyboardType.Email)

                Text(
                    "Cambiar contraseña (opcional)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )
                CampoFormulario(
                    estado.passwordActual, viewModel::onPerfilPasswordActual, "Contraseña actual", Icons.Default.Lock,
                    estado.passwordActualError, KeyboardType.Password, esPassword = true
                )
                CampoFormulario(
                    estado.nuevaPassword, viewModel::onPerfilNuevaPassword, "Contraseña nueva", Icons.Default.Lock,
                    estado.nuevaPasswordError, KeyboardType.Password, esPassword = true
                )
                CampoFormulario(
                    estado.confirmacion, viewModel::onPerfilConfirmacion, "Repetir contraseña nueva", Icons.Default.Lock,
                    estado.confirmacionError, KeyboardType.Password, esPassword = true
                )
            }
        }

        AvisoError(estado.errorServidor)

        BotonCargando("Guardar cambios", estado.cargando) { viewModel.guardarPerfil(usuario, alGuardar) }
    }
}
