package mx.gpcore.ikamoney.score.entities

import kotlinx.serialization.Serializable

/** GET /api/v1/score: Índice de Salud Financiera de 0 a 100 con su desglose por factor. */
@Serializable
data class Score(
    val estado: String,                       // calculado | datos_faltantes
    val puntaje: Int? = null,
    val nivel: String? = null,                // saludable | en_revision | en_riesgo | critico
    val nivelTexto: String? = null,
    val topeAplicado: Boolean = false,
    val periodo: String = "",
    val factores: List<FactorScore> = emptyList(),
    val ordenMejora: List<String> = emptyList(),
    val faltantes: List<DatoFaltante> = emptyList(),
    val supuestos: List<String> = emptyList(),
)

@Serializable
data class FactorScore(
    val clave: String,
    val nombre: String,
    val formula: String = "",
    val disponible: Boolean = true,
    val peso: Double = 0.0,
    val pesoEfectivo: Double = 0.0,
    val valor: Double? = null,
    val subpuntaje: Double? = null,
    val aporte: Double = 0.0,
    val puntosPerdidos: Double = 0.0,
    val explicacion: String = "",
    val comoMejorar: String = "",
)

@Serializable
data class DatoFaltante(val dato: String, val obligatorio: Boolean, val mensaje: String)

@Serializable
data class HistorialScore(val meses: Int, val puntos: List<PuntoHistorial> = emptyList())

@Serializable
data class PuntoHistorial(val periodo: String, val puntaje: Int, val nivel: String, val nivelTexto: String)

/** Score + historial juntos: lo que muestra la pantalla. */
@Serializable
data class DetalleScore(val score: Score, val historial: HistorialScore)

enum class NivelScore { SALUDABLE, EN_REVISION, EN_RIESGO, CRITICO }

fun nivelScore(clave: String?): NivelScore = when (clave) {
    "saludable" -> NivelScore.SALUDABLE
    "en_revision" -> NivelScore.EN_REVISION
    "en_riesgo" -> NivelScore.EN_RIESGO
    else -> NivelScore.CRITICO
}
