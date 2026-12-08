package mx.gpcore.ikamoney.tarjetas.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.deudas.entities.Deuda
import mx.gpcore.ikamoney.deudas.repositories.DeudaRepository
import mx.gpcore.ikamoney.tarjetas.entities.Tarjeta
import mx.gpcore.ikamoney.tarjetas.repositories.TarjetaRepository

data class TarjetasUiState(
    val tarjetas: List<Tarjeta> = emptyList(),
    val deudas: List<Deuda> = emptyList(),
    val cargando: Boolean = true,
    /** El último refresco falló por falta de red: lo que se ve es la copia de Room. */
    val sinConexion: Boolean = false,
    val fallo: Resultado.Fallo? = null,
) {
    val deudaTotal: Double get() = tarjetas.sumOf { it.saldoActual } + deudas.sumOf { it.saldoActual }
    val limiteTotal: Double get() = tarjetas.filter { it.activa }.sumOf { it.limiteCredito }
    val usoTotal: Double get() = if (limiteTotal <= 0) 0.0 else tarjetas.filter { it.activa }.sumOf { it.saldoActual } / limiteTotal * 100
}

/** "Tarjetas y deudas": observa Room y refresca contra la API al abrir y al jalar hacia abajo. */
class TarjetasViewModel(
    private val tarjetas: TarjetaRepository,
    private val deudas: DeudaRepository,
) : ViewModel() {
    private val red = MutableStateFlow(Triple(true, false, null as Resultado.Fallo?))

    val estado: StateFlow<TarjetasUiState> = combine(tarjetas.observar(), deudas.observar(), red) { ts, ds, (cargando, sinRed, fallo) ->
        TarjetasUiState(ts, ds, cargando, sinRed, fallo)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TarjetasUiState())

    init {
        refrescar()
    }

    fun refrescar() {
        red.update { Triple(true, it.second, null) }
        viewModelScope.launch {
            val rt = async { tarjetas.refrescar() }
            val rd = async { deudas.refrescar() }
            val fallos = listOf(rt.await(), rd.await()).filterIsInstance<Resultado.Fallo>()
            red.value = Triple(false, fallos.any { it.sinConexion }, fallos.firstOrNull { !it.sinConexion })
        }
    }
}
