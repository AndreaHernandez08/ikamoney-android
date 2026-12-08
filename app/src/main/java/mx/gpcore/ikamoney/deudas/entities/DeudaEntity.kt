package mx.gpcore.ikamoney.deudas.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Copia local (Room) de cada deuda para verlas sin conexión. */
@Entity(tableName = "deuda")
data class DeudaEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val acreedor: String?,
    val tipo: String,
    val montoOriginal: Double,
    val saldoActual: Double,
    val tasaAnual: Double?,
    val pagoMensual: Double?,
    val diaPago: Int?,
    val fechaInicio: String?,
    val estatus: String,
    val proximaFechaPago: String?,
    val pagadoMes: Double,
)

fun Deuda.aEntidad() = DeudaEntity(id, nombre, acreedor, tipo, montoOriginal, saldoActual, tasaAnual, pagoMensual,
    diaPago, fechaInicio, estatus, proximaFechaPago, pagadoMes)

fun DeudaEntity.aModelo() = Deuda(id, nombre, acreedor, tipo, montoOriginal, saldoActual, tasaAnual, pagoMensual,
    diaPago, fechaInicio, estatus, proximaFechaPago, pagadoMes)
