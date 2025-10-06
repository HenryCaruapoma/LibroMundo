package edu.pe.cibertec.libromundo.model

data class CompraLibros(
    val libros: MutableList<Libros> = mutableListOf()) {
    fun calcularTotalCantidad(): Int = libros.sumOf { it.cantidad }

    fun calcularSubtotalTotal(): Double = libros.sumOf { it.calcularSubtotal() }

    fun calcularDescuento(): Pair<Double, Double> {
        val cantidadTotal = calcularTotalCantidad()
        val descuento = when (cantidadTotal) {
            in 1..2 -> 0.0
            in 3..5 -> 0.10
            in 6..10 -> 0.15
            else -> 0.20
        }
        val montoDescuento = calcularSubtotalTotal() * descuento
        return Pair(descuento, montoDescuento)
    }

    fun calcularTotalFinal(): Double {
        val (_, montoDescuento) = calcularDescuento()
        return calcularSubtotalTotal() - montoDescuento
    }
}
