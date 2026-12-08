package mx.gpcore.ikamoney.score.repositories

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import mx.gpcore.ikamoney.core.database.CacheJson
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.score.entities.DetalleScore
import mx.gpcore.ikamoney.score.entities.Score
import mx.gpcore.ikamoney.score.services.ScoreService

class ScoreRepository(private val servicio: ScoreService, private val cache: CacheJson) {

    suspend fun score(): Resultado<Score> = cache.obtener("score", Score.serializer()) { servicio.score() }

    /** Score y los últimos 6 meses, pedidos en paralelo. */
    suspend fun detalle(): Resultado<DetalleScore> =
        cache.obtener("score-detalle", DetalleScore.serializer()) {
            coroutineScope {
                val score = async { servicio.score() }
                val historial = async { servicio.historial(6) }
                DetalleScore(score.await(), historial.await())
            }
        }
}
