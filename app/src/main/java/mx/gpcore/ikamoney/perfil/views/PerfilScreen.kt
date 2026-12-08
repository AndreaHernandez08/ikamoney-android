package mx.gpcore.ikamoney.perfil.views

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.gpcore.ikamoney.BuildConfig
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.core.session.Sesion
import mx.gpcore.ikamoney.core.ui.components.DialogoConfirmar
import mx.gpcore.ikamoney.core.ui.components.Etiqueta
import mx.gpcore.ikamoney.core.ui.components.FilaDato
import mx.gpcore.ikamoney.core.ui.components.TarjetaContenido
import mx.gpcore.ikamoney.core.ui.components.ikaViewModel
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.perfil.controllers.Idioma
import mx.gpcore.ikamoney.perfil.controllers.PerfilViewModel

@Composable
fun PerfilScreen(sesion: Sesion) {
    val vm = ikaViewModel { PerfilViewModel(it.authRepository) }
    val cerrando by vm.cerrando.collectAsStateWithLifecycle()
    var idioma by remember { mutableStateOf(vm.idiomaActual()) }
    var confirmar by remember { mutableStateOf(false) }
    val contexto = LocalContext.current

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TarjetaContenido {
            Text(sesion.nombre, style = MaterialTheme.typography.headlineSmall, color = Ika.Azul)
            Text(sesion.correo, color = Ika.GrisAzulado)
        }

        TarjetaContenido {
            Etiqueta(stringResource(R.string.idioma))
            Idioma.entries.forEach { opcion ->
                Row(
                    Modifier.fillMaxWidth().height(44.dp)
                        .selectable(selected = idioma == opcion, role = Role.RadioButton, onClick = {
                            idioma = opcion
                            vm.cambiarIdioma(opcion)
                        }),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    RadioButton(selected = idioma == opcion, onClick = null)
                    Text(
                        stringResource(when (opcion) {
                            Idioma.SISTEMA -> R.string.idioma_sistema
                            Idioma.ESPANOL -> R.string.idioma_espanol
                            Idioma.INGLES -> R.string.idioma_ingles
                        }),
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }

        TarjetaContenido {
            Etiqueta(stringResource(R.string.acerca_de))
            FilaDato(stringResource(R.string.version), BuildConfig.VERSION_NAME)
            FilaDato(stringResource(R.string.servidor), BuildConfig.API_URL.removePrefix("https://").removePrefix("http://").trimEnd('/'))
            TextButton(onClick = {
                contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(BuildConfig.API_URL + "docs")))
            }) { Text(stringResource(R.string.ver_documentacion_api)) }
        }

        OutlinedButton(onClick = { confirmar = true }, enabled = !cerrando, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.AutoMirrored.Outlined.Logout, null, tint = Ika.Critico)
            Text(stringResource(R.string.cerrar_sesion), color = Ika.Critico, modifier = Modifier.padding(start = 8.dp))
        }
    }

    if (confirmar) {
        DialogoConfirmar(
            titulo = stringResource(R.string.cerrar_sesion),
            mensaje = stringResource(R.string.cerrar_sesion_mensaje),
            textoConfirmar = stringResource(R.string.cerrar_sesion),
            alConfirmar = { confirmar = false; vm.cerrarSesion() },
            alCancelar = { confirmar = false },
        )
    }
}
