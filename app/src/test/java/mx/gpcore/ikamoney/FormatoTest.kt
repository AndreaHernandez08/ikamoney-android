package mx.gpcore.ikamoney

import mx.gpcore.ikamoney.core.util.Formato
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatoTest {
    @Test fun leeMontoConComasYSigno() = assertEquals(1250.5, Formato.leerMonto("$1,250.50")!!, 0.001)
    @Test fun montoVacioEsNull() = assertNull(Formato.leerMonto(""))
    @Test fun montoInvalidoEsNull() = assertNull(Formato.leerMonto("12a"))
    @Test fun numeroEditableSinDecimales() = assertEquals("1500", Formato.numeroEditable(1500.0))
    @Test fun numeroEditableConDecimales() = assertEquals("1500.50", Formato.numeroEditable(1500.5))
    @Test fun fechaInvalidaSeDevuelveIgual() = assertEquals("mañana", Formato.fecha("mañana"))
    @Test fun fechaVacia() = assertEquals("—", Formato.fecha(null))
}
