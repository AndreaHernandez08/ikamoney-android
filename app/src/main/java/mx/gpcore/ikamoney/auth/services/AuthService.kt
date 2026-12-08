package mx.gpcore.ikamoney.auth.services

import mx.gpcore.ikamoney.auth.entities.GoogleEntrada
import mx.gpcore.ikamoney.auth.entities.LoginEntrada
import mx.gpcore.ikamoney.auth.entities.MensajeRespuesta
import mx.gpcore.ikamoney.auth.entities.RecuperarEntrada
import mx.gpcore.ikamoney.auth.entities.RegistroEntrada
import mx.gpcore.ikamoney.auth.entities.SesionRespuesta
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** Endpoints de /api/auth del backend FastAPI. */
interface AuthService {
    @POST("api/auth/login")
    suspend fun login(@Body body: LoginEntrada): SesionRespuesta

    @POST("api/auth/registro")
    suspend fun registro(@Body body: RegistroEntrada): SesionRespuesta

    /** Servicio de terceros: el ID token de Google se valida en el backend contra Google. */
    @POST("api/auth/google")
    suspend fun google(@Body body: GoogleEntrada): SesionRespuesta

    @POST("api/auth/recuperar-contrasena")
    suspend fun recuperar(@Body body: RecuperarEntrada): MensajeRespuesta

    @POST("api/auth/logout")
    suspend fun logout(): Response<Unit>
}
