package mx.gpcore.ikamoney.core.database

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query

/**
 * Última respuesta buena de una pantalla (score, balance, priorizador, movimientos del mes, alertas…),
 * guardada como JSON. Si no hay conexión, la pantalla se muestra con esto y un aviso de "datos guardados".
 */
@Entity(tableName = "respuesta_cache")
data class RespuestaCacheEntity(
    @PrimaryKey val clave: String,
    val json: String,
    val actualizadoEn: Long,
)

@Dao
interface RespuestaCacheDao {
    @Query("SELECT * FROM respuesta_cache WHERE clave = :clave")
    suspend fun obtener(clave: String): RespuestaCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(entidad: RespuestaCacheEntity)
}
