package mx.gpcore.ikamoney.tarjetas.entities

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/** Tarjeta de crédito tal como la responde GET /api/v1/tarjetas (TarjetaOut del backend). */
@Serializable
data class Tarjeta(
    val id: Long,
    val nombre: String,
    val banco: String,
    @SerialName("ultimos_4") val ultimos4: String? = null,
    val limiteCredito: Double,
    val saldoActual: Double,
    val creditoDisponible: Double = 0.0,
    val porcentajeLimiteUsado: Double = 0.0,
    val diaCorte: Int,
    val diaPago: Int,
    val tasaAnual: Double? = null,
    val activa: Boolean = true,
    val proximaFechaCorte: String = "",
    val proximaFechaPago: String = "",
    val pagadoMes: Double = 0.0,
)

/** Cuerpo de POST y PUT /api/v1/tarjetas (TarjetaCrear / TarjetaEditar). */
@Serializable
data class TarjetaEntrada(
    val nombre: String,
    val banco: String,
    @SerialName("ultimos_4") val ultimos4: String? = null,
    val limiteCredito: Double,
    val saldoActual: Double,
    val diaCorte: Int,
    val diaPago: Int,
    val tasaAnual: Double? = null,
    val activa: Boolean = true,
)

/** Compra a meses sin intereses ligada a una tarjeta (MsiOut). */
@Serializable
data class CompraMsi(
    val id: Long,
    val tarjetaId: Long,
    val descripcion: String,
    val montoOriginal: Double,
    val numMensualidades: Int,
    val mensualidadesPagadas: Int,
    val mensualidadesRestantes: Int,
    val montoMensualidad: Double,
    val saldoPendiente: Double,
    val fechaCompra: String,
    val estatus: String,
)

@Serializable
data class CompraMsiEntrada(
    val tarjetaId: Long,
    val descripcion: String,
    val montoOriginal: Double,
    val numMensualidades: Int,
    val fechaCompra: String,
)

/** Nivel de uso del límite con los mismos cortes que el semáforo de la PWA. */
enum class NivelUso { SANO, PRECAUCION, RIESGO, CRITICO }

fun Tarjeta.nivelUso(): NivelUso = when {
    porcentajeLimiteUsado >= 90 -> NivelUso.CRITICO
    porcentajeLimiteUsado >= 70 -> NivelUso.RIESGO
    porcentajeLimiteUsado >= 30 -> NivelUso.PRECAUCION
    else -> NivelUso.SANO
}
