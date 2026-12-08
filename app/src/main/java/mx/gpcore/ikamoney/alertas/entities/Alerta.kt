package mx.gpcore.ikamoney.alertas.entities

import kotlinx.serialization.Serializable

@Serializable
data class Alertas(val total: Int, val sinLeer: Int, val alertas: List<Alerta> = emptyList())

@Serializable
data class Alerta(
    val id: Long,
    val regla: String,
    val severidad: String,                    // critica | atencion | informativa (reglas_alertas.json)
    val titulo: String,
    val mensaje: String,
    val accion: String = "",
    val estado: String = "activa",
    val leida: Boolean = false,
    val creadaEn: String,
)

@Serializable
data class AlertaLeer(val leida: Boolean)
