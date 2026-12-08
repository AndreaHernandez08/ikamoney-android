package mx.gpcore.ikamoney.core.database

import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.network.llamarApi

/**
 * Estrategia "red primero, caché si no hay red":
 *  1. Llama a la API. Si responde, guarda la respuesta en Room y la devuelve.
 *  2. Si no hay conexión, devuelve lo último guardado (marcado desdeCache = true).
 *  3. Si el servidor respondió con error (400, 422…), devuelve el error tal cual.
 */
class CacheJson(private val dao: RespuestaCacheDao, private val json: Json) {

    suspend fun <T> obtener(clave: String, serializador: KSerializer<T>, remoto: suspend () -> T): Resultado<T> {
        val resultado = llamarApi(json) { remoto() }
        return when {
            resultado is Resultado.Exito -> {
                dao.guardar(RespuestaCacheEntity(clave, json.encodeToString(serializador, resultado.datos),
                    System.currentTimeMillis()))
                resultado
            }
            resultado is Resultado.Fallo && resultado.sinConexion -> leer(clave, serializador) ?: resultado
            else -> resultado
        }
    }

    suspend fun <T> leer(clave: String, serializador: KSerializer<T>): Resultado.Exito<T>? {
        val guardado = dao.obtener(clave) ?: return null
        return runCatching { json.decodeFromString(serializador, guardado.json) }.getOrNull()
            ?.let { Resultado.Exito(it, desdeCache = true) }
    }
}
