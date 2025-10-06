package edu.pe.cibertec.libromundo.ui.screen


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import edu.pe.cibertec.libromundo.model.CategoriaLibro
import edu.pe.cibertec.libromundo.model.Libros
import edu.pe.cibertec.libromundo.viewmodel.LibroMundoViewModel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibroMundoScreen(viewModel: LibroMundoViewModel = viewModel()) {
    val titulo by viewModel.titulo.collectAsState()
    val precio by viewModel.precio.collectAsState()
    val cantidad by viewModel.cantidad.collectAsState()
    val categoriaSeleccionada by viewModel.categoriaSeleccionada.collectAsState()
    val libros = viewModel.libros.collectAsState().value
    val alertDialogData by viewModel.alertDialog.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.snackbarMessage) {
        viewModel.snackbarMessage.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.mostrarResumen() }) {
                Icon(Icons.AutoMirrored.Filled.List, contentDescription = "Resumen")
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextField(
                value = titulo,
                onValueChange = viewModel::onTituloChange,
                label = { Text("Título del libro") },
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = precio,
                onValueChange = viewModel::onPrecioChange,
                label = { Text("Precio") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            TextField(
                value = cantidad,
                onValueChange = viewModel::onCantidadChange,
                label = { Text("Cantidad") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            CategoriaDropdown(
                categorias = viewModel.categorias,
                categoriaSeleccionada = categoriaSeleccionada,
                onCategoriaSelected = viewModel::onCategoriaSelected
            )
            Button(
                onClick = viewModel::agregarLibro,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Agregar")
            }
            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(libros) { libro ->
                    LibroItem(libro, onEliminar = { viewModel.eliminarLibro(libro) })
                }
            }
            Button(
                onClick = viewModel::calcularTotal,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Calcular Total")
            }
            Button(
                onClick = viewModel::limpiarCarrito,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
            ) {
                Text("Limpiar Carrito", color = Color.White)
            }
        }
    }

    alertDialogData?.let { data ->
        AlertDialog(
            onDismissRequest = viewModel::cerrarAlerta,
            title = { Text("Confirmación") },
            text = { Text(data.mensaje) },
            confirmButton = {
                TextButton(onClick = data.onConfirmar) { Text("Sí") }
            },
            dismissButton = {
                data.onCancelar?.let {
                    TextButton(onClick = it) { Text("No") }
                }
            }
        )
    }
}

@Composable
fun CategoriaDropdown(
    categorias: List<CategoriaLibro>,
    categoriaSeleccionada: CategoriaLibro?,
    onCategoriaSelected: (CategoriaLibro) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        TextField(
            value = categoriaSeleccionada?.nombre ?: "Seleccione categoría",
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { expanded = true }),
            enabled = false,
            trailingIcon = {
                Icon(Icons.Filled.ArrowDropDown, contentDescription = "Dropdown")
            },
            label = { Text("Categoría") }
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                categorias.forEach { categoria ->
                    DropdownMenuItem(
                        text = { Text(categoria.nombre) },
                        onClick = {
                            onCategoriaSelected(categoria)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}
@Composable
fun LibroItem(libro: Libros, onEliminar: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        elevation = CardDefaults.cardElevation()
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(libro.titulo, fontWeight = FontWeight.Bold)
                Text("Precio: S/. ${libro.precio}")
                Text("Cantidad: ${libro.cantidad}")
                Text("Categoría: ${libro.categoria.nombre}")
                Text("Subtotal: S/. ${"%.2f".format(libro.calcularSubtotal())}")
            }
            IconButton(onClick = onEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar")
            }
        }
    }
}
