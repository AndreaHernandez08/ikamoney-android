package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.util.ErrorForm

@Composable
fun textoErrorForm(e: ErrorForm?): String? = when (e) {
    null -> null
    ErrorForm.OBLIGATORIO -> stringResource(R.string.campo_obligatorio)
    ErrorForm.MONTO -> stringResource(R.string.error_monto)
    ErrorForm.MAYOR_CERO -> stringResource(R.string.error_mayor_cero)
    ErrorForm.DIA -> stringResource(R.string.error_dia)
    ErrorForm.ULTIMOS4 -> stringResource(R.string.error_ultimos4)
    ErrorForm.TASA -> stringResource(R.string.error_tasa)
    ErrorForm.MENSUALIDADES -> stringResource(R.string.error_mensualidades)
}
