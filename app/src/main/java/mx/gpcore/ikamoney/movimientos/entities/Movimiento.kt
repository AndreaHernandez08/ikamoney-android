package mx.gpcore.ikamoney.movimientos.entities

import kotlinx.serialization.Serializable

/** GET /api/v1/movimientos?mes=AAAA-MM: ingresos y gastos del mes con totales (incluye recurrentes). */
@Serializable
data class MovimientosMes(
    val mes: String,
    val totales: TotalesMes,
    val movimientos: List<Movimiento> = emptyList(),
)

@Serializable
data class TotalesMes(
    val ingresos: Double,
    val gastos: Double,
    val gastosFijos: Double,
    val gastosVariables: Double,
    val balance: Double,
)

@Serializable
data class Movimiento(
    val id: String,                           // "ingreso-5", "gasto-12", "compra-8"
    val tipo: String,                         // ingreso | gasto
    val concepto: String,
    val monto: Double,
    val frecuencia: String,
    val fecha: String,
    val fechaFin: String? = null,
    val activo: Boolean = true,
    val categoriaId: Long? = null,
    val categoria: String? = null,
    val clase: String? = null,                // fijo | variable
    val cuentaNombre: String? = null,
    val fechaOcurrencia: String? = null,
    val pagado: Boolean = false,
    val registradoComo: String = "registro",
)

/** POST /api/v1/movimientos. En un gasto, categoría y clase son obligatorias. */
@Serializable
data class MovimientoEntrada(
    val tipo: String,
    val concepto: String,
    val monto: Double,
    val frecuencia: String = "unico",
    val fecha: String,
    val fechaFin: String? = null,
    val categoriaId: Long? = null,
    val clase: String? = null,
    val cuentaId: Long? = null,
)

@Serializable
data class Categoria(val id: Long, val nombre: String, val base: Boolean = true)

/** Cuenta con dinero (débito, ahorro, efectivo…), de donde sale un gasto o a donde entra un ingreso. */
@Serializable
data class CuentaDinero(
    val id: Long,
    val tipo: String,
    val nombre: String,
    val banco: String? = null,
    val activa: Boolean = true,
    val saldoDisponible: Double? = null,
)

enum class Frecuencia(val clave: String) {
    UNICO("unico"), SEMANAL("semanal"), QUINCENAL("quincenal"), MENSUAL("mensual"), ANUAL("anual")
}
