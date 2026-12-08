package mx.gpcore.ikamoney.alertas.repositories

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import mx.gpcore.ikamoney.alertas.entities.Alerta
import mx.gpcore.ikamoney.alertas.entities.AlertaLeer
import mx.gpcore.ikamoney.alertas.entities.Alertas
import mx.gpcore.ikamoney.alertas.services.AlertaService
import mx.gpcore.ikamoney.core.database.CacheJson
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.network.llamarApi

class AlertaRepository(
    private val servicio: AlertaService,
    private val cache: CacheJson,
    private val json: Json,
) {
    private val _sinLeer = MutableStateFlow(0)

    /** Número para la campana de la barra superior; se actualiza cada vez que se consultan los avisos. */
    val sinLeer: StateFlow<Int> = _sinLeer.asStateFlow()

    suspend fun listar(): Resultado<Alertas> {
        val r = cache.obtener("alertas", Alertas.serializer()) { servicio.listar() }
        if (r is Resultado.Exito) _sinLeer.value = r.datos.sinLeer
        return r
    }

    suspend fun marcar(id: Long, leida: Boolean): Resultado<Alerta> {
        val r = llamarApi(json) { servicio.marcar(id, AlertaLeer(leida)) }
        if (r is Resultado.Exito) _sinLeer.value = (_sinLeer.value + if (leida) -1 else 1).coerceAtLeast(0)
        return r
    }
}
