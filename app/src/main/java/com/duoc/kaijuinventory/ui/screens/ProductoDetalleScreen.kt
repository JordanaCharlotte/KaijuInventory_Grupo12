package com.duoc.kaijuinventory.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.duoc.kaijuinventory.model.Producto
import com.duoc.kaijuinventory.model.TipoMovimiento
import com.duoc.kaijuinventory.ui.components.ImagenInteligente
import com.duoc.kaijuinventory.ui.theme.ColorAdvertencia
import com.duoc.kaijuinventory.ui.theme.ColorAdvertenciaSuave
import com.duoc.kaijuinventory.ui.theme.ColorExito
import com.duoc.kaijuinventory.ui.theme.ColorExitoSuave
import com.duoc.kaijuinventory.ui.theme.RojoError
import com.duoc.kaijuinventory.ui.theme.RojoErrorSuave
import com.duoc.kaijuinventory.util.imagenDeReferencia
import com.duoc.kaijuinventory.util.validarCategoriaProducto
import com.duoc.kaijuinventory.util.validarNombreProducto
import com.duoc.kaijuinventory.util.validarPrecioProducto
import com.duoc.kaijuinventory.util.validarStockMinimoProducto
import com.duoc.kaijuinventory.viewmodel.InventoryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Detalle de un producto: datos, nivel de stock, historial de movimientos (trazabilidad)
// y las acciones Editar (PUT) y Eliminar (DELETE) contra ms-productos
@Composable
fun ProductoDetalleScreen(
    productoId: Int,
    viewModel: InventoryViewModel,
    puedeEditar: Boolean = true,
    puedeEliminar: Boolean = true,
    onEliminado: () -> Unit = {},
    onMensaje: (String) -> Unit = {}
) {
    val productos by viewModel.productos.collectAsState()
    val movimientos by viewModel.movimientos.collectAsState()

    val producto = productos.find { it.id == productoId }

    if (producto == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No se encontró el producto")
        }
        return
    }

    val historial = movimientos.filter { it.productoId == productoId }
    val totalEntradas = historial.filter { it.tipo == TipoMovimiento.ENTRADA }.sumOf { it.cantidad }
    val totalSalidas = historial.filter { it.tipo == TipoMovimiento.SALIDA }.sumOf { it.cantidad }
    val totalVendido = historial.filter { it.tipo == TipoMovimiento.VENTA }.sumOf { it.cantidad }

    val sinStock = producto.stock == 0
    val stockBajo = !sinStock && producto.stock <= producto.stockMinimo
    val colorEstado = when {
        sinStock -> RojoError
        stockBajo -> ColorAdvertencia
        else -> ColorExito
    }
    val fondoEstado = when {
        sinStock -> RojoErrorSuave
        stockBajo -> ColorAdvertenciaSuave
        else -> ColorExitoSuave
    }

    // La barra parte en 0 y se llena al abrir la pantalla
    var mostrar by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { mostrar = true }
    val progreso by animateFloatAsState(
        targetValue = if (mostrar) calcularProgresoStock(producto.stock, producto.stockMinimo) else 0f,
        animationSpec = tween(800),
        label = "progresoDetalle"
    )

    val precio = "%,.0f".format(Locale.forLanguageTag("es-CL"), producto.precio)

    // Estado de los diálogos de Editar y Eliminar
    var mostrarEditar by remember { mutableStateOf(false) }
    var mostrarEliminar by remember { mutableStateOf(false) }
    var procesando by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Cabecera con imagen y datos principales
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ImagenInteligente(
                        fotoPath = producto.fotoPath,
                        imagenReferencia = imagenDeReferencia(producto.nombre, producto.categoria),
                        tamano = 140.dp,
                        forma = RoundedCornerShape(24.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = producto.nombre, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        text = producto.categoria,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "$$precio",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                    if (producto.codigoBarra.isNotBlank()) {
                        Text(
                            text = "Código: ${producto.codigoBarra}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Acciones sobre el producto: Editar (PUT) y Eliminar (DELETE)
        // Solo se muestran si el rol tiene permiso (el auditor y el vendedor no ven ninguno)
        if (puedeEditar || puedeEliminar) item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (puedeEditar) OutlinedButton(
                    onClick = { mostrarEditar = true },
                    enabled = !procesando,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Edit, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Editar")
                }
                if (puedeEliminar) Button(
                    onClick = { mostrarEliminar = true },
                    enabled = !procesando,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Eliminar")
                }
            }
        }

        // Nivel de stock
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = fondoEstado)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // El número y el texto se alinean por la línea base de la letra
                    Row {
                        Text(
                            text = producto.stock.toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = colorEstado,
                            modifier = Modifier.alignByBaseline()
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (producto.stock == 1) "unidad disponible" else "unidades disponibles",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colorEstado,
                            modifier = Modifier.alignByBaseline()
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progreso },
                        color = colorEstado,
                        trackColor = Color.White,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            sinStock -> "Producto agotado: hay que reponerlo"
                            stockBajo -> "Bajo el mínimo de ${producto.stockMinimo} unidades"
                            else -> "Stock mínimo: ${producto.stockMinimo} unidades"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colorEstado
                    )
                }
            }
        }

        // Totales de movimientos del producto
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TotalMovimiento("Entradas", "+$totalEntradas", ColorExito, Modifier.weight(1f))
                TotalMovimiento("Salidas", "-$totalSalidas", ColorAdvertencia, Modifier.weight(1f))
                TotalMovimiento("Vendidos", "$totalVendido", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            }
        }

        item {
            Text(
                text = "Historial del producto",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (historial.isEmpty()) {
            item {
                Text(
                    text = "Este producto todavía no tiene movimientos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(historial, key = { it.id }) { movimiento ->
                val color = when (movimiento.tipo) {
                    TipoMovimiento.ENTRADA -> ColorExito
                    TipoMovimiento.SALIDA -> ColorAdvertencia
                    TipoMovimiento.VENTA -> MaterialTheme.colorScheme.primary
                }
                val signo = if (movimiento.tipo == TipoMovimiento.ENTRADA) "+" else "-"
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = movimiento.tipo.etiqueta, style = MaterialTheme.typography.titleSmall, color = color)
                            Text(
                                text = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.forLanguageTag("es-CL"))
                                    .format(Date(movimiento.fecha)),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = "$signo${movimiento.cantidad}",
                            style = MaterialTheme.typography.titleMedium,
                            color = color
                        )
                    }
                }
            }
        }
    }

    // Confirmación antes de eliminar: es una acción que no se puede deshacer
    if (mostrarEliminar) {
        AlertDialog(
            onDismissRequest = { mostrarEliminar = false },
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text("¿Eliminar producto?") },
            text = { Text("Se eliminará \"${producto.nombre}\" del servidor. Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    mostrarEliminar = false
                    procesando = true
                    viewModel.eliminarProducto(producto.id) { error ->
                        procesando = false
                        if (error == null) onEliminado() else onMensaje(error)
                    }
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarEliminar = false }) { Text("Cancelar") }
            }
        )
    }

    if (mostrarEditar) {
        EditarProductoDialog(
            producto = producto,
            procesando = procesando,
            onCancelar = { mostrarEditar = false },
            onGuardar = { editado ->
                procesando = true
                viewModel.editarProducto(editado) { error ->
                    procesando = false
                    if (error == null) {
                        mostrarEditar = false
                        onMensaje("Producto actualizado en el servidor")
                    } else {
                        onMensaje(error)
                    }
                }
            }
        )
    }
}

