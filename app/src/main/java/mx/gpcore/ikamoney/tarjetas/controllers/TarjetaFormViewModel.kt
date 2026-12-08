package mx.gpcore.ikamoney.tarjetas.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.util.ErrorForm
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.tarjetas.entities.TarjetaEntrada
import mx.gpcore.ikamoney.tarjetas.repositories.TarjetaRepository

data class TarjetaFormUiState(
    val cargando: Boolean = false,
    val nombre: String = "",
    val banco: String = "",
    val ultimos4: String = "",
    val limite: String = "",
    val saldo: String = "",
    val diaCorte: String = "",
    val diaPago: String = "",
    val tasa: String = "",
    val errores: Map<String, ErrorForm> = emptyMap(),
    val erroresServidor: Map<String, String> = emptyMap(),
    val guardando: Boolean = false,
    val guardado: Boolean = false,
    val fallo: Resultado.Fallo? = null,
)

class TarjetaFormViewModel(
    private val tarjetaId: Long?,
    private val repositorio: TarjetaRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(TarjetaFormUiState(cargando = tarjetaId != null))
    val estado: StateFlow<TarjetaFormUiState> = _estado.asStateFlow()

    val esEdicion = tarjetaId != null

    init {
        if (tarjetaId != null) viewModelScope.launch {
            when (val r = repositorio.detalle(tarjetaId)) {
                is Resultado.Exito -> with(r.datos) {
                    _estado.value = TarjetaFormUiState(
                        nombre = nombre, banco = banco, ultimos4 = ultimos4.orEmpty(),
                        limite = Formato.numeroEditable(limiteCredito), saldo = Formato.numeroEditable(saldoActual),
                        diaCorte = "$diaCorte", diaPago = "$diaPago", tasa = tasaAnual?.let { Formato.numeroEditable(it) }.orEmpty(),
                    )
                }
                is Resultado.Fallo -> _estado.update { it.copy(cargando = false, fallo = r) }
            }
        }
    }

    fun cambiar(campo: String, valor: String) = _estado.update {
        val s = it.copy(errores = it.errores - campo, erroresServidor = it.erroresServidor - servidor(campo), fallo = null)
        when (campo) {
            "nombre" -> s.copy(nombre = valor.take(60))
            "banco" -> s.copy(banco = valor.take(60))
            "ultimos4" -> s.copy(ultimos4 = valor.filter(Char::isDigit).take(4))
            "limite" -> s.copy(limite = valor)
            "saldo" -> s.copy(saldo = valor)
            "diaCorte" -> s.copy(diaCorte = valor.filter(Char::isDigit).take(2))
            "diaPago" -> s.copy(diaPago = valor.filter(Char::isDigit).take(2))
            else -> s.copy(tasa = valor)
        }
    }

    fun guardar() {
        val s = _estado.value
        val limite = Formato.leerMonto(s.limite)
        val saldo = Formato.leerMonto(s.saldo.ifBlank { "0" })
        val corte = s.diaCorte.toIntOrNull()
        val pago = s.diaPago.toIntOrNull()
        val tasa = if (s.tasa.isBlank()) null else Formato.leerMonto(s.tasa)
        val errores = buildMap {
            if (s.nombre.isBlank()) put("nombre", ErrorForm.OBLIGATORIO)
            if (s.banco.isBlank()) put("banco", ErrorForm.OBLIGATORIO)
            if (s.ultimos4.isNotEmpty() && s.ultimos4.length != 4) put("ultimos4", ErrorForm.ULTIMOS4)
            if (limite == null || limite < 0) put("limite", ErrorForm.MONTO)
            if (saldo == null || saldo < 0) put("saldo", ErrorForm.MONTO)
            if (corte == null || corte !in 1..31) put("diaCorte", ErrorForm.DIA)
            if (pago == null || pago !in 1..31) put("diaPago", ErrorForm.DIA)
            if (s.tasa.isNotBlank() && (tasa == null || tasa < 0 || tasa > 999.99)) put("tasa", ErrorForm.TASA)
        }
        if (errores.isNotEmpty()) {
            _estado.update { it.copy(errores = errores) }
            return
        }
        val entrada = TarjetaEntrada(
            nombre = s.nombre.trim(), banco = s.banco.trim(), ultimos4 = s.ultimos4.ifBlank { null },
            limiteCredito = limite!!, saldoActual = saldo!!, diaCorte = corte!!, diaPago = pago!!, tasaAnual = tasa,
        )
        _estado.update { it.copy(guardando = true, fallo = null) }
        viewModelScope.launch {
            when (val r = repositorio.guardar(tarjetaId, entrada)) {
                is Resultado.Exito -> _estado.update { it.copy(guardando = false, guardado = true) }
                is Resultado.Fallo -> _estado.update { it.copy(guardando = false, fallo = r, erroresServidor = r.campos) }
            }
        }
    }

    companion object {
        /** Campo de la vista -> nombre del campo en el backend (para mostrar sus errores 422). */
        fun servidor(campo: String) = when (campo) {
            "ultimos4" -> "ultimos_4"
            "limite" -> "limite_credito"
            "saldo" -> "saldo_actual"
            "diaCorte" -> "dia_corte"
            "diaPago" -> "dia_pago"
            "tasa" -> "tasa_anual"
            else -> campo
        }
    }
}
