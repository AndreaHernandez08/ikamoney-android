package mx.gpcore.ikamoney

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import mx.gpcore.ikamoney.core.navigation.IkaMoneyRaiz
import mx.gpcore.ikamoney.core.ui.theme.IkaMoneyTheme

/**
 * Única actividad. Hereda de AppCompatActivity (que es un ComponentActivity) para que el cambio de idioma
 * dentro de la app (AppCompatDelegate.setApplicationLocales) recree la pantalla con el idioma nuevo.
 */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IkaMoneyTheme {
                IkaMoneyRaiz()
            }
        }
    }
}
