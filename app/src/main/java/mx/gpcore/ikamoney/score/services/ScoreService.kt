package mx.gpcore.ikamoney.score.services

import mx.gpcore.ikamoney.score.entities.HistorialScore
import mx.gpcore.ikamoney.score.entities.Score
import retrofit2.http.GET
import retrofit2.http.Query

interface ScoreService {
    @GET("api/v1/score")
    suspend fun score(): Score

    @GET("api/v1/score/historial")
    suspend fun historial(@Query("meses") meses: Int = 6): HistorialScore
}
