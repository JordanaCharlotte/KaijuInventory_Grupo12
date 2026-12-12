package com.duoc.kaijuinventory.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duoc.kaijuinventory.model.Movimiento
import com.duoc.kaijuinventory.model.TipoMovimiento
import com.duoc.kaijuinventory.ui.components.CampoFormulario
import com.duoc.kaijuinventory.ui.theme.ColorAdvertencia
import com.duoc.kaijuinventory.ui.theme.ColorAdvertenciaSuave
import com.duoc.kaijuinventory.ui.theme.ColorExito
import com.duoc.kaijuinventory.ui.theme.ColorExitoSuave
import com.duoc.kaijuinventory.viewmodel.InventoryViewModel
import com.duoc.kaijuinventory.viewmodel.MovimientoFormViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun MovimientoScreen(
    inventoryViewModel: InventoryViewModel,
    tiposPermitidos: List<TipoMovimiento> = TipoMovimiento.entries,
    formViewModel: MovimientoFormViewModel = viewModel()
) {
    val productos by inventoryViewModel.productos.collectAsState()
    val movimientos by inventoryViewModel.movimientos.collectAsState()
    val formState by formViewModel.state.collectAsState()

    var menuAbierto by remember { mutableStateOf(false) }
    var mostrarExito by remember { mutableStateOf(false) }
    var enviando by remember { mutableStateOf(false) }
    var errorServidor by remember { mutableStateOf<String?>(null) }

    val productoSeleccionado = productos.find { it.id == formState.productoId }

    // Si el tipo elegido no está permitido para el rol, se cambia al primero permitido
    LaunchedEffect(tiposPermitidos) {
        if (formState.tipo !in tiposPermitidos) tiposPermitidos.firstOrNull()?.let { formViewModel.onTipoChange(it) }
    }

    // El botón cambia de color según el tipo de movimiento elegido
    val colorBoton by animateColorAsState(
        targetValue = when (formState.tipo) {
            TipoMovimiento.ENTRADA -> ColorExito
            TipoMovimiento.SALIDA -> ColorAdvertencia
            TipoMovimiento.VENTA -> MaterialTheme.colorScheme.primary
        },
        animationSpec = tween(durationMillis = 400),
        label = "colorBotonMovimiento"
    )

    LaunchedEffect(mostrarExito) {
        if (mostrarExito) {
            delay(3000)
            mostrarExito = false
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(text = "Registrar movimiento", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Entradas, salidas y ventas actualizan el stock al instante",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Formulario dentro de una tarjeta
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Selector de producto
                    Text(
                        text = "Producto",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Box {
                        OutlinedButton(
                            onClick = { menuAbierto = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = productoSeleccionado?.nombre ?: "Seleccionar producto",
                                modifier = Modifier.weight(1f)
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = { menuAbierto = false }
                        ) {
                            productos.forEach { producto ->
                                DropdownMenuItem(
                                    text = { Text("${producto.nombre} (stock: ${producto.stock})") },
                                    onClick = {
                                        formViewModel.onProductoChange(producto.id)
                                        menuAbierto = false
                                        mostrarExito = false
                                    }
                                )
                            }
                        }
                    }
                    formState.productoError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 16.dp)
                        )
                    }

                    // Tipo de movimiento
                    Text(
                        text = "Tipo de movimiento",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    // Cada tipo es un chip con su color: verde entrada, naranja salida, azul venta
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        tiposPermitidos.forEach { tipo ->
                            val colorTipo = when (tipo) {
                                TipoMovimiento.ENTRADA -> ColorExito
                                TipoMovimiento.SALIDA -> ColorAdvertencia
                                TipoMovimiento.VENTA -> MaterialTheme.colorScheme.primary
                            }
                            val seleccionado = formState.tipo == tipo
                            FilterChip(
                                selected = seleccionado,
                                onClick = {
                                    formViewModel.onTipoChange(tipo)
                                    mostrarExito = false
                                },
                                label = { Text(tipo.etiqueta) },
                                leadingIcon = if (seleccionado) {
                                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = colorTipo,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Cantidad
                    CampoFormulario(
                        value = formState.cantidad,
                        onValueChange = {
                            formViewModel.onCantidadChange(it)
                            mostrarExito = false
                        },
                        label = "Cantidad",
                        icono = Icons.Default.Add,
                        error = formState.cantidadError,
                        keyboardType = KeyboardType.Number
                    )

                    Button(
                        onClick = {
                            errorServidor = null
                            formViewModel.registrar(productos) { id, tipo, cantidad ->
                                // Se envía a ms-movimientos; la respuesta llega después
                                enviando = true
                                inventoryViewModel.registrarMovimiento(id, tipo, cantidad) { error ->
                                    enviando = false
                                    if (error == null) mostrarExito = true else errorServidor = error
                                }
                            }
                        },
                        enabled = !enviando,
                        colors = ButtonDefaults.buttonColors(containerColor = colorBoton),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Default.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (enviando) "Enviando..." else "Registrar ${formState.tipo.etiqueta.lowercase()}")
                    }

                    // Error que devuelve el servidor (por ejemplo, sin conexión)
                    errorServidor?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }

                    // Mensaje de éxito animado
                    AnimatedVisibility(
                        visible = mostrarExito,
                        enter = fadeIn(animationSpec = tween(300)) + expandVertically(),
                        exit = fadeOut(animationSpec = tween(300)) + shrinkVertically()
                    ) {
                        Surface(
                            color = ColorExitoSuave,
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = ColorExito
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(text = "Movimiento registrado correctamente", color = ColorExito)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Historial de movimientos",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (movimientos.isEmpty()) {
            item {
                Text(
                    text = "Aún no hay movimientos registrados.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(movimientos, key = { it.id }) { movimiento ->
                MovimientoItem(movimiento)
            }
        }
    }
}

@Composable
private fun MovimientoItem(movimiento: Movimiento) {
    val esEntrada = movimiento.tipo == TipoMovimiento.ENTRADA

    val color = when (movimiento.tipo) {
        TipoMovimiento.ENTRADA -> ColorExito
        TipoMovimiento.SALIDA -> ColorAdvertencia
        TipoMovimiento.VENTA -> MaterialTheme.colorScheme.primary
    }
    val fondo = when (movimiento.tipo) {
        TipoMovimiento.ENTRADA -> ColorExitoSuave
        TipoMovimiento.SALIDA -> ColorAdvertenciaSuave
        TipoMovimiento.VENTA -> MaterialTheme.colorScheme.primaryContainer
    }
    val icono = when (movimiento.tipo) {
        TipoMovimiento.ENTRADA -> Icons.Default.KeyboardArrowUp
        TipoMovimiento.SALIDA -> Icons.Default.KeyboardArrowDown
        TipoMovimiento.VENTA -> Icons.Default.ShoppingCart
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Círculo con el ícono del tipo de movimiento
            Surface(
                color = fondo,
                shape = CircleShape,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icono, contentDescription = movimiento.tipo.etiqueta, tint = color)
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = movimiento.productoNombre,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "${movimiento.tipo.etiqueta} · ${formatearFecha(movimiento.fecha)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (esEntrada) "+${movimiento.cantidad}" else "-${movimiento.cantidad}",
                style = MaterialTheme.typography.titleMedium,
                color = color
            )
        }
    }
}

private fun formatearFecha(timestamp: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CL"))
    return formato.format(Date(timestamp))
}
