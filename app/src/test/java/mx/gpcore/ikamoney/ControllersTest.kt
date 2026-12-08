package mx.gpcore.ikamoney

import mx.gpcore.ikamoney.movimientos.controllers.FiltroTipo
import mx.gpcore.ikamoney.movimientos.controllers.MovimientosViewModel
import mx.gpcore.ikamoney.movimientos.entities.Movimiento
import mx.gpcore.ikamoney.score.controllers.ScoreViewModel
import mx.gpcore.ikamoney.score.entities.FactorScore
import mx.gpcore.ikamoney.tarjetas.entities.NivelUso
import mx.gpcore.ikamoney.tarjetas.entities.Tarjeta
import mx.gpcore.ikamoney.tarjetas.entities.nivelUso
import org.junit.Assert.assertEquals
import org.junit.Test

class ControllersTest {
    private fun mov(id: String, tipo: String) = Movimiento(id, tipo, "x", 1.0, "unico", "2026-03-01")

    @Test fun filtraIngresos() {
        val lista = listOf(mov("ingreso-1", "ingreso"), mov("gasto-1", "gasto"), mov("gasto-2", "gasto"))
        assertEquals(1, MovimientosViewModel.filtrar(lista, FiltroTipo.INGRESOS).size)
        assertEquals(2, MovimientosViewModel.filtrar(lista, FiltroTipo.GASTOS).size)
        assertEquals(3, MovimientosViewModel.filtrar(lista, FiltroTipo.TODOS).size)
    }

    @Test fun factoresEnOrdenDeMejora() {
        val f = listOf("a", "b", "c").map { FactorScore(clave = it, nombre = it) }
        val orden = ScoreViewModel.ordenarParaMejorar(f, listOf("c", "a"))
        assertEquals(listOf("c", "a", "b"), orden.map { it.clave })
    }

    private fun tarjeta(uso: Double) = Tarjeta(1, "T", "B", null, 100.0, uso, 100 - uso, uso, 1, 1)

    @Test fun semaforoDeUso() {
        assertEquals(NivelUso.SANO, tarjeta(10.0).nivelUso())
        assertEquals(NivelUso.PRECAUCION, tarjeta(30.0).nivelUso())
        assertEquals(NivelUso.RIESGO, tarjeta(75.0).nivelUso())
        assertEquals(NivelUso.CRITICO, tarjeta(95.0).nivelUso())
    }
}
