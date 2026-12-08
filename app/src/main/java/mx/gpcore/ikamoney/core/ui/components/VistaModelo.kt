package mx.gpcore.ikamoney.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import mx.gpcore.ikamoney.IkaMoneyApp
import mx.gpcore.ikamoney.core.di.AppContainer

/**
 * Crea (o recupera) el ViewModel de una pantalla pasándole sus dependencias desde el AppContainer.
 * Uso: `val vm = ikaViewModel { TarjetasViewModel(it.tarjetaRepository, it.deudaRepository) }`
 */
@Composable
inline fun <reified VM : ViewModel> ikaViewModel(
    clave: String? = null,
    crossinline crear: (AppContainer) -> VM,
): VM {
    val contenedor = (LocalContext.current.applicationContext as IkaMoneyApp).contenedor
    return viewModel(key = clave, factory = viewModelFactory { initializer { crear(contenedor) } })
}

@Composable
fun contenedorApp(): AppContainer = (LocalContext.current.applicationContext as IkaMoneyApp).contenedor
