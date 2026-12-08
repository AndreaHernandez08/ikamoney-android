package mx.gpcore.ikamoney.core.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.ui.graphics.vector.ImageVector
import mx.gpcore.ikamoney.R

object Rutas {
    // Acceso (sin sesión)
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"

    // Pestañas (barra inferior), igual que SECCIONES en la PWA
    const val INICIO = "inicio"
    const val BALANCE = "balance"
    const val PRIORIZADOR = "priorizador"
    const val SCORE = "score"

    // Mi dinero
    const val TARJETAS = "tarjetas"
    const val TARJETA_DETALLE = "tarjeta/{id}"
    const val TARJETA_FORM = "tarjeta-form?id={id}"
    const val DEUDA_FORM = "deuda-form?id={id}"
    const val MSI_FORM = "msi-form/{tarjetaId}"
    const val MOVIMIENTOS = "movimientos"
    const val MOVIMIENTO_FORM = "movimiento-form"

    // Otros
    const val ALERTAS = "alertas"
    const val ACTIVIDAD = "actividad"
    const val PERFIL = "perfil"

    fun tarjetaDetalle(id: Long) = "tarjeta/$id"
    fun tarjetaForm(id: Long? = null) = if (id == null) "tarjeta-form" else "tarjeta-form?id=$id"
    fun deudaForm(id: Long? = null) = if (id == null) "deuda-form" else "deuda-form?id=$id"
    fun msiForm(tarjetaId: Long) = "msi-form/$tarjetaId"

    /** Título de la barra superior según la ruta (patrón). */
    @StringRes
    fun titulo(ruta: String?): Int = when (ruta) {
        INICIO -> R.string.app_name
        BALANCE -> R.string.titulo_balance
        PRIORIZADOR -> R.string.titulo_priorizador
        SCORE -> R.string.titulo_score
        TARJETAS -> R.string.titulo_tarjetas
        TARJETA_DETALLE -> R.string.titulo_tarjeta_detalle
        TARJETA_FORM -> R.string.titulo_tarjeta_form
        DEUDA_FORM -> R.string.titulo_deuda_form
        MSI_FORM -> R.string.titulo_msi_form
        MOVIMIENTOS -> R.string.titulo_movimientos
        MOVIMIENTO_FORM -> R.string.titulo_movimiento_form
        ALERTAS -> R.string.titulo_alertas
        ACTIVIDAD -> R.string.titulo_actividad
        PERFIL -> R.string.titulo_perfil
        else -> R.string.app_name
    }
}

data class OpcionMenu(val ruta: String, @StringRes val texto: Int, val icono: ImageVector)

/** Las cuatro pestañas de la barra inferior. */
val PESTANAS = listOf(
    OpcionMenu(Rutas.INICIO, R.string.nav_inicio, Icons.Outlined.Home),
    OpcionMenu(Rutas.BALANCE, R.string.nav_balance, Icons.Outlined.Insights),
    OpcionMenu(Rutas.PRIORIZADOR, R.string.nav_deudas, Icons.AutoMirrored.Outlined.ReceiptLong),
    OpcionMenu(Rutas.SCORE, R.string.nav_score, Icons.Outlined.MonitorHeart),
)

/** Grupos del menú lateral (como GRUPOS en src/components/menu.ts). */
val GRUPOS_MENU: List<Pair<Int, List<OpcionMenu>>> = listOf(
    R.string.grupo_principal to PESTANAS,
    R.string.grupo_mi_dinero to listOf(
        OpcionMenu(Rutas.TARJETAS, R.string.nav_tarjetas, Icons.Outlined.CreditCard),
        OpcionMenu(Rutas.MOVIMIENTOS, R.string.nav_movimientos, Icons.Outlined.SwapVert),
    ),
    R.string.grupo_ajustes to listOf(
        OpcionMenu(Rutas.ALERTAS, R.string.nav_alertas, Icons.Outlined.Notifications),
        OpcionMenu(Rutas.ACTIVIDAD, R.string.nav_actividad, Icons.Outlined.History),
        OpcionMenu(Rutas.PERFIL, R.string.nav_perfil, Icons.Outlined.Person),
    ),
)
