package mx.gpcore.ikamoney.deudas.services

import mx.gpcore.ikamoney.deudas.entities.Deuda
import mx.gpcore.ikamoney.deudas.entities.DeudaEntrada
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface DeudaService {
    @GET("api/v1/deudas")
    suspend fun listar(): List<Deuda>

    @GET("api/v1/deudas/{id}")
    suspend fun detalle(@Path("id") id: Long): Deuda

    @POST("api/v1/deudas")
    suspend fun crear(@Body body: DeudaEntrada): Deuda

    @PUT("api/v1/deudas/{id}")
    suspend fun editar(@Path("id") id: Long, @Body body: DeudaEntrada): Deuda

    @DELETE("api/v1/deudas/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
