package mx.gpcore.ikamoney.deudas.repositories

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.network.exigirExito
import mx.gpcore.ikamoney.core.network.llamarApi
import mx.gpcore.ikamoney.deudas.entities.Deuda
import mx.gpcore.ikamoney.deudas.entities.DeudaEntrada
import mx.gpcore.ikamoney.deudas.entities.aEntidad
import mx.gpcore.ikamoney.deudas.entities.aModelo
import mx.gpcore.ikamoney.deudas.services.DeudaService

/** Igual que TarjetaRepository: Room es lo que ven las pantallas, la API es la fuente de verdad. */
class DeudaRepository(
    private val servicio: DeudaService,
    private val dao: DeudaDao,
    private val json: Json,
) {
    fun observar(): Flow<List<Deuda>> = dao.observar().map { lista -> lista.map { it.aModelo() } }

    suspend fun refrescar(): Resultado<Unit> = when (val r = llamarApi(json) { servicio.listar() }) {
        is Resultado.Exito -> {
            dao.reemplazar(r.datos.map { it.aEntidad() })
            Resultado.Exito(Unit)
        }
        is Resultado.Fallo -> r
    }

    suspend fun detalle(id: Long): Resultado<Deuda> = when (val r = llamarApi(json) { servicio.detalle(id) }) {
        is Resultado.Exito -> {
            dao.guardar(r.datos.aEntidad())
            r
        }
        is Resultado.Fallo ->
            if (r.sinConexion) dao.porId(id)?.let { Resultado.Exito(it.aModelo(), desdeCache = true) } ?: r else r
    }

    suspend fun guardar(id: Long?, entrada: DeudaEntrada): Resultado<Deuda> {
        val r = llamarApi(json) { if (id == null) servicio.crear(entrada) else servicio.editar(id, entrada) }
        if (r is Resultado.Exito) dao.guardar(r.datos.aEntidad())
        return r
    }

    suspend fun eliminar(id: Long): Resultado<Unit> {
        val r = llamarApi(json) { servicio.eliminar(id).exigirExito() }
        if (r is Resultado.Exito) dao.eliminar(id)
        return r
    }
}
