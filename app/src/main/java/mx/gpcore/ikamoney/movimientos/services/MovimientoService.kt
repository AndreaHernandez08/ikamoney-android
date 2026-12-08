package mx.gpcore.ikamoney.movimientos.services

import mx.gpcore.ikamoney.movimientos.entities.Categoria
import mx.gpcore.ikamoney.movimientos.entities.CuentaDinero
import mx.gpcore.ikamoney.movimientos.entities.Movimiento
import mx.gpcore.ikamoney.movimientos.entities.MovimientoEntrada
import mx.gpcore.ikamoney.movimientos.entities.MovimientosMes
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MovimientoService {
    @GET("api/v1/movimientos")
    suspend fun delMes(@Query("mes") mes: String): MovimientosMes

    @POST("api/v1/movimientos")
    suspend fun crear(@Body body: MovimientoEntrada): Movimiento

    @DELETE("api/v1/movimientos/{id}")
    suspend fun eliminar(@Path("id") id: String): Response<Unit>

    @GET("api/v1/categorias")
    suspend fun categorias(): List<Categoria>

    @GET("api/v1/cuentas")
    suspend fun cuentas(): List<CuentaDinero>
}
