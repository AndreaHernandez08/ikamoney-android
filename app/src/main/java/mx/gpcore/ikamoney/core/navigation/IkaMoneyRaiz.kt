package mx.gpcore.ikamoney.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import mx.gpcore.ikamoney.auth.views.LoginScreen
import mx.gpcore.ikamoney.auth.views.RecuperarScreen
import mx.gpcore.ikamoney.auth.views.RegistroScreen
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
    val nav = rememberNavController()
    NavHost(navController = nav, startDestination = Rutas.LOGIN) {
        composable(Rutas.LOGIN) {
            LoginScreen(
                alRegistrarse = { nav.navigate(Rutas.REGISTRO) },
                alOlvidarContrasena = { nav.navigate(Rutas.RECUPERAR) },
            )
        }
        composable(Rutas.REGISTRO) { RegistroScreen(alIrALogin = { nav.popBackStack() }) }
        composable(Rutas.RECUPERAR) { RecuperarScreen(alVolver = { nav.popBackStack() }) }
    }
}
