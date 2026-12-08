package mx.gpcore.ikamoney.auth.entities

import kotlinx.serialization.Serializable

@Serializable
data class Usuario(val id: Long, val nombre: String, val correo: String, val moneda: String = "MXN")

/** Respuesta de login, registro y google. Con X-Cliente: movil trae el token. */
@Serializable
data class SesionRespuesta(
    val accessToken: String? = null,
    val tokenType: String? = null,
    val expiraEn: Long,
    val usuario: Usuario,
)

@Serializable
data class LoginEntrada(val correo: String, val contrasena: String)

@Serializable
data class RegistroEntrada(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val aceptaTerminos: Boolean,
)

@Serializable
data class GoogleEntrada(val idToken: String, val aceptaTerminos: Boolean = true)

@Serializable
data class RecuperarEntrada(val correo: String)

@Serializable
data class MensajeRespuesta(val mensaje: String)
