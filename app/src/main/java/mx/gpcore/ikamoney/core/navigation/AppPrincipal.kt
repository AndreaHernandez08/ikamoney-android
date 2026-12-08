package mx.gpcore.ikamoney.core.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.actividad.views.ActividadScreen
import mx.gpcore.ikamoney.alertas.views.AlertasScreen
import mx.gpcore.ikamoney.balance.views.BalanceScreen
import mx.gpcore.ikamoney.core.session.Sesion
import mx.gpcore.ikamoney.core.ui.components.contenedorApp
import mx.gpcore.ikamoney.core.ui.theme.Ika
import mx.gpcore.ikamoney.deudas.views.DeudaFormScreen
import mx.gpcore.ikamoney.movimientos.views.MovimientoFormScreen
import mx.gpcore.ikamoney.movimientos.views.MovimientosScreen
import mx.gpcore.ikamoney.perfil.views.PerfilScreen
import mx.gpcore.ikamoney.priorizador.views.PriorizadorScreen
import mx.gpcore.ikamoney.score.views.ScoreScreen
import mx.gpcore.ikamoney.tarjetas.views.MsiFormScreen
import mx.gpcore.ikamoney.tarjetas.views.TarjetaDetalleScreen
import mx.gpcore.ikamoney.tarjetas.views.TarjetaFormScreen
import mx.gpcore.ikamoney.tarjetas.views.TarjetasScreen

private val RUTAS_PRINCIPALES = (PESTANAS + GRUPOS_MENU.flatMap { it.second }).map { it.ruta }.toSet()

