package mx.gpcore.ikamoney.balance.services

import mx.gpcore.ikamoney.balance.entities.Proyeccion
import retrofit2.http.GET
import retrofit2.http.Query

interface BalanceService {
    /** Balance del mes y proyección de 3 a 24 meses (por defecto 6). */
    @GET("api/v1/proyeccion")
    suspend fun proyeccion(@Query("meses") meses: Int = 6): Proyeccion
}
