package edu.pe.cibertec.libromundo.model


data class Libros(

    val titulo: String,
    val precio: Double,
    val cantidad: Int,
    val categoria: CategoriaLibro
) {
    fun calcularSubtotal(): Double = precio * cantidad
}