// Formulario para editar un producto. Las validaciones están en util/ValidacionesProducto.kt.
// El stock no se edita aquí: solo cambia con entradas, salidas y ventas (trazabilidad).
@Composable
private fun EditarProductoDialog(
    producto: Producto,
    procesando: Boolean,
    onCancelar: () -> Unit,
    onGuardar: (Producto) -> Unit
) {
    var nombre by remember { mutableStateOf(producto.nombre) }
    var categoria by remember { mutableStateOf(producto.categoria) }
    var precio by remember {
        mutableStateOf(
            if (producto.precio % 1.0 == 0.0) producto.precio.toLong().toString()
            else producto.precio.toString()
        )
    }
    var stockMinimo by remember { mutableStateOf(producto.stockMinimo.toString()) }
    var intentoGuardar by remember { mutableStateOf(false) }

    // Los errores se muestran recién después del primer intento de guardar
    val errorNombre = if (intentoGuardar) validarNombreProducto(nombre) else null
    val errorCategoria = if (intentoGuardar) validarCategoriaProducto(categoria) else null
    val errorPrecio = if (intentoGuardar) validarPrecioProducto(precio) else null
    val errorStockMinimo = if (intentoGuardar) validarStockMinimoProducto(stockMinimo) else null

    AlertDialog(
        onDismissRequest = { if (!procesando) onCancelar() },
        icon = { Icon(Icons.Default.Edit, contentDescription = null) },
        title = { Text("Editar producto") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre") },
                    isError = errorNombre != null,
                    supportingText = { errorNombre?.let { Text(it) } },
                    singleLine = true
                )
                OutlinedTextField(
                    value = categoria,
                    onValueChange = { categoria = it },
                    label = { Text("Categoría") },
                    isError = errorCategoria != null,
                    supportingText = { errorCategoria?.let { Text(it) } },
                    singleLine = true
                )
                OutlinedTextField(
                    value = precio,
                    onValueChange = { precio = it },
                    label = { Text("Precio") },
                    isError = errorPrecio != null,
                    supportingText = { errorPrecio?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                OutlinedTextField(
                    value = stockMinimo,
                    onValueChange = { stockMinimo = it },
                    label = { Text("Stock mínimo") },
                    isError = errorStockMinimo != null,
                    supportingText = { errorStockMinimo?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !procesando,
                onClick = {
                    intentoGuardar = true
                    val hayErrores = listOf(
                        validarNombreProducto(nombre),
                        validarCategoriaProducto(categoria),
                        validarPrecioProducto(precio),
                        validarStockMinimoProducto(stockMinimo)
                    ).any { it != null }

                    if (!hayErrores) {
                        onGuardar(
                            producto.copy(
                                nombre = nombre.trim(),
                                categoria = categoria.trim(),
                                precio = precio.trim().toDouble(),
                                stockMinimo = stockMinimo.trim().toInt()
                            )
                        )
                    }
                }
            ) {
                Text(if (procesando) "Guardando..." else "Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !procesando) { Text("Cancelar") }
        }
    )
}

@Composable
private fun TotalMovimiento(titulo: String, valor: String, color: Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = valor, style = MaterialTheme.typography.titleLarge, color = color)
            Text(
                text = titulo,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
