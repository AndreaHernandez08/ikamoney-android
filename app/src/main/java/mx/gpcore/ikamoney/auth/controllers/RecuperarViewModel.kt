package mx.gpcore.ikamoney.auth.controllers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.auth.entities.ErrorCampo
import mx.gpcore.ikamoney.auth.entities.ValidacionAuth
import mx.gpcore.ikamoney.auth.repositories.AuthRepository
import mx.gpcore.ikamoney.core.network.Resultado

data class RecuperarUiState(
    val correo: String = "",
    val error: ErrorCampo? = null,
    val enviando: Boolean = false,
    val mensajeEnviado: String? = null,
    val fallo: Resultado.Fallo? = null,
)

class RecuperarViewModel(private val repositorio: AuthRepository) : ViewModel() {
    private val _estado = MutableStateFlow(RecuperarUiState())
    val estado: StateFlow<RecuperarUiState> = _estado.asStateFlow()

    fun cambiarCorreo(valor: String) = _estado.update { it.copy(correo = valor, error = null, fallo = null) }

    fun enviar() {
        val error = ValidacionAuth.correo(_estado.value.correo)
        if (error != null) {
            _estado.update { it.copy(error = error) }
            return
        }
        _estado.update { it.copy(enviando = true, fallo = null) }
        viewModelScope.launch {
            when (val r = repositorio.recuperarContrasena(_estado.value.correo)) {
                is Resultado.Exito -> _estado.update { it.copy(enviando = false, mensajeEnviado = r.datos) }
                is Resultado.Fallo -> _estado.update { it.copy(enviando = false, fallo = r) }
            }
        }
    }
}
