package mx.gpcore.ikamoney.priorizador.repositories

import mx.gpcore.ikamoney.core.database.CacheJson
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.priorizador.entities.Priorizador
import mx.gpcore.ikamoney.priorizador.services.PriorizadorService

class PriorizadorRepository(private val servicio: PriorizadorService, private val cache: CacheJson) {
    suspend fun obtener(extraMensual: Double = 0.0): Resultado<Priorizador> =
        cache.obtener("priorizador-${extraMensual.toLong()}", Priorizador.serializer()) {
            servicio.obtener(extraMensual)
        }
}
