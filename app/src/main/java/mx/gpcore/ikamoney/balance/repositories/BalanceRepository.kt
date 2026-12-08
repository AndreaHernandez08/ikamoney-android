package mx.gpcore.ikamoney.balance.repositories

import mx.gpcore.ikamoney.balance.entities.Proyeccion
import mx.gpcore.ikamoney.balance.services.BalanceService
import mx.gpcore.ikamoney.core.database.CacheJson
import mx.gpcore.ikamoney.core.network.Resultado

class BalanceRepository(private val servicio: BalanceService, private val cache: CacheJson) {
    suspend fun proyeccion(meses: Int = 6): Resultado<Proyeccion> =
        cache.obtener("proyeccion-$meses", Proyeccion.serializer()) { servicio.proyeccion(meses) }
}
