package mx.gpcore.ikamoney.balance.entities

import kotlinx.serialization.Serializable

/** GET /api/v1/proyeccion: balance del mes y proyección de los meses siguientes (Fórmulas 1 a 3). */
@Serializable
data class Proyeccion(
    val estado: String,                       // completo | sin_ingresos | sin_datos
    val mesInicio: String,
    val meses: Int,
    val avisos: List<AvisoProyeccion> = emptyList(),
    val supuestos: SupuestosProyeccion? = null,
    val balanceMes: MesProyeccion? = null,
    val proyeccion: List<MesProyeccion> = emptyList(),
    val resumen: ResumenProyeccion? = null,
)

@Serializable
data class AvisoProyeccion(val codigo: String, val mensaje: String)

@Serializable
data class MesProyeccion(
    val mes: Int,
    val periodo: String,
    val ingresos: Double,
    val gastosFijos: Double,
    val gastosVariables: Double,
    val pagosTarjetas: Double,
    val mensualidadesMsi: Double,
    val otrasCuotas: Double,
    val compromisos: Double,
    val flujo: Double,
    val acumulado: Double,
    val saldoTarjetas: Double,
    val msiActivos: Int,
)

@Serializable
data class ResumenProyeccion(
    val flujoMinimo: Double,
    val mesFlujoMinimo: Int,
    val acumuladoMinimo: Double,
    val mesesEnNegativo: Int,
    val saldoTarjetasFinal: Double,
)

@Serializable
data class SupuestosProyeccion(
    val ahorroInicial: Double,
    val gastosVariablesEstimados: Double = 0.0,
    val baseGastosVariables: String = "",
    val nota: String = "",
)
