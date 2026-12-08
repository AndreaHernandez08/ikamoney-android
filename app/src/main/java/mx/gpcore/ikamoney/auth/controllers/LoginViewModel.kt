package mx.gpcore.ikamoney.auth.controllers

import android.content.Context
import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.R
import mx.gpcore.ikamoney.auth.entities.ErrorCampo
import mx.gpcore.ikamoney.auth.entities.ValidacionAuth
import mx.gpcore.ikamoney.auth.repositories.AuthRepository
import mx.gpcore.ikamoney.auth.services.GoogleAuthService
import mx.gpcore.ikamoney.auth.services.ResultadoGoogle
import mx.gpcore.ikamoney.core.network.Resultado

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    val errorCorreo: ErrorCampo? = null,
    val errorContrasena: ErrorCampo? = null,
    val enviando: Boolean = false,
    val conGoogle: Boolean = false,
    val fallo: Resultado.Fallo? = null,
    @StringRes val avisoLocal: Int? = null,
)

/** Controller del inicio de sesión: valida, llama al repositorio y expone el estado a la vista. */
class LoginViewModel(
    private val repositorio: AuthRepository,
    private val google: GoogleAuthService,
) : ViewModel() {
    private val _estado = MutableStateFlow(LoginUiState())
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    fun cambiarCorreo(valor: String) = _estado.update { it.copy(correo = valor, errorCorreo = null, fallo = null) }
    fun cambiarContrasena(valor: String) = _estado.update { it.copy(contrasena = valor, errorContrasena = null, fallo = null) }

    fun entrar() {
        val s = _estado.value
        val errorCorreo = ValidacionAuth.correo(s.correo)
        val errorContrasena = if (s.contrasena.isEmpty()) ErrorCampo.OBLIGATORIO else null
        if (errorCorreo != null || errorContrasena != null) {
            _estado.update { it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena) }
            return
        }
        _estado.update { it.copy(enviando = true, fallo = null, avisoLocal = null) }
        viewModelScope.launch {
            val r = repositorio.iniciarSesion(s.correo, s.contrasena)
            // Con éxito no hay nada que hacer: la raíz ve la sesión nueva y abre la app.
            _estado.update { it.copy(enviando = false, fallo = r as? Resultado.Fallo) }
        }
    }

    /** [contextoActividad] es la Activity: Credential Manager necesita mostrar su hoja encima. */
    fun entrarConGoogle(contextoActividad: Context) {
        _estado.update { it.copy(conGoogle = true, fallo = null, avisoLocal = null) }
        viewModelScope.launch {
            when (val g = google.obtenerIdToken(contextoActividad)) {
                is ResultadoGoogle.Token -> {
                    val r = repositorio.iniciarConGoogle(g.idToken)
                    _estado.update { it.copy(conGoogle = false, fallo = r as? Resultado.Fallo) }
                }
                ResultadoGoogle.Cancelado -> _estado.update { it.copy(conGoogle = false) }
                ResultadoGoogle.NoConfigurado -> _estado.update { it.copy(conGoogle = false, avisoLocal = R.string.google_no_configurado) }
                ResultadoGoogle.SinCuentas -> _estado.update { it.copy(conGoogle = false, avisoLocal = R.string.google_sin_cuentas) }
                is ResultadoGoogle.Error -> _estado.update { it.copy(conGoogle = false, avisoLocal = R.string.google_error) }
            }
        }
    }
}
