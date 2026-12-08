package mx.gpcore.ikamoney.auth.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.auth.entities.ErrorCampo
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.theme.Ika

/** Marco de las pantallas de acceso (AuthLayout de la PWA): logo, título y tarjeta centrada. */
@Composable
fun MarcoAcceso(titulo: String, subtitulo: String, contenido: @Composable ColumnScope.() -> Unit) {
    Box(
        Modifier.fillMaxSize().statusBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(20.dp),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(Modifier.widthIn(max = 480.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Image(painterResource(R.drawable.logo_ikamoney), contentDescription = null, modifier = Modifier.size(84.dp).padding(top = 12.dp))
            Text(stringResource(R.string.app_name), style = MaterialTheme.typography.headlineLarge, modifier = Modifier.padding(top = 8.dp))
            Text(stringResource(R.string.lema), color = Ika.GrisAzulado, textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 20.dp))
            TarjetaContenido(relleno = androidx.compose.foundation.layout.PaddingValues(20.dp)) {
                Text(titulo, style = MaterialTheme.typography.headlineSmall, color = Ika.Azul)
                Text(subtitulo, color = Ika.GrisAzulado, modifier = Modifier.padding(bottom = 12.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = contenido)
            }
        }
    }
}

@Composable
fun textoErrorCampo(error: ErrorCampo?): String? = when (error) {
    null -> null
    ErrorCampo.OBLIGATORIO -> stringResource(R.string.campo_obligatorio)
    ErrorCampo.CORREO_INVALIDO -> stringResource(R.string.error_correo)
    ErrorCampo.NOMBRE_CORTO -> stringResource(R.string.error_nombre)
    ErrorCampo.CONTRASENA_LARGO -> stringResource(R.string.error_contrasena_largo)
    ErrorCampo.CONTRASENA_LETRA_NUMERO -> stringResource(R.string.error_contrasena_letra_numero)
    ErrorCampo.NO_COINCIDEN -> stringResource(R.string.error_no_coinciden)
    ErrorCampo.TERMINOS -> stringResource(R.string.error_terminos)
}
