package mx.gpcore.ikamoney.auth.views

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.auth.controllers.RegistroViewModel
import mx.gpcore.ikamoney.auth.entities.ValidacionAuth
import mx.gpcore.ikamoney.core.ui.components.AlertaFormulario
import mx.gpcore.ikamoney.core.ui.components.CampoContrasena
import mx.gpcore.ikamoney.core.ui.components.CampoTexto
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.components.textoFallo
import mx.gpcore.ikamoney.core.ui.theme.Ika

@Composable
fun RegistroScreen(alIrALogin: () -> Unit) {
    val vm = ikaViewModel { RegistroViewModel(it.authRepository) }
    val s by vm.estado.collectAsStateWithLifecycle()

    MarcoAcceso(stringResource(R.string.registro_titulo), stringResource(R.string.registro_subtitulo)) {
        CampoTexto(s.nombre, { vm.cambiar("nombre", it) }, stringResource(R.string.campo_nombre),
            error = s.erroresServidor["nombre"] ?: textoErrorCampo(s.errores["nombre"]))
        CampoTexto(s.correo, { vm.cambiar("correo", it) }, stringResource(R.string.campo_correo),
            error = s.erroresServidor["correo"] ?: textoErrorCampo(s.errores["correo"]), teclado = KeyboardType.Email)
        CampoContrasena(s.contrasena, { vm.cambiar("contrasena", it) }, stringResource(R.string.campo_contrasena),
            error = s.erroresServidor["contrasena"] ?: textoErrorCampo(s.errores["contrasena"]), imeAction = ImeAction.Next)
        RequisitosContrasena(s.contrasena)
        CampoContrasena(s.confirmar, { vm.cambiar("confirmar", it) }, stringResource(R.string.campo_confirmar),
            error = textoErrorCampo(s.errores["confirmar"]))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = s.aceptaTerminos, onCheckedChange = vm::cambiarTerminos)
            Text(stringResource(R.string.acepto_terminos), style = MaterialTheme.typography.bodyMedium)
        }
        textoErrorCampo(s.errores["acepta_terminos"])?.let {
            Text(it, color = Ika.Critico, style = MaterialTheme.typography.bodySmall)
        }
        s.fallo?.takeIf { s.erroresServidor.isEmpty() }?.let { AlertaFormulario(textoFallo(it)) }

        Button(onClick = vm::registrar, enabled = !s.enviando, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            if (s.enviando) CircularProgressIndicator(Modifier.size(20.dp), color = Ika.Crema, strokeWidth = 2.dp)
            else Text(stringResource(R.string.crear_cuenta))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(R.string.ya_tienes_cuenta), color = Ika.GrisAzulado)
            TextButton(onClick = alIrALogin) { Text(stringResource(R.string.entrar)) }
        }
    }
}

/** Lista de requisitos que se marcan conforme se escribe (PasswordRequirements de la PWA). */
@Composable
private fun RequisitosContrasena(contrasena: String) {
    val r = ValidacionAuth.requisitos(contrasena)
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Requisito(r.largo, stringResource(R.string.req_largo))
        Requisito(r.letra, stringResource(R.string.req_letra))
        Requisito(r.numero, stringResource(R.string.req_numero))
    }
}

@Composable
private fun Requisito(cumple: Boolean, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(if (cumple) Icons.Filled.CheckCircle else Icons.Outlined.Circle, null,
            tint = if (cumple) Ika.Sano else Ika.GrisAzulado, modifier = Modifier.size(16.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall, color = if (cumple) Ika.Sano else Ika.GrisAzulado)
    }
}