/** Estructura de la app con sesión: menú lateral, barra superior con avisos y barra inferior de pestañas. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppPrincipal(sesion: Sesion) {
    val nav = rememberNavController()
    val entrada by nav.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route
    val cajon = rememberDrawerState(DrawerValue.Closed)
    val alcance = rememberCoroutineScope()
    val alertas = contenedorApp().alertaRepository
    val sinLeer by alertas.sinLeer.collectAsStateWithLifecycle()
    val esPrincipal = rutaActual in RUTAS_PRINCIPALES

    // El número de avisos sin leer se pide una vez al entrar.
    LaunchedEffect(sesion.usuarioId) { alertas.listar() }

    ModalNavigationDrawer(
        drawerState = cajon,
        gesturesEnabled = esPrincipal,
        drawerContent = {
            MenuLateral(sesion, rutaActual) { ruta ->
                alcance.launch { cajon.close() }
                irA(nav, ruta)
            }
        },
    ) {
        Scaffold(
            containerColor = Ika.Arena,
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(Rutas.titulo(rutaActual)), maxLines = 1) },
                    navigationIcon = {
                        if (esPrincipal) {
                            IconButton(onClick = { alcance.launch { cajon.open() } }) {
                                Icon(Icons.Filled.Menu, stringResource(R.string.abrir_menu))
                            }
                        } else {
                            IconButton(onClick = { nav.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.volver))
                            }
                        }
                    },
                    actions = {
                        IconButton(onClick = { irA(nav, Rutas.ALERTAS) }) {
                            BadgedBox(badge = { if (sinLeer > 0) Badge { Text("$sinLeer") } }) {
                                Icon(Icons.Outlined.Notifications, stringResource(R.string.nav_alertas))
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Ika.Azul,
                        titleContentColor = Ika.Crema,
                        navigationIconContentColor = Ika.Crema,
                        actionIconContentColor = Ika.Crema,
                    ),
                )
            },
            bottomBar = {
                if (rutaActual in PESTANAS.map { it.ruta }) {
                    NavigationBar(containerColor = Ika.Crema) {
                        PESTANAS.forEach { p ->
                            NavigationBarItem(
                                selected = rutaActual == p.ruta,
                                onClick = { irA(nav, p.ruta) },
                                icon = { Icon(p.icono, null) },
                                label = { Text(stringResource(p.texto)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Ika.Azul,
                                    selectedTextColor = Ika.Azul,
                                    indicatorColor = Ika.Arena,
                                    unselectedIconColor = Ika.GrisAzulado,
                                    unselectedTextColor = Ika.GrisAzulado,
                                ),
                            )
                        }
                    }
                }
            },
        ) { relleno ->
            NavHost(navController = nav, startDestination = Rutas.INICIO, modifier = Modifier.padding(relleno)) {
                composable(Rutas.INICIO) { EnConstruccion() }
                composable(Rutas.BALANCE) { BalanceScreen(alRegistrarMovimiento = { nav.navigate(Rutas.MOVIMIENTO_FORM) }) }
                composable(Rutas.PRIORIZADOR) { PriorizadorScreen(alAgregarDeuda = { nav.navigate(Rutas.TARJETAS) }) }
                composable(Rutas.SCORE) { ScoreScreen(alNavegar = { irA(nav, it) }) }

                composable(Rutas.TARJETAS) {
                    TarjetasScreen(
                        alAbrirTarjeta = { nav.navigate(Rutas.tarjetaDetalle(it)) },
                        alNuevaTarjeta = { nav.navigate(Rutas.tarjetaForm()) },
                        alNuevaDeuda = { nav.navigate(Rutas.deudaForm()) },
                        alEditarDeuda = { nav.navigate(Rutas.deudaForm(it)) },
                    )
                }
                composable(Rutas.TARJETA_DETALLE, arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
                    val id = e.arguments?.getLong("id") ?: 0L
                    TarjetaDetalleScreen(
                        tarjetaId = id,
                        alEditar = { nav.navigate(Rutas.tarjetaForm(id)) },
                        alAgregarMsi = { nav.navigate(Rutas.msiForm(id)) },
                        alEliminada = { nav.popBackStack() },
                    )
                }
                composable(Rutas.TARJETA_FORM, arguments = listOf(argOpcional("id"))) { e ->
                    TarjetaFormScreen(tarjetaId = e.arguments?.getLong("id")?.takeIf { it > 0 }, alGuardar = { nav.popBackStack() })
                }
                composable(Rutas.DEUDA_FORM, arguments = listOf(argOpcional("id"))) { e ->
                    DeudaFormScreen(deudaId = e.arguments?.getLong("id")?.takeIf { it > 0 }, alTerminar = { nav.popBackStack() })
                }
                composable(Rutas.MSI_FORM, arguments = listOf(navArgument("tarjetaId") { type = NavType.LongType })) { e ->
                    MsiFormScreen(tarjetaId = e.arguments?.getLong("tarjetaId") ?: 0L, alGuardar = { nav.popBackStack() })
                }
                composable(Rutas.MOVIMIENTOS) { MovimientosScreen(alNuevo = { nav.navigate(Rutas.MOVIMIENTO_FORM) }) }
                composable(Rutas.MOVIMIENTO_FORM) { MovimientoFormScreen(alGuardar = { nav.popBackStack() }) }

                composable(Rutas.ALERTAS) { AlertasScreen() }
                composable(Rutas.ACTIVIDAD) { ActividadScreen() }
                composable(Rutas.PERFIL) { PerfilScreen(sesion) }
            }
        }
    }
}

/** Temporal: pantalla de inicio mientras se integra feature/inicio. */
@Composable
private fun EnConstruccion() {
    Text(stringResource(R.string.app_name) + " · en construcción", Modifier.padding(24.dp), color = Ika.Azul)
}

private fun argOpcional(nombre: String) = navArgument(nombre) {
    type = NavType.LongType
    defaultValue = -1L
}

/** Navega a una sección principal sin apilar copias (como las pestañas de la PWA). */
private fun irA(nav: NavHostController, ruta: String) {
    nav.navigate(ruta) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun MenuLateral(sesion: Sesion, rutaActual: String?, alElegir: (String) -> Unit) {
    ModalDrawerSheet(drawerContainerColor = Ika.Crema) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(vertical = 12.dp)) {
            Row(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.logo_ikamoney), null, Modifier.size(40.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, color = Ika.Azul)
                    Text(sesion.correo, style = MaterialTheme.typography.bodySmall, color = Ika.GrisAzulado)
                }
            }
            HorizontalDivider(color = Ika.ArenaOscura)
            GRUPOS_MENU.forEach { (titulo, opciones) ->
                Text(stringResource(titulo).uppercase(), style = MaterialTheme.typography.labelSmall, color = Ika.GrisAzulado,
                    modifier = Modifier.padding(start = 28.dp, top = 16.dp, bottom = 4.dp))
                opciones.forEach { o ->
                    NavigationDrawerItem(
                        label = { Text(stringResource(o.texto)) },
                        icon = { Icon(o.icono, null) },
                        selected = rutaActual == o.ruta,
                        onClick = { alElegir(o.ruta) },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = Ika.Arena,
                            selectedTextColor = Ika.Azul,
                            selectedIconColor = Ika.Azul,
                        ),
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
        }
    }
}
