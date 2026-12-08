package mx.gpcore.ikamoney.core.network

/**
 * Resultado de una operación contra la API (o la caché). Las pantallas nunca ven excepciones:
 * reciben Exito (con la marca de si vino de la caché local) o Fallo (con el mensaje del backend).
 */
sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T, val desdeCache: Boolean = false) : Resultado<T>

    data class Fallo(
        /** Mensaje del backend (ya viene en español y pensado para el usuario). Null = usar uno genérico. */
        val mensaje: String? = null,
        val codigo: String? = null,
        /** True si no hubo respuesta del servidor (sin internet, servidor apagado, tiempo agotado). */
        val sinConexion: Boolean = false,
        /** Errores por campo del formulario: nombre del campo -> mensaje. */
        val campos: Map<String, String> = emptyMap(),
        val status: Int? = null,
    ) : Resultado<Nothing>
}

inline fun <T, R> Resultado<T>.mapear(transformar: (T) -> R): Resultado<R> = when (this) {
    is Resultado.Exito -> Resultado.Exito(transformar(datos), desdeCache)
    is Resultado.Fallo -> this
}
