package mx.gpcore.ikamoney.actividad.entities

import kotlinx.serialization.Serializable

/**
 * GET /api/v1/actividad. Cada escritura en la API se publica en RabbitMQ; un worker la guarda en
 * MongoDB y este endpoint la lee. Así la app muestra la bitácora de lo que ha hecho el usuario.
 */
@Serializable
data class Actividad(val disponible: Boolean, val eventos: List<Evento> = emptyList())

@Serializable
data class Evento(
    val id: String,
    val tipo: String,
    val descripcion: String,
    val fecha: String,
    val datos: Map<String, String> = emptyMap(),
)
