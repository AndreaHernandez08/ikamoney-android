package mx.gpcore.ikamoney.core.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.almacen by preferencesDataStore(name = "sesion")

/** Datos de la sesión abierta. El token se manda en Authorization: Bearer. */
data class Sesion(
    val token: String,
    val expiraEnMillis: Long,
    val usuarioId: Long,
    val nombre: String,
    val correo: String,
)

sealed interface EstadoSesion {
    data object Cargando : EstadoSesion
    data object SinSesion : EstadoSesion
    data class Activa(val sesion: Sesion) : EstadoSesion
}

/**
 * Guarda la sesión en DataStore (privado de la app). La contraseña nunca se guarda. Al vencer el token
 * (24 h, igual que la PWA) la sesión deja de contar como activa y la app vuelve al inicio de sesión.
 */
class AlmacenSesion(private val context: Context) {
    private object Claves {
        val TOKEN = stringPreferencesKey("token")
        val EXPIRA = longPreferencesKey("expira_en")
        val ID = longPreferencesKey("usuario_id")
        val NOMBRE = stringPreferencesKey("nombre")
        val CORREO = stringPreferencesKey("correo")
    }

    /** Lo lee el interceptor de OkHttp en cada petición, sin tocar el disco. */
    @Volatile
    var tokenActual: String? = null
        private set

    val estado: Flow<EstadoSesion> = context.almacen.data.map { p ->
        val token = p[Claves.TOKEN]
        val expira = p[Claves.EXPIRA] ?: 0L
        if (token.isNullOrBlank() || expira <= System.currentTimeMillis()) {
            tokenActual = null
            EstadoSesion.SinSesion
        } else {
            tokenActual = token
            EstadoSesion.Activa(
                Sesion(token, expira, p[Claves.ID] ?: 0L, p[Claves.NOMBRE].orEmpty(), p[Claves.CORREO].orEmpty())
            )
        }
    }

    suspend fun guardar(sesion: Sesion) {
        tokenActual = sesion.token
        context.almacen.edit { p ->
            p[Claves.TOKEN] = sesion.token
            p[Claves.EXPIRA] = sesion.expiraEnMillis
            p[Claves.ID] = sesion.usuarioId
            p[Claves.NOMBRE] = sesion.nombre
            p[Claves.CORREO] = sesion.correo
        }
    }

    suspend fun borrar() {
        tokenActual = null
        context.almacen.edit { it.clear() }
    }
}
