package mx.gpcore.ikamoney.tarjetas.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.tarjetas.entities.CompraMsi
import mx.gpcore.ikamoney.tarjetas.entities.Tarjeta
import mx.gpcore.ikamoney.tarjetas.repositories.TarjetaRepository

data class TarjetaDetalleUiState(
    val cargando: Boolean = true,
    val tarjeta: Tarjeta? = null,
    val msi: List<CompraMsi> = emptyList(),
    val desdeCache: Boolean = false,
    val fallo: Resultado.Fallo? = null,
    val eliminando: Boolean = false,
    val eliminada: Boolean = false,
)

class TarjetaDetalleViewModel(
    private val tarjetaId: Long,
    private val repositorio: TarjetaRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(TarjetaDetalleUiState())
    val estado: StateFlow<TarjetaDetalleUiState> = _estado.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.update { it.copy(cargando = true, fallo = null) }
        viewModelScope.launch {
            val rt = async { repositorio.detalle(tarjetaId) }
            val rm = async { repositorio.comprasMsi(tarjetaId) }
            val t = rt.await()
            val m = rm.await()
            _estado.update {
                it.copy(
                    cargando = false,
                    tarjeta = (t as? Resultado.Exito)?.datos ?: it.tarjeta,
                    msi = (m as? Resultado.Exito)?.datos ?: it.msi,
                    desdeCache = (t as? Resultado.Exito)?.desdeCache == true,
                    fallo = t as? Resultado.Fallo,
                )
            }
        }
    }

    fun eliminar() {
        _estado.update { it.copy(eliminando = true, fallo = null) }
        viewModelScope.launch {
            when (val r = repositorio.eliminar(tarjetaId)) {
                is Resultado.Exito -> _estado.update { it.copy(eliminando = false, eliminada = true) }
                is Resultado.Fallo -> _estado.update { it.copy(eliminando = false, fallo = r) }
            }
        }
    }

    fun eliminarMsi(id: Long) {
        viewModelScope.launch {
            when (val r = repositorio.eliminarMsi(id)) {
                is Resultado.Exito -> cargar()   // el saldo de la tarjeta también cambia
                is Resultado.Fallo -> _estado.update { it.copy(fallo = r) }
            }
        }
    }
}
