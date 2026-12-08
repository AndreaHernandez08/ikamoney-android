package mx.gpcore.ikamoney.deudas.repositories

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow
import mx.gpcore.ikamoney.deudas.entities.DeudaEntity

@Dao
interface DeudaDao {
    @Query("SELECT * FROM deuda ORDER BY nombre")
    fun observar(): Flow<List<DeudaEntity>>

    @Query("SELECT * FROM deuda WHERE id = :id")
    suspend fun porId(id: Long): DeudaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(deuda: DeudaEntity)

    @Query("DELETE FROM deuda WHERE id = :id")
    suspend fun eliminar(id: Long)

    @Query("DELETE FROM deuda")
    suspend fun vaciar()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodas(deudas: List<DeudaEntity>)

    @Transaction
    suspend fun reemplazar(deudas: List<DeudaEntity>) {
        vaciar()
        guardarTodas(deudas)
    }
}
