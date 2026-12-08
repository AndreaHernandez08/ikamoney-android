package mx.gpcore.ikamoney.deudas.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.core.network.Resultado
import mx.gpcore.ikamoney.core.util.Formato
import mx.gpcore.ikamoney.deudas.entities.DeudaEntrada
import mx.gpcore.ikamoney.deudas.entities.TipoDeuda
import mx.gpcore.ikamoney.deudas.repositories.DeudaRepository
import mx.gpcore.ikamoney.core.util.ErrorForm

data class DeudaFormUiState(
    val cargando: Boolean = false,
    val nombre: String = "",
    val acreedor: String = "",
    val tipo: TipoDeuda = TipoDeuda.PRESTAMO_PERSONAL,
    val montoOriginal: String = "",
    val saldo: String = "",
    val tasa: String = "",
    val pagoMensual: String = "",
    val diaPago: String = "",
    val errores: Map<String, ErrorForm> = emptyMap(),
    val erroresServidor: Map<String, String> = emptyMap(),
    val guardando: Boolean = false,
    val terminado: Boolean = false,
    val fallo: Resultado.Fallo? = null,
)

class DeudaFormViewModel(
    private val deudaId: Long?,
    private val repositorio: DeudaRepository,
) : ViewModel() {
    private val _estado = MutableStateFlow(DeudaFormUiState(cargando = deudaId != null))
    val estado: StateFlow<DeudaFormUiState> = _estado.asStateFlow()
    val esEdicion = deudaId != null

    init {
        if (deudaId != null) viewModelScope.launch {
            when (val r = repositorio.detalle(deudaId)) {
                is Resultado.Exito -> with(r.datos) {
                    _estado.value = DeudaFormUiState(
                        nombre = nombre, acreedor = acreedor.orEmpty(), tipo = TipoDeuda.de(tipo),
                        montoOriginal = Formato.numeroEditable(montoOriginal), saldo = Formato.numeroEditable(saldoActual),
                        tasa = tasaAnual?.let { Formato.numeroEditable(it) }.orEmpty(), pagoMensual = pagoMensual?.let { Formato.numeroEditable(it) }.orEmpty(),
                        diaPago = diaPago?.toString().orEmpty(),
                    )
                }
                is Resultado.Fallo -> _estado.update { it.copy(cargando = false, fallo = r) }
            }
        }
    }

    fun cambiar(campo: String, valor: String) = _estado.update {
        val s = it.copy(errores = it.errores - campo, erroresServidor = it.erroresServidor - servidor(campo), fallo = null)
        when (campo) {
            "nombre" -> s.copy(nombre = valor.take(100))
            "acreedor" -> s.copy(acreedor = valor.take(100))
            "montoOriginal" -> s.copy(montoOriginal = valor)
            "saldo" -> s.copy(saldo = valor)
            "tasa" -> s.copy(tasa = valor)
            "pagoMensual" -> s.copy(pagoMensual = valor)
            else -> s.copy(diaPago = valor.filter(Char::isDigit).take(2))
        }
    }

    fun cambiarTipo(tipo: TipoDeuda) = _estado.update { it.copy(tipo = tipo) }

    fun guardar() {
        val s = _estado.value
        val original = Formato.leerMonto(s.montoOriginal)
        val saldo = Formato.leerMonto(s.saldo)
        val tasa = if (s.tasa.isBlank()) null else Formato.leerMonto(s.tasa)
        val pago = if (s.pagoMensual.isBlank()) null else Formato.leerMonto(s.pagoMensual)
        val dia = if (s.diaPago.isBlank()) null else s.diaPago.toIntOrNull()
        val errores = buildMap {
            if (s.nombre.isBlank()) put("nombre", ErrorForm.OBLIGATORIO)
            if (original == null || original <= 0) put("montoOriginal", ErrorForm.MAYOR_CERO)
            if (saldo == null || saldo < 0) put("saldo", ErrorForm.MONTO)
            if (s.tasa.isNotBlank() && (tasa == null || tasa < 0 || tasa > 999.99)) put("tasa", ErrorForm.TASA)
            if (s.pagoMensual.isNotBlank() && (pago == null || pago <= 0)) put("pagoMensual", ErrorForm.MAYOR_CERO)
            if (s.diaPago.isNotBlank() && (dia == null || dia !in 1..31)) put("diaPago", ErrorForm.DIA)
        }
        if (errores.isNotEmpty()) {
            _estado.update { it.copy(errores = errores) }
            return
        }
        val entrada = DeudaEntrada(
            nombre = s.nombre.trim(), acreedor = s.acreedor.trim().ifBlank { null }, tipo = s.tipo.clave,
            montoOriginal = original!!, saldoActual = saldo!!, tasaAnual = tasa, pagoMensual = pago, diaPago = dia,
        )
        _estado.update { it.copy(guardando = true, fallo = null) }
        viewModelScope.launch {
            when (val r = repositorio.guardar(deudaId, entrada)) {
                is Resultado.Exito -> _estado.update { it.copy(guardando = false, terminado = true) }
                is Resultado.Fallo -> _estado.update { it.copy(guardando = false, fallo = r, erroresServidor = r.campos) }
            }
        }
    }

    fun eliminar() {
        val id = deudaId ?: return
        _estado.update { it.copy(guardando = true, fallo = null) }
        viewModelScope.launch {
            when (val r = repositorio.eliminar(id)) {
                is Resultado.Exito -> _estado.update { it.copy(guardando = false, terminado = true) }
                is Resultado.Fallo -> _estado.update { it.copy(guardando = false, fallo = r) }
            }
        }
    }

    companion object {
        fun servidor(campo: String) = when (campo) {
            "montoOriginal" -> "monto_original"
            "saldo" -> "saldo_actual"
            "tasa" -> "tasa_anual"
            "pagoMensual" -> "pago_mensual"
            "diaPago" -> "dia_pago"
            else -> campo
        }
    }
}
