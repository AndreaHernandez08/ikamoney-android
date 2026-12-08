package mx.gpcore.ikamoney.core.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.gpcore.ikamoney.core.session.EstadoSesion
import mx.gpcore.ikamoney.core.ui.components.Cargando
import mx.gpcore.ikamoney.core.ui.components.contenedorApp

/**
 * Raíz: decide entre las pantallas de acceso y la app según haya sesión (igual que RutaProtegida /
 * RutaPublica en la PWA). Si el token vence o el backend responde 401, el estado pasa a SinSesion y
 * se vuelve al login sin que ninguna pantalla tenga que hacer nada.
 */
@Composable
fun IkaMoneyRaiz() {
    val estado by contenedorApp().almacenSesion.estado.collectAsStateWithLifecycle(EstadoSesion.Cargando)
    when (val e = estado) {
        EstadoSesion.Cargando -> Cargando()
        EstadoSesion.SinSesion -> NavegacionAcceso()
        is EstadoSesion.Activa -> AppPrincipal(e.sesion)
    }
}

@Composable
private fun NavegacionAcceso() {
    // Temporal: las pantallas de acceso llegan con feature/auth-google.
    Text("Inicio de sesión en construcción", Modifier.padding(24.dp))
}
