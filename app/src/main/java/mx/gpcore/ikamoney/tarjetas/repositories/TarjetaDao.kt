package mx.gpcore.ikamoney.tarjetas.repositories

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import mx.gpcore.ikamoney.tarjetas.entities.TarjetaEntity

@Dao
interface TarjetaDao {
    @Query("SELECT * FROM tarjeta ORDER BY nombre")
    fun observar(): Flow<List<TarjetaEntity>>

    @Query("SELECT * FROM tarjeta ORDER BY nombre")
    suspend fun todas(): List<TarjetaEntity>

    @Query("SELECT * FROM tarjeta WHERE id = :id")
    suspend fun porId(id: Long): TarjetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(tarjeta: TarjetaEntity)

    @Query("DELETE FROM tarjeta WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM tarjeta")
    suspend fun vaciar()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodas(tarjetas: List<TarjetaEntity>)

    /** Lo que vino del servidor reemplaza la copia local completa (así desaparecen las borradas en otro lado). */
    @Transaction
    suspend fun reemplazar(tarjetas: List<TarjetaEntity>) {
        vaciar()
        guardarTodas(tarjetas)
    }
}
