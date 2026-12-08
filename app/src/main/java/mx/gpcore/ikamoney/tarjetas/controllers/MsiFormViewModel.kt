package mx.gpcore.ikamoney.tarjetas.controllers

import mx.gpcore.ikamoney.core.util.ErrorForm
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.tarjetas.entities.CompraMsiEntrada
import mx.gpcore.ikamoney.tarjetas.repositories.TarjetaRepository

data class MsiFormUiState(
    val descripcion: String = "",
    val monto: String = "",
    val mensualidades: Int = 12,
    val fecha: String = Formato.hoyIso(),
    val errores: Map<String, ErrorForm> = emptyMap(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val fallo: Resultado.Fallo? = null,
) {
    val mensualidad: Double? get() = Formato.leerMonto(monto)?.let { it / mensualidades }
}

class MsiFormViewModel(
    private val tarjetaId: Long,
    private val repositorio: TarjetaRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(MsiFormUiState())
    val estado: StateFlow<MsiFormUiState> = _estado.asStateFlow()

    fun cambiarDescripcion(v: String) = _estado.update { it.copy(descripcion = v.take(120), errores = it.errores - "descripcion") }
    fun cambiarMonto(v: String) = _estado.update { it.copy(monto = v, errores = it.errores - "monto") }
    fun cambiarMensualidades(n: Int) = _estado.update { it.copy(mensualidades = n) }
    fun cambiarFecha(v: String) = _estado.update { it.copy(fecha = v) }

    fun guardar() {
        val s = _estado.value
        val monto = Formato.leerMonto(s.monto)
        val errores = buildMap {
            if (s.descripcion.isBlank()) put("descripcion", ErrorForm.OBLIGATORIO)
            if (monto == null || monto <= 0) put("monto", ErrorForm.MAYOR_CERO)
            if (s.mensualidades !in 2..60) put("mensualidades", ErrorForm.MENSUALIDADES)
        }
        if (errores.isNotEmpty()) {
            _estado.update { it.copy(errores = errores) }
            return
        }
        _estado.update { it.copy(guardando = true, fallo = null) }
        viewModelScope.launch {
            val r = repositorio.registrarMsi(CompraMsiEntrada(tarjetaId, s.descripcion.trim(), monto!!, s.mensualidades, s.fecha))
            _estado.update {
                when (r) {
                    is Resultado.Exito -> it.copy(guardando = false, guardado = true)
                    is Resultado.Fallo -> it.copy(guardando = false, fallo = r)
                }
            }
        }
    }
}
