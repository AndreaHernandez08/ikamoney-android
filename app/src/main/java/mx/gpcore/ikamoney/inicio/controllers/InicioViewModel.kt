package mx.gpcore.ikamoney.inicio.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.alertas.repositories.AlertaRepository
import mx.gpcore.ikamoney.balance.repositories.BalanceRepository
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.deudas.repositories.DeudaRepository
import mx.gpcore.ikamoney.inicio.entities.ProximoPago
import mx.gpcore.ikamoney.inicio.entities.ResumenInicio
import mx.gpcore.ikamoney.score.repositories.ScoreRepository
import mx.gpcore.ikamoney.tarjetas.repositories.TarjetaRepository

data class InicioUiState(
    val cargando: Boolean = true,
    val resumen: ResumenInicio? = null,
    val proximosPagos: List<ProximoPago> = emptyList(),
    val desdeCache: Boolean = false,
    val fallo: Resultado.Fallo? = null,
)

class InicioViewModel(
    private val score: ScoreRepository,
    private val balance: BalanceRepository,
    private val tarjetas: TarjetaRepository,
    private val deudas: DeudaRepository,
    private val alertas: AlertaRepository,
) : ViewModel() {

    private val carga = MutableStateFlow(InicioUiState())

    /** Las tarjetas y deudas salen de Room (se ven aunque no haya red); lo demás, de la última carga. */
    val estado: StateFlow<InicioUiState> = combine(carga, tarjetas.observar(), deudas.observar()) { c, ts, ds ->
        val pagos = ts.filter { it.activa && it.saldoActual > 0 }
            .map { ProximoPago(it.nombre, it.proximaFechaPago, null, true, it.id) } +
            ds.filter { it.saldoActual > 0 && it.proximaFechaPago != null }
                .map { ProximoPago(it.nombre, it.proximaFechaPago!!, it.pagoMensual, false, it.id) }
        c.copy(proximosPagos = pagos.sortedBy { it.fecha }.take(4))
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), InicioUiState())

    init {
        cargar()
    }

    fun cargar() {
        carga.value = carga.value.copy(cargando = true, fallo = null)
        viewModelScope.launch {
            // Todo en paralelo: la pantalla tarda lo que la llamada más lenta, no la suma.
            val rScore = async { score.score() }
            val rBalance = async { balance.proyeccion(6) }
            val rAlertas = async { alertas.listar() }
            val rTarjetas = async { tarjetas.refrescar() }
            val rDeudas = async { deudas.refrescar() }
            val resultados = listOf(rScore.await(), rBalance.await(), rAlertas.await(), rTarjetas.await(), rDeudas.await())

            val s = rScore.await() as? Resultado.Exito
            val b = rBalance.await() as? Resultado.Exito
            val a = rAlertas.await() as? Resultado.Exito
            val todoFallo = s == null && b == null && a == null
            carga.value = InicioUiState(
                cargando = false,
                resumen = if (todoFallo) null else ResumenInicio(
                    score = s?.datos,
                    balanceMes = b?.datos?.balanceMes,
                    estadoBalance = b?.datos?.estado,
                    avisos = a?.datos?.alertas.orEmpty().filter { !it.leida }.take(3),
                ),
                desdeCache = resultados.any { it is Resultado.Exito<*> && it.desdeCache },
                fallo = if (todoFallo) resultados.filterIsInstance<Resultado.Fallo>().firstOrNull() else null,
            )
        }
    }
}
