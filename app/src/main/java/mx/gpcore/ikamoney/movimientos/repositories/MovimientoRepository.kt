package mx.gpcore.ikamoney.movimientos.repositories

import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import mx.gpcore.ikamoney.core.database.CacheJson
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.network.exigirExito
import mx.gpcore.ikamoney.core.network.llamarApi
import mx.gpcore.ikamoney.movimientos.entities.Categoria
import mx.gpcore.ikamoney.movimientos.entities.CuentaDinero
import mx.gpcore.ikamoney.movimientos.entities.Movimiento
import mx.gpcore.ikamoney.movimientos.entities.MovimientoEntrada
import mx.gpcore.ikamoney.movimientos.entities.MovimientosMes
import mx.gpcore.ikamoney.movimientos.services.MovimientoService

class MovimientoRepository(
    private val servicio: MovimientoService,
    private val cache: CacheJson,
    private val json: Json,
) {
    /** [mes] en formato AAAA-MM. */
    suspend fun delMes(mes: String): Resultado<MovimientosMes> =
        cache.obtener("movimientos-$mes", MovimientosMes.serializer()) { servicio.delMes(mes) }

    suspend fun registrar(entrada: MovimientoEntrada): Resultado<Movimiento> = llamarApi(json) { servicio.crear(entrada) }

    suspend fun eliminar(id: String): Resultado<Unit> = llamarApi(json) { servicio.eliminar(id).exigirExito() }

    suspend fun categorias(): Resultado<List<Categoria>> =
        cache.obtener("categorias", ListSerializer(Categoria.serializer())) { servicio.categorias() }

    /** Solo las cuentas con dinero (no las de crédito, que se manejan en Tarjetas). */
    suspend fun cuentas(): Resultado<List<CuentaDinero>> =
        cache.obtener("cuentas", ListSerializer(CuentaDinero.serializer())) {
            servicio.cuentas().filter { it.tipo != "credito" && it.activa }
        }
}
