package mx.gpcore.ikamoney.alertas.services

import mx.gpcore.ikamoney.alertas.entities.Alerta
import mx.gpcore.ikamoney.alertas.entities.AlertaLeer
import mx.gpcore.ikamoney.alertas.entities.Alertas
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface AlertaService {
    @GET("api/v1/alertas")
    suspend fun listar(): Alertas

    @PATCH("api/v1/alertas/{id}")
    suspend fun marcar(@Path("id") id: Long, @Body body: AlertaLeer): Alerta
}
