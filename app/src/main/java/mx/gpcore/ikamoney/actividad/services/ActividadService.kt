package mx.gpcore.ikamoney.actividad.services

import mx.gpcore.ikamoney.actividad.entities.Actividad
import retrofit2.http.GET
import retrofit2.http.Query

interface ActividadService {
    @GET("api/v1/actividad")
    suspend fun listar(@Query("limite") limite: Int = 50): Actividad
}
