package mx.gpcore.ikamoney.tarjetas.repositories

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import mx.gpcore.ikamoney.core.database.CacheJson
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.network.exigirExito
import mx.gpcore.ikamoney.core.network.llamarApi
import mx.gpcore.ikamoney.tarjetas.entities.CompraMsi
import mx.gpcore.ikamoney.tarjetas.entities.CompraMsiEntrada
import mx.gpcore.ikamoney.tarjetas.entities.Tarjeta
import mx.gpcore.ikamoney.tarjetas.entities.TarjetaEntrada
import mx.gpcore.ikamoney.tarjetas.entities.aEntidad
import mx.gpcore.ikamoney.tarjetas.entities.aModelo
import mx.gpcore.ikamoney.tarjetas.services.TarjetaService

/**
 * Fuente única de tarjetas para las pantallas. Las vistas observan Room ([observar]); [refrescar]
 * trae la lista del servidor y reemplaza la copia local. Sin conexión, Room sigue mostrando lo último.
 */
class TarjetaRepository(
    private val servicio: TarjetaService,
    private val dao: TarjetaDao,
    private val cache: CacheJson,
    private val json: Json,
) {
    fun observar(): Flow<List<Tarjeta>> = dao.observar().map { lista -> lista.map { it.aModelo() } }

    suspend fun refrescar(): Resultado<Unit> = when (val r = llamarApi(json) { servicio.listar() }) {
        is Resultado.Exito -> {
            dao.reemplazar(r.datos.map { it.aEntidad() })
            Resultado.Exito(Unit)
        }
        is Resultado.Fallo -> r
    }

    suspend fun detalle(id: Long): Resultado<Tarjeta> = when (val r = llamarApi(json) { servicio.detalle(id) }) {
        is Resultado.Exito -> {
            dao.guardar(r.datos.aEntidad())
            r
        }
        is Resultado.Fallo ->
            if (r.sinConexion) dao.porId(id)?.let { Resultado.Exito(it.aModelo(), desdeCache = true) } ?: r else r
    }

    suspend fun guardar(id: Long?, entrada: TarjetaEntrada): Resultado<Tarjeta> {
        val r = llamarApi(json) { if (id == null) servicio.crear(entrada) else servicio.editar(id, entrada) }
        if (r is Resultado.Exito) dao.guardar(r.datos.aEntidad())
        return r
    }

    suspend fun eliminar(id: Long): Resultado<Unit> {
        val r = llamarApi(json) { servicio.eliminar(id).exigirExito() }
        if (r is Resultado.Exito) dao.eliminar(id)
        return r
    }

    suspend fun comprasMsi(tarjetaId: Long): Resultado<List<CompraMsi>> =
        cache.obtener("msi-$tarjetaId", ListSerializer(CompraMsi.serializer())) { servicio.comprasMsi(tarjetaId) }

    suspend fun registrarMsi(entrada: CompraMsiEntrada): Resultado<CompraMsi> =
        llamarApi(json) { servicio.crearMsi(entrada) }

    suspend fun eliminarMsi(id: Long): Resultado<Unit> = llamarApi(json) { servicio.eliminarMsi(id).exigirExito() }
}
