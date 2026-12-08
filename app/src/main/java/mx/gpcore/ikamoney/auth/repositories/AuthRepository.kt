package mx.gpcore.ikamoney.auth.repositories

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import mx.gpcore.ikamoney.auth.entities.GoogleEntrada
import mx.gpcore.ikamoney.auth.entities.LoginEntrada
import mx.gpcore.ikamoney.auth.entities.RecuperarEntrada
import mx.gpcore.ikamoney.auth.entities.RegistroEntrada
import mx.gpcore.ikamoney.auth.entities.SesionRespuesta
import mx.gpcore.ikamoney.auth.services.AuthService
import mx.gpcore.ikamoney.core.database.IkaDatabase
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.network.llamarApi
import mx.gpcore.ikamoney.core.session.AlmacenSesion
import mx.gpcore.ikamoney.core.session.Sesion

/** Abre y cierra la sesión. Guarda el token en AlmacenSesion; al cerrar borra también la caché de Room. */
class AuthRepository(
    private val servicio: AuthService,
    private val almacen: AlmacenSesion,
    private val baseLocal: IkaDatabase,
    private val json: Json,
) {
    suspend fun iniciarSesion(correo: String, contrasena: String): Resultado<Unit> =
        abrir { servicio.login(LoginEntrada(correo.trim().lowercase(), contrasena)) }

    suspend fun registrar(nombre: String, correo: String, contrasena: String, aceptaTerminos: Boolean): Resultado<Unit> =
        abrir { servicio.registro(RegistroEntrada(nombre.trim(), correo.trim().lowercase(), contrasena, aceptaTerminos)) }

    suspend fun iniciarConGoogle(idToken: String): Resultado<Unit> =
        abrir { servicio.google(GoogleEntrada(idToken)) }

    suspend fun recuperarContrasena(correo: String): Resultado<String> =
        llamarApi(json) { servicio.recuperar(RecuperarEntrada(correo.trim().lowercase())).mensaje }

    /** Avisa al backend (revoca el token) si hay red; con o sin red, borra todo lo local. */
    suspend fun cerrarSesion() {
        llamarApi(json) { servicio.logout() }
        almacen.borrar()
        withContext(Dispatchers.IO) { baseLocal.clearAllTables() }
    }

    private suspend fun abrir(llamada: suspend () -> SesionRespuesta): Resultado<Unit> {
        return when (val r = llamarApi(json, llamada)) {
            is Resultado.Fallo -> r
            is Resultado.Exito -> {
                val token = r.datos.accessToken
                    ?: return Resultado.Fallo(mensaje = "El servidor no devolvió el token de la app.")
                withContext(Dispatchers.IO) { baseLocal.clearAllTables() }   // por si antes entró otra cuenta
                almacen.guardar(
                    Sesion(
                        token = token,
                        expiraEnMillis = System.currentTimeMillis() + r.datos.expiraEn * 1000,
                        usuarioId = r.datos.usuario.id,
                        nombre = r.datos.usuario.nombre,
                        correo = r.datos.usuario.correo,
                    )
                )
                Resultado.Exito(Unit)
            }
        }
    }
}
