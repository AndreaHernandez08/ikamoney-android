package mx.gpcore.ikamoney.core.network

import kotlinx.serialization.Serializable

/** Formato de error del backend (T17 §3): siempre { codigo, mensaje, campos }. */
@Serializable
data class ErrorApi(
    val codigo: String? = null,
    val mensaje: String? = null,
    val campos: List<CampoError> = emptyList(),
)

@Serializable
data class CampoError(val campo: String = "", val mensaje: String = "")
