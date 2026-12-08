package mx.gpcore.ikamoney.tarjetas.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Copia local (Room) de cada tarjeta para verlas sin conexión. */
@Entity(tableName = "tarjeta")
data class TarjetaEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val banco: String,
    val ultimos4: String?,
    val limiteCredito: Double,
    val saldoActual: Double,
    val creditoDisponible: Double,
    val porcentajeLimiteUsado: Double,
    val diaCorte: Int,
    val diaPago: Int,
    val tasaAnual: Double?,
    val activa: Boolean,
    val proximaFechaCorte: String,
    val proximaFechaPago: String,
    val pagadoMes: Double,
)

fun Tarjeta.aEntidad() = TarjetaEntity(id, nombre, banco, ultimos4, limiteCredito, saldoActual, creditoDisponible,
    porcentajeLimiteUsado, diaCorte, diaPago, tasaAnual, activa, proximaFechaCorte, proximaFechaPago, pagadoMes)

fun TarjetaEntity.aModelo() = Tarjeta(id, nombre, banco, ultimos4, limiteCredito, saldoActual, creditoDisponible,
    porcentajeLimiteUsado, diaCorte, diaPago, tasaAnual, activa, proximaFechaCorte, proximaFechaPago, pagadoMes)
