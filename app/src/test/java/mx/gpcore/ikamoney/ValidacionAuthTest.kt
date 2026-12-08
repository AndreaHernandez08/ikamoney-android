package mx.gpcore.ikamoney

import mx.gpcore.ikamoney.auth.entities.ErrorCampo
import mx.gpcore.ikamoney.auth.entities.ValidacionAuth
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Mismas reglas que el backend (schemas/auth.py): si cambian allá, estas pruebas lo avisan. */
class ValidacionAuthTest {
    @Test fun correoValido() = assertNull(ValidacionAuth.correo("ana@correo.com"))
    @Test fun correoSinDominio() = assertEquals(ErrorCampo.CORREO_INVALIDO, ValidacionAuth.correo("ana@correo"))
    @Test fun correoVacio() = assertEquals(ErrorCampo.OBLIGATORIO, ValidacionAuth.correo("  "))

    @Test fun contrasenaCorta() = assertEquals(ErrorCampo.CONTRASENA_LARGO, ValidacionAuth.contrasenaNueva("abc12"))
    @Test fun contrasenaSinNumero() = assertEquals(ErrorCampo.CONTRASENA_LETRA_NUMERO, ValidacionAuth.contrasenaNueva("solamente"))
    @Test fun contrasenaConAcentos() = assertNull(ValidacionAuth.contrasenaNueva("Ñandú2026"))

    @Test fun nombreDeUnaLetra() = assertEquals(ErrorCampo.NOMBRE_CORTO, ValidacionAuth.nombre("A"))

    @Test fun requisitosSeMarcan() {
        val r = ValidacionAuth.requisitos("abc")
        assertEquals(false, r.largo)
        assertEquals(true, r.letra)
        assertEquals(false, r.numero)
    }
}
