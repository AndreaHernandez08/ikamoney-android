package mx.gpcore.ikamoney.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Base local (Room / SQLite) solo como caché para usar la app sin conexión. La fuente de verdad es la
 * API en la nube (MySQL). Al cerrar sesión se vacía completa: los datos de un usuario no quedan en el equipo.
 */
@Database(
    entities = [RespuestaCacheEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class IkaDatabase : RoomDatabase() {
    abstract fun cacheDao(): RespuestaCacheDao

    companion object {
        fun crear(context: Context): IkaDatabase =
            Room.databaseBuilder(context, IkaDatabase::class.java, "ikamoney.db")
                .fallbackToDestructiveMigration()   // es caché: si cambia el esquema, se vuelve a descargar
                .build()
    }
}
