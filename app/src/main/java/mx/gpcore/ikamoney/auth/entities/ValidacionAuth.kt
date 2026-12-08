package mx.gpcore.ikamoney.auth.entities

/**
 * Las mismas reglas que valida el backend (schemas/auth.py) y la PWA, para avisar antes de enviar.
 * Devuelven el error como clave; la vista lo traduce con strings.xml.
 */
enum class ErrorCampo { OBLIGATORIO, CORREO_INVALIDO, NOMBRE_CORTO, CONTRASENA_LARGO, CONTRASENA_LETRA_NUMERO, NO_COINCIDEN, TERMINOS }

object ValidacionAuth {
    private val patronCorreo = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]{2,}$")
    private val letra = Regex("[A-Za-zÁÉÍÓÚÜÑáéíóúüñ]")
    private val numero = Regex("\\d")

    fun correo(valor: String): ErrorCampo? = when {
        valor.isBlank() -> ErrorCampo.OBLIGATORIO
        !patronCorreo.matches(valor.trim()) -> ErrorCampo.CORREO_INVALIDO
        else -> null
    }

    fun nombre(valor: String): ErrorCampo? = when {
        valor.isBlank() -> ErrorCampo.OBLIGATORIO
        valor.trim().length !in 2..100 -> ErrorCampo.NOMBRE_CORTO
        else -> null
    }

    fun contrasenaNueva(valor: String): ErrorCampo? = when {
        valor.isEmpty() -> ErrorCampo.OBLIGATORIO
        valor.length !in 8..64 -> ErrorCampo.CONTRASENA_LARGO
        !letra.containsMatchIn(valor) || !numero.containsMatchIn(valor) -> ErrorCampo.CONTRASENA_LETRA_NUMERO
        else -> null
    }

    fun requisitos(valor: String) = Requisitos(
        largo = valor.length in 8..64,
        letra = letra.containsMatchIn(valor),
        numero = numero.containsMatchIn(valor),
    )

    data class Requisitos(val largo: Boolean, val letra: Boolean, val numero: Boolean)
}
