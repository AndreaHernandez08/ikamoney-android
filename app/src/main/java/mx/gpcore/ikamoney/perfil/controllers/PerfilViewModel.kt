package mx.gpcore.ikamoney.perfil.controllers

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import mx.gpcore.ikamoney.auth.repositories.AuthRepository

/** Idiomas que soporta la app (res/values = español, res/values-en = inglés). */
enum class Idioma(val etiqueta: String) { SISTEMA(""), ESPANOL("es"), INGLES("en") }

class PerfilViewModel(private val auth: AuthRepository) : ViewModel() {
    private val _cerrando = MutableStateFlow(false)
    val cerrando: StateFlow<Boolean> = _cerrando.asStateFlow()

    fun idiomaActual(): Idioma {
        val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        return when {
            tags.startsWith("es") -> Idioma.ESPANOL
            tags.startsWith("en") -> Idioma.INGLES
            else -> Idioma.SISTEMA
        }
    }

    /** Cambia el idioma solo de esta app; AppCompat recrea la pantalla y lo recuerda. */
    fun cambiarIdioma(idioma: Idioma) {
        val lista = if (idioma == Idioma.SISTEMA) LocaleListCompat.getEmptyLocaleList()
        else LocaleListCompat.forLanguageTags(idioma.etiqueta)
        AppCompatDelegate.setApplicationLocales(lista)
    }

    fun cerrarSesion() {
        _cerrando.value = true
        viewModelScope.launch { auth.cerrarSesion() }   // la raíz vuelve sola al login
    }
}
