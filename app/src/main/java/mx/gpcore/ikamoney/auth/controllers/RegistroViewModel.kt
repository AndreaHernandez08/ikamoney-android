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

data class RegistroUiState(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmar: String = "",
    val aceptaTerminos: Boolean = false,
    val errores: Map<String, ErrorCampo> = emptyMap(),
    /** Errores por campo que devolvió el backend (ya traen su texto). */
    val erroresServidor: Map<String, String> = emptyMap(),
    val enviando: Boolean = false,
    val fallo: Resultado.Fallo? = null,
)

class RegistroViewModel(private val repositorio: AuthRepository) : ViewModel() {
    private val _estado = MutableStateFlow(RegistroUiState())
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    fun cambiar(campo: String, valor: String) = _estado.update {
        val limpio = it.copy(errores = it.errores - campo, erroresServidor = it.erroresServidor - campo, fallo = null)
        when (campo) {
            "nombre" -> limpio.copy(nombre = valor)
            "correo" -> limpio.copy(correo = valor)
            "contrasena" -> limpio.copy(contrasena = valor)
            else -> limpio.copy(confirmar = valor)
        }
    }

    fun cambiarTerminos(valor: Boolean) = _estado.update { it.copy(aceptaTerminos = valor, errores = it.errores - "acepta_terminos") }

    fun registrar() {
        val s = _estado.value
        val errores = buildMap {
            ValidacionAuth.nombre(s.nombre)?.let { put("nombre", it) }
            ValidacionAuth.correo(s.correo)?.let { put("correo", it) }
            ValidacionAuth.contrasenaNueva(s.contrasena)?.let { put("contrasena", it) }
            if (s.confirmar != s.contrasena) put("confirmar", ErrorCampo.NO_COINCIDEN)
            if (!s.aceptaTerminos) put("acepta_terminos", ErrorCampo.TERMINOS)
        }
        if (errores.isNotEmpty()) {
            _estado.update { it.copy(errores = errores) }
            return
        }
        _estado.update { it.copy(enviando = true, fallo = null) }
        viewModelScope.launch {
            val r = repositorio.registrar(s.nombre, s.correo, s.contrasena, s.aceptaTerminos)
            val fallo = r as? Resultado.Fallo
            _estado.update { it.copy(enviando = false, fallo = fallo, erroresServidor = fallo?.campos.orEmpty()) }
        }
    }
}
