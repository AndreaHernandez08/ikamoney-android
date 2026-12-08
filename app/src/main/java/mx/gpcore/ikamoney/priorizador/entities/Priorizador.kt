package mx.gpcore.ikamoney.priorizador.entities

import kotlinx.serialization.Serializable

/** GET /api/v1/priorizador: deudas ordenadas por costo real y plan de pagos (Fórmulas 9 y 10). */
@Serializable
data class Priorizador(
    val estado: String,                       // calculado | sin_deudas
    val periodo: String,
    val ranking: List<PosicionDeuda> = emptyList(),
    val sinRanking: List<DeudaSinRanking> = emptyList(),
    val resumen: String = "",
    val interesesMesTotal: Double = 0.0,
    val pagosMinimosTotal: Double = 0.0,
    val msiMesTotal: Double = 0.0,
    val bolaDeNieve: BolaDeNieve? = null,
    val plan: PlanPagos? = null,
)

@Serializable
data class PosicionDeuda(
    val posicion: Int,
    val clave: String,
    val tipo: String,                         // tarjeta | deuda
    val id: Long,
    val nombre: String,
    val saldo: Double,
    val tasaAnual: Double,
    val tasaMensual: Double,
    val costoAnualCompuesto: Double,
    val interesMes: Double,
    val utilizacion: Double? = null,
    val pagoMinimo: Double? = null,
    val ahorroPorMil: Double,
    val accion: String,                       // abonar_extra | pagar_minimo
    val razon: String,
    val avisos: List<AvisoPriorizador> = emptyList(),
)

@Serializable
data class AvisoPriorizador(val codigo: String, val mensaje: String)

@Serializable
data class DeudaSinRanking(
    val clave: String,
    val tipo: String,
    val id: Long,
    val nombre: String,
    val saldo: Double,
    val pagoMensual: Double? = null,
    val motivo: String,
    val mensaje: String,
)

@Serializable
data class BolaDeNieve(
    val coincide: Boolean,
    val masChicaNombre: String,
    val diferenciaPorMil: Double,
    val mensaje: String,
)

@Serializable
data class PlanPagos(
    val extraMensual: Double,
    val extraSugerido: Double,
    val presupuestoMensual: Double,
    val escenarioBaseTexto: String = "",
    val total: TotalPlan,
    val mensaje: String = "",
)

@Serializable
data class TotalPlan(
    val mesesPlan: Int? = null,
    val liquidacionPlan: String? = null,
    val interesesPlan: Double? = null,
    val mesesBase: Int? = null,
    val liquidacionBase: String? = null,
    val interesesBase: Double? = null,
    val ahorro: Double? = null,
    val mesesMenos: Int? = null,
)
