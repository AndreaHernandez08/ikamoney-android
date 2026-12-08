package mx.gpcore.ikamoney.actividad.repositories

import mx.gpcore.ikamoney.actividad.entities.Actividad
import mx.gpcore.ikamoney.actividad.services.ActividadService
import mx.gpcore.ikamoney.core.database.CacheJson
import mx.gpcore.ikamoney.core.network.Resultado

class ActividadRepository(private val servicio: ActividadService, private val cache: CacheJson) {
    suspend fun listar(): Resultado<Actividad> =
        cache.obtener("actividad", Actividad.serializer()) { servicio.listar() }
}
