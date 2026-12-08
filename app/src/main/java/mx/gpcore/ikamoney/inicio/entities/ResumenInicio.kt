package mx.gpcore.ikamoney.inicio.entities

import mx.gpcore.ikamoney.alertas.entities.Alerta
import mx.gpcore.ikamoney.balance.entities.MesProyeccion
import mx.gpcore.ikamoney.score.entities.Score

/**
 * Lo que muestra Inicio, armado con datos de otras features (score, balance, tarjetas, alertas).
 * Inicio no tiene endpoint propio: junta lo que ya exponen los repositorios de cada feature.
 */
data class ResumenInicio(
    val score: Score?,
    val balanceMes: MesProyeccion?,
    val estadoBalance: String?,
    val avisos: List<Alerta>,
)

/** Un pago que viene (tarjeta o deuda) para la lista "Próximos pagos". */
data class ProximoPago(val nombre: String, val fecha: String, val monto: Double?, val esTarjeta: Boolean, val id: Long)
