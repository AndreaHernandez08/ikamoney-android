package mx.gpcore.ikamoney.auth.views

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.auth.controllers.RecuperarViewModel
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.CampoTexto
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika

@Composable
fun RecuperarScreen(alVolver: () -> Unit) {
    val vm = ikaViewModel { RecuperarViewModel(it.authRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()

    MarcoAcceso(stringResource(R.string.recuperar_titulo), stringResource(R.string.recuperar_subtitulo)) {
        if (s.mensajeEnviado != null) {
            Text(s.mensajeEnviado!!, color = Ika.Sano)
        } else {
            CampoTexto(s.correo, vm::cambiarCorreo, stringResource(R.string.campo_correo),
                error = textoErrorCampo(s.error), teclado = KeyboardType.Email, imeAction = ImeAction.Done)
            s.fallo?.let { AlertaFormulario(textoFallo(it)) }
            Button(onClick = vm::enviar, enabled = !s.enviando, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                if (s.enviando) CircularProgressIndicator(Modifier.size(20.dp), color = Ika.Crema, strokeWidth = 2.dp)
                else Text(stringResource(R.string.enviar_enlace))
            }
        }
        TextButton(onClick = alVolver, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.volver_login)) }
    }
}
