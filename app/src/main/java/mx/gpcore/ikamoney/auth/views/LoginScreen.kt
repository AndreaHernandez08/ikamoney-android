package mx.gpcore.ikamoney.auth.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.auth.controllers.LoginViewModel
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.CampoContrasena
import mx.gpcore.ikamoney.core.ui.components.CampoTexto
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika

@Composable
fun LoginScreen(alRegistrarse: () -> Unit, alOlvidarContrasena: () -> Unit) {
    val vm = ikaViewModel { LoginViewModel(it.authRepository, it.googleAuth) }
    val s by vm.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val ocupado = s.enviando || s.conGoogle

    MarcoAcceso(stringResource(R.string.login_titulo), stringResource(R.string.login_subtitulo)) {
        CampoTexto(s.correo, vm::cambiarCorreo, stringResource(R.string.campo_correo),
            error = textoErrorCampo(s.errorCorreo), teclado = KeyboardType.Email)
        CampoContrasena(s.contrasena, vm::cambiarContrasena, stringResource(R.string.campo_contrasena),
            error = textoErrorCampo(s.errorContrasena), imeAction = ImeAction.Done)
        TextButton(onClick = alOlvidarContrasena, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.olvide_contrasena))
        }
        s.fallo?.let { AlertaFormulario(textoFallo(it)) }
        s.avisoLocal?.let { AlertaFormulario(stringResource(it)) }

        Button(onClick = vm::entrar, enabled = !ocupado, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            if (s.enviando) CircularProgressIndicator(Modifier.size(20.dp), color = Ika.Crema, strokeWidth = 2.dp)
            else Text(stringResource(R.string.entrar))
        }

        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            HorizontalDivider(Modifier.weight(1f), color = Ika.ArenaOscura)
            Text(stringResource(R.string.o), color = Ika.GrisAzulado, modifier = Modifier.padding(horizontal = 12.dp))
            HorizontalDivider(Modifier.weight(1f), color = Ika.ArenaOscura)
        }

        // Servicio de terceros: Google Identity (Credential Manager)
        OutlinedButton(
            onClick = { vm.entrarConGoogle(contexto) },
            enabled = !ocupado,
            border = BorderStroke(1.dp, Ika.ArenaOscura),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            if (s.conGoogle) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("G", fontWeight = FontWeight.Bold, color = Ika.Azul)
                Spacer(Modifier.width(10.dp))
                Text(stringResource(R.string.continuar_google), color = Ika.Tinta)
            }
        }
        Text(stringResource(R.string.google_aviso_terminos), color = Ika.GrisAzulado,
            style = androidx.compose.material3.MaterialTheme.typography.bodySmall)

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.sin_cuenta), color = Ika.GrisAzulado)
            TextButton(onClick = alRegistrarse) { Text(stringResource(R.string.crear_cuenta)) }
        }
    }
}
