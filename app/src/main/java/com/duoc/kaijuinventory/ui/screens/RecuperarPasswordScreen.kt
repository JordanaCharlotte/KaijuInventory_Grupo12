package com.duoc.kaijuinventory.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.kaijuinventory.ui.components.AvisoError
import com.duoc.kaijuinventory.ui.components.BotonCargando
import com.duoc.kaijuinventory.ui.components.CampoFormulario
import com.duoc.kaijuinventory.viewmodel.CuentaViewModel

// Recuperar contraseña en dos pasos:
// 1) POST /api/auth/recuperar   -> el servidor genera un código de 6 dígitos (vence en 10 minutos)
// 2) POST /api/auth/restablecer -> se envía el código y la contraseña nueva
@Composable
fun RecuperarPasswordScreen(
    alTerminar: (email: String) -> Unit,
    viewModel: CuentaViewModel = viewModel()
) {
    val estado by viewModel.recuperar.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cambia del paso 1 al paso 2 con una animación
        AnimatedContent(targetState = estado.codigoEnviado, label = "pasoRecuperacion") { codigoEnviado ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!codigoEnviado) {
                        Text("Paso 1 de 2", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Text(
                            "Escribe el correo de tu cuenta y te daremos un código para crear una contraseña nueva.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        CampoFormulario(estado.email, viewModel::onRecuperarEmail, "Correo", Icons.Default.Email, estado.emailError, KeyboardType.Email)
                    } else {
                        Text("Paso 2 de 2", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        // En una app real el código llegaría por correo; aquí se muestra para la demo
                        estado.codigoDemo?.let { codigo ->
                            Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = MaterialTheme.shapes.small) {
                                Text(
                                    text = "Código para ${estado.email.trim()}: $codigo\n(demo: en producción llegaría por correo, vence en 10 minutos)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }
                        CampoFormulario(estado.codigo, viewModel::onRecuperarCodigo, "Código de 6 dígitos", Icons.Default.Lock, estado.codigoError, KeyboardType.Number)
                        CampoFormulario(
                            estado.nuevaPassword, viewModel::onRecuperarPassword, "Contraseña nueva", Icons.Default.Lock,
                            estado.passwordError, KeyboardType.Password, esPassword = true
                        )
                        CampoFormulario(
                            estado.confirmacion, viewModel::onRecuperarConfirmacion, "Repetir contraseña nueva", Icons.Default.Lock,
                            estado.confirmacionError, KeyboardType.Password, esPassword = true
                        )
                        TextButton(onClick = viewModel::volverAPedirCodigo) { Text("Usar otro correo") }
                    }
                }
            }
        }

        AvisoError(estado.errorServidor)

        if (!estado.codigoEnviado) {
            BotonCargando("Enviar código", estado.cargando) { viewModel.solicitarCodigo() }
        } else {
            BotonCargando("Cambiar contraseña", estado.cargando) { viewModel.restablecerPassword(alTerminar) }
        }
    }
}
