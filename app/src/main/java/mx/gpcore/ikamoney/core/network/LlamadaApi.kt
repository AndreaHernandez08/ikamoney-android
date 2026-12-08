package mx.gpcore.ikamoney.core.network

import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

/**
 * Ejecuta una llamada de Retrofit y la convierte en [Resultado]. Aquí se traduce el JSON de error del
 * backend y se distingue "sin conexión" (para mostrar los datos guardados en Room) de un error real.
 */
suspend fun <T> llamarApi(json: Json, bloque: suspend () -> T): Resultado<T> = try {
    Resultado.Exito(bloque())
} catch (e: CancellationException) {
    throw e
} catch (e: HttpException) {
    falloDeHttp(json, e.code(), e.response()?.errorBody()?.string())
} catch (e: IOException) {
    Resultado.Fallo(sinConexion = true)
} catch (e: Exception) {
    Resultado.Fallo(mensaje = null)
}

fun falloDeHttp(json: Json, status: Int, cuerpo: String?): Resultado.Fallo {
    val error = cuerpo?.let { runCatching { json.decodeFromString(ErrorApi.serializer(), it) }.getOrNull() }
    return Resultado.Fallo(
        mensaje = error?.mensaje,
        codigo = error?.codigo,
        campos = error?.campos.orEmpty().associate { it.campo to it.mensaje },
        status = status,
    )
}

/** Para endpoints que responden 204 o cuyo cuerpo no interesa (Response<Unit>): lanza si no fue 2xx. */
fun Response<*>.exigirExito() {
    if (!isSuccessful) throw HttpException(this)
}
