package mx.gpcore.ikamoney.deudas.entities

import kotlinx.serialization.Serializable

/** Préstamo o crédito (DeudaOut). */
@Serializable
data class Deuda(
    val id: Long,
    val nombre: String,
    val acreedor: String? = null,
    val tipo: String,
    val montoOriginal: Double,
    val saldoActual: Double,
    val tasaAnual: Double? = null,
    val pagoMensual: Double? = null,
    val diaPago: Int? = null,
    val fechaInicio: String? = null,
    val estatus: String = "activa",
    val proximaFechaPago: String? = null,
    val pagadoMes: Double = 0.0,
)

/** Cuerpo de POST y PUT /api/v1/deudas. */
@Serializable
data class DeudaEntrada(
    val nombre: String,
    val acreedor: String? = null,
    val tipo: String,
    val montoOriginal: Double,
    val saldoActual: Double,
    val tasaAnual: Double? = null,
    val pagoMensual: Double? = null,
    val diaPago: Int? = null,
    val fechaInicio: String? = null,
)

/** Los cinco tipos que acepta el backend (TipoDeuda). */
enum class TipoDeuda(val clave: String) {
    PRESTAMO_PERSONAL("prestamo_personal"),
    CREDITO_AUTO("credito_auto"),
    CREDITO_HIPOTECARIO("credito_hipotecario"),
    FAMILIAR_AMIGO("familiar_amigo"),
    OTRO("otro");

    companion object {
        fun de(clave: String) = entries.firstOrNull { it.clave == clave } ?: OTRO
    }
}

val Deuda.progreso: Float
    get() = if (montoOriginal <= 0) 0f else (1 - saldoActual / montoOriginal).toFloat().coerceIn(0f, 1f)
