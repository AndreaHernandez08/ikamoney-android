package mx.gpcore.ikamoney.movimientos.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.movimientos.entities.Categoria
import mx.gpcore.ikamoney.movimientos.entities.CuentaDinero
import mx.gpcore.ikamoney.movimientos.entities.Frecuencia
import mx.gpcore.ikamoney.movimientos.entities.MovimientoEntrada
import mx.gpcore.ikamoney.movimientos.repositories.MovimientoRepository
import mx.gpcore.ikamoney.core.util.ErrorForm

data class MovimientoFormUiState(
    val esGasto: Boolean = true,
    val concepto: String = "",
    val monto: String = "",
    val frecuencia: Frecuencia = Frecuencia.UNICO,
    val fecha: String = Formato.hoyIso(),
    val categoria: Categoria? = null,
    val esFijo: Boolean = false,
    val cuenta: CuentaDinero? = null,
    val categorias: List<Categoria> = emptyList(),
    val cuentas: List<CuentaDinero> = emptyList(),
    val errores: Map<String, ErrorForm> = emptyMap(),
    val erroresServidor: Map<String, String> = emptyMap(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    /** El backend lo registró como compra con tarjeta (no como gasto del mes). */
    val comoCompraTarjeta: Boolean = false,
    val fallo: Resultado.Fallo? = null,
)

class MovimientoFormViewModel(private val repositorio: MovimientoRepository) : ViewModel() {
    private val _estado = MutableStateFlow(MovimientoFormUiState())
    val estado: StateFlow<MovimientoFormUiState> = _estado.asStateFlow()

    init {
        viewModelScope.launch {
            val cats = async { repositorio.categorias() }
            val cuentas = async { repositorio.cuentas() }
            _estado.update {
                it.copy(
                    categorias = (cats.await() as? Resultado.Exito)?.datos.orEmpty(),
                    cuentas = (cuentas.await() as? Resultado.Exito)?.datos.orEmpty(),
                )
            }
        }
    }

    fun cambiarTipo(esGasto: Boolean) = _estado.update { it.copy(esGasto = esGasto, errores = emptyMap()) }
    fun cambiarConcepto(v: String) = _estado.update { it.copy(concepto = v.take(120), errores = it.errores - "concepto") }
    fun cambiarMonto(v: String) = _estado.update { it.copy(monto = v, errores = it.errores - "monto") }
    fun cambiarFrecuencia(f: Frecuencia) = _estado.update { it.copy(frecuencia = f) }
    fun cambiarFecha(v: String) = _estado.update { it.copy(fecha = v) }
    fun cambiarCategoria(c: Categoria) = _estado.update { it.copy(categoria = c, errores = it.errores - "categoria") }
    fun cambiarFijo(v: Boolean) = _estado.update { it.copy(esFijo = v) }
    fun cambiarCuenta(c: CuentaDinero?) = _estado.update { it.copy(cuenta = c) }

    fun guardar() {
        val s = _estado.value
        val monto = Formato.leerMonto(s.monto)
        val errores = buildMap {
            if (s.concepto.isBlank()) put("concepto", ErrorForm.OBLIGATORIO)
            if (monto == null || monto <= 0) put("monto", ErrorForm.MAYOR_CERO)
            if (s.esGasto && s.categoria == null) put("categoria", ErrorForm.OBLIGATORIO)
        }
        if (errores.isNotEmpty()) {
            _estado.update { it.copy(errores = errores) }
            return
        }
        val entrada = MovimientoEntrada(
            tipo = if (s.esGasto) "gasto" else "ingreso",
            concepto = s.concepto.trim(),
            monto = monto!!,
            frecuencia = s.frecuencia.clave,
            fecha = s.fecha,
            categoriaId = if (s.esGasto) s.categoria?.id else null,
            clase = if (s.esGasto) (if (s.esFijo) "fijo" else "variable") else null,
            cuentaId = s.cuenta?.id,
        )
        _estado.update { it.copy(guardando = true, fallo = null) }
        viewModelScope.launch {
            when (val r = repositorio.registrar(entrada)) {
                is Resultado.Exito -> _estado.update {
                    it.copy(guardando = false, guardado = true, comoCompraTarjeta = r.datos.registradoComo == "compra_tarjeta")
                }
                is Resultado.Fallo -> _estado.update { it.copy(guardando = false, fallo = r, erroresServidor = r.campos) }
            }
        }
    }
}
