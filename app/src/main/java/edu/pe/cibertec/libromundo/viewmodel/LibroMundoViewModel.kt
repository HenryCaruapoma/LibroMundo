package edu.pe.cibertec.libromundo.viewmodel



import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import edu.pe.cibertec.libromundo.model.CategoriaLibro
import edu.pe.cibertec.libromundo.model.CompraLibros
import edu.pe.cibertec.libromundo.model.Libros
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow


data class AlertDialogData(
    val mensaje: String,
    val onConfirmar: () -> Unit,
    val onCancelar: (() -> Unit)?
)

class LibroMundoViewModel : ViewModel() {
    private val _titulo = MutableStateFlow("")
    val titulo: StateFlow<String> = _titulo

    private val _precio = MutableStateFlow("")
    val precio: StateFlow<String> = _precio

    private val _cantidad = MutableStateFlow("")
    val cantidad: StateFlow<String> = _cantidad

    private val _categoriaSeleccionada = MutableStateFlow<CategoriaLibro?>(null)
    val categoriaSeleccionada: StateFlow<CategoriaLibro?> = _categoriaSeleccionada

    val categorias = listOf(
        CategoriaLibro(1, "Ficción"),
        CategoriaLibro(2, "No Ficción"),
        CategoriaLibro(3, "Ciencia"),
        CategoriaLibro(4, "Arte"),
        CategoriaLibro(5, "Historia")
    )

    private val _libros = MutableStateFlow<List<Libros>>(emptyList())
    val libros: StateFlow<List<Libros>> = _libros

    private val _snackbarMessage = MutableSharedFlow<String>()
    val snackbarMessage = _snackbarMessage.asSharedFlow()

    private val _snackbarColor = MutableSharedFlow<Color>()
    val snackbarColor = _snackbarColor.asSharedFlow()

    private val _alertDialog = MutableStateFlow<AlertDialogData?>(null)
    val alertDialog: StateFlow<AlertDialogData?> = _alertDialog

    fun onTituloChange(newTitulo: String) { _titulo.value = newTitulo }

    fun onPrecioChange(newPrecio: String) {
        if (newPrecio.all { it.isDigit() || it == '.' }) _precio.value = newPrecio
    }

    fun onCantidadChange(newCantidad: String) {
        if (newCantidad.all { it.isDigit() }) _cantidad.value = newCantidad
    }

    fun onCategoriaSelected(categoria: CategoriaLibro) {
        _categoriaSeleccionada.value = categoria
    }

    fun agregarLibro() {
        if (titulo.value.isBlank()) { mostrarAlerta("Debe ingresar el título del libro"); return }
        val precioDouble = precio.value.toDoubleOrNull()
        if (precioDouble == null || precioDouble <= 0) { mostrarAlerta("Debe ingresar un precio válido mayor a cero"); return }
        val cantidadInt = cantidad.value.toIntOrNull()
        if (cantidadInt == null || cantidadInt <= 0) { mostrarAlerta("Debe ingresar una cantidad válida mayor a cero"); return }
        val categoria = categoriaSeleccionada.value
        if (categoria == null) { mostrarAlerta("Debe seleccionar una categoría"); return }

        val nuevoLibro = Libros(titulo.value, precioDouble, cantidadInt, categoria)
        _libros.value = _libros.value + nuevoLibro

        mostrarSnackbar("Libro agregado al carrito", Color.Green)
        _titulo.value = ""
        _precio.value = ""
        _cantidad.value = ""
    }

    fun eliminarLibro(libro: Libros) {
        _alertDialog.value = AlertDialogData(
            mensaje = "¿Eliminar el libro '${libro.titulo}' del carrito?",
            onConfirmar = {
                _libros.value = _libros.value - libro
                mostrarSnackbar("Libro eliminado del carrito", Color.Yellow)
                cerrarAlerta()
            },
            onCancelar = { cerrarAlerta() }
        )
    }

    fun calcularTotal() {
        if (_libros.value.isEmpty()) {
            mostrarAlerta("No hay libros en el carrito para calcular")
            return
        }
        val compra = CompraLibros(_libros.value.toMutableList())
        val totalFinal = compra.calcularTotalFinal()
        val (descPct, descMonto) = compra.calcularDescuento()
        val mensaje = if (descPct == 0.0)
            "Sin descuento aplicado. Total a pagar: S/. %.2f".format(totalFinal)
        else
            "Genial! Ahorraste S/. %.2f\nTotal a pagar: S/. %.2f".format(descMonto, totalFinal)
        val color = when (descPct) {
            0.0 -> Color.Gray
            0.10 -> Color.Green
            0.15 -> Color.Blue
            else -> Color(0xFFFFD700) // Dorado
        }
        mostrarSnackbar(mensaje, color)
    }

    fun limpiarCarrito() {
        _alertDialog.value = AlertDialogData(
            mensaje = "¿Está seguro de limpiar el carrito?",
            onConfirmar = {
                _libros.value = emptyList()
                _titulo.value = ""
                _precio.value = ""
                _cantidad.value = ""
                _categoriaSeleccionada.value = null
                mostrarSnackbar("Carrito limpiado", Color.LightGray)
                cerrarAlerta()
            },
            onCancelar = { cerrarAlerta() }
        )
    }

    fun mostrarResumen() {
        val totalLibros = _libros.value.sumOf { it.cantidad }
        val totalPrecio = _libros.value.sumOf { it.precio * it.cantidad }
        val mensaje = "Libros: $totalLibros - Precio total: S/. %.2f".format(totalPrecio)

        // Mostrar mensaje en Snackbar
        mostrarSnackbar(mensaje, Color.Black)
    }




    private fun mostrarAlerta(mensaje: String) {
        _alertDialog.value = AlertDialogData(mensaje, onConfirmar = { cerrarAlerta() }, onCancelar = null)
    }

    fun cerrarAlerta() { _alertDialog.value = null }

    private fun mostrarSnackbar(mensaje: String, color: Color) {
        viewModelScope.launch {
            _snackbarMessage.emit(mensaje)
            _snackbarColor.emit(color)
        }
    }
}