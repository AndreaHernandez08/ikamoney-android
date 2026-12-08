package mx.gpcore.ikamoney.tarjetas.services

import mx.gpcore.ikamoney.tarjetas.entities.CompraMsi
import mx.gpcore.ikamoney.tarjetas.entities.CompraMsiEntrada
import mx.gpcore.ikamoney.tarjetas.entities.Tarjeta
import mx.gpcore.ikamoney.tarjetas.entities.TarjetaEntrada
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface TarjetaService {
    @GET("api/v1/tarjetas")
    suspend fun listar(): List<Tarjeta>

    @GET("api/v1/tarjetas/{id}")
    suspend fun detalle(@Path("id") id: Long): Tarjeta

    @POST("api/v1/tarjetas")
    suspend fun crear(@Body body: TarjetaEntrada): Tarjeta

    @PUT("api/v1/tarjetas/{id}")
    suspend fun editar(@Path("id") id: Long, @Body body: TarjetaEntrada): Tarjeta

    @DELETE("api/v1/tarjetas/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    @GET("api/v1/msi")
    suspend fun comprasMsi(@Query("tarjeta_id") tarjetaId: Long, @Query("estatus") estatus: String = "activo"): List<CompraMsi>

    @POST("api/v1/msi")
    suspend fun crearMsi(@Body body: CompraMsiEntrada): CompraMsi

    @DELETE("api/v1/msi/{id}")
    suspend fun eliminarMsi(@Path("id") id: Long): Response<Unit>
}
