package mx.gpcore.ikamoney.priorizador.services

import mx.gpcore.ikamoney.priorizador.entities.Priorizador
import retrofit2.http.GET
import retrofit2.http.Query

interface PriorizadorService {
    /** Deudas de la más cara a la más barata y plan de pagos con [extraMensual] además de los mínimos. */
    @GET("api/v1/priorizador")
    suspend fun obtener(@Query("extra_mensual") extraMensual: Double = 0.0): Priorizador
}
