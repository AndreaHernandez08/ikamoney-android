package mx.gpcore.ikamoney

import kotlinx.serialization.builtins.ListSerializer
import mx.gpcore.ikamoney.auth.entities.RegistroEntrada
import mx.gpcore.ikamoney.auth.entities.SesionRespuesta
import mx.gpcore.ikamoney.core.network.JsonIka
import mx.gpcore.ikamoney.core.network.falloDeHttp
import mx.gpcore.ikamoney.movimientos.entities.MovimientoEntrada
import mx.gpcore.ikamoney.tarjetas.entities.Tarjeta
import mx.gpcore.ikamoney.tarjetas.entities.TarjetaEntrada
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** El backend habla snake_case; Kotlin, camelCase. Estas pruebas fijan el contrato con la API. */
class JsonApiTest {

    @Test fun leeTarjetaDelBackend() {
        val json = """[{"id":3,"nombre":"Oro","banco":"BBVA","ultimos_4":"1234","limite_credito":20000.0,
            "saldo_actual":5000.0,"credito_disponible":15000.0,"porcentaje_limite_usado":25.0,"dia_corte":10,
            "dia_pago":30,"tasa_anual":45.5,"activa":true,"proxima_fecha_corte":"2026-03-10",
            "proxima_fecha_pago":"2026-03-30","pagado_mes":0,"campo_nuevo":"se ignora"}]"""
        val t = JsonIka.decodeFromString(ListSerializer(Tarjeta.serializer()), json).single()
        assertEquals("1234", t.ultimos4)
        assertEquals(20000.0, t.limiteCredito, 0.0)
        assertEquals("2026-03-30", t.proximaFechaPago)
    }

    @Test fun mandaTarjetaEnSnakeCaseSinNulos() {
        val cuerpo = JsonIka.encodeToString(TarjetaEntrada.serializer(),
            TarjetaEntrada("Oro", "BBVA", null, 20000.0, 0.0, 10, 30, null))
        assertTrue(cuerpo.contains("\"limite_credito\":20000.0"))
        assertTrue(cuerpo.contains("\"dia_corte\":10"))
        assertFalse("los null no se mandan (el backend rechaza campos extra)", cuerpo.contains("ultimos_4"))
        assertFalse(cuerpo.contains("tasa_anual"))
    }

    @Test fun registroUsaAceptaTerminos() {
        val cuerpo = JsonIka.encodeToString(RegistroEntrada.serializer(), RegistroEntrada("Ana", "a@b.com", "Clave123", true))
        assertTrue(cuerpo.contains("\"acepta_terminos\":true"))
    }

    @Test fun gastoLlevaCategoriaYClase() {
        val cuerpo = JsonIka.encodeToString(MovimientoEntrada.serializer(),
            MovimientoEntrada(tipo = "gasto", concepto = "Renta", monto = 8000.0, fecha = "2026-03-01", categoriaId = 1, clase = "fijo"))
        assertTrue(cuerpo.contains("\"categoria_id\":1"))
        // "unico" es el valor por defecto en los dos lados: no se manda y el backend asume "unico".
        assertFalse(cuerpo.contains("frecuencia"))
    }

    @Test fun leeSesionConToken() {
        val s = JsonIka.decodeFromString(SesionRespuesta.serializer(),
            """{"access_token":"abc","token_type":"bearer","expira_en":86400,"usuario":{"id":1,"nombre":"Ana","correo":"a@b.com","moneda":"MXN"}}""")
        assertEquals("abc", s.accessToken)
        assertEquals(86400L, s.expiraEn)
    }

    @Test fun traduceErrorDelBackend() {
        val f = falloDeHttp(JsonIka, 422,
            """{"codigo":"DATOS_INVALIDOS","mensaje":"Revisa los datos.","campos":[{"campo":"limite_credito","mensaje":"Debe ser mayor o igual a 0."}]}""")
        assertEquals("DATOS_INVALIDOS", f.codigo)
        assertEquals("Debe ser mayor o igual a 0.", f.campos["limite_credito"])
        assertEquals(422, f.status)
    }

    @Test fun errorSinCuerpoNoTruena() {
        val f = falloDeHttp(JsonIka, 502, "<html>Bad gateway</html>")
        assertEquals(null, f.mensaje)
        assertEquals(502, f.status)
    }
}
