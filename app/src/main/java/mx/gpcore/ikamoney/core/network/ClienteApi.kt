package mx.gpcore.ikamoney.core.network

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy
import mx.gpcore.ikamoney.BuildConfig
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * JSON compartido: el backend usa snake_case (limite_credito) y Kotlin camelCase (limiteCredito); la
 * estrategia SnakeCase los traduce sola. Tolera campos nuevos del backend y no manda los null (PUT parcial).
 */
@OptIn(ExperimentalSerializationApi::class)
val JsonIka: Json = Json {
    namingStrategy = JsonNamingStrategy.SnakeCase
    ignoreUnknownKeys = true
    explicitNulls = false
    coerceInputValues = true
    isLenient = true
}

/**
 * Construye Retrofit. Cada petición lleva:
 *  - X-Cliente: movil  -> el backend devuelve el token en el cuerpo del login (la app no usa cookies).
 *  - Authorization: Bearer <token>  si hay sesión.
 * Si el backend responde 401 con un token puesto, la sesión venció: [alNoAutorizado] la cierra.
 */
class ClienteApi(
    private val tokenActual: () -> String?,
    private val alNoAutorizado: () -> Unit,
) {
    private val interceptorSesion = Interceptor { cadena ->
        val token = tokenActual()
        val peticion = cadena.request().newBuilder()
            .header("X-Cliente", "movil")
            .header("Accept", "application/json")
            .apply { if (!token.isNullOrBlank()) header("Authorization", "Bearer $token") }
            .build()
        val respuesta = cadena.proceed(peticion)
        if (respuesta.code == 401 && !token.isNullOrBlank()) alNoAutorizado()
        respuesta
    }

    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(40, TimeUnit.SECONDS)   // la lectura de estados de cuenta con IA puede tardar
        .addInterceptor(interceptorSesion)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            }
        }
        .build()

    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_URL)
        .client(http)
        .addConverterFactory(JsonIka.asConverterFactory("application/json".toMediaType()))
        .build()

    inline fun <reified S> crear(): S = retrofit.create(S::class.java)
}
