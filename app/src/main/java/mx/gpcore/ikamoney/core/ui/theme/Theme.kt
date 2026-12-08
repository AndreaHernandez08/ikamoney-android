package mx.gpcore.ikamoney.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val colores = lightColorScheme(
    primary = Ika.Azul,
    onPrimary = Ika.Crema,
    primaryContainer = Ika.Arena,
    onPrimaryContainer = Ika.Azul,
    secondary = Ika.Verde,
    onSecondary = Ika.Crema,
    secondaryContainer = Ika.SanoFondo,
    onSecondaryContainer = Ika.VerdeTexto,
    tertiary = Ika.Dorado,
    onTertiary = Ika.Tinta,
    background = Ika.Arena,
    onBackground = Ika.Tinta,
    surface = Ika.Crema,
    onSurface = Ika.Tinta,
    surfaceVariant = Ika.Arena,
    onSurfaceVariant = Ika.GrisAzulado,
    surfaceContainer = Ika.Crema,
    surfaceContainerLow = Ika.Crema,
    surfaceContainerHigh = Ika.Arena,
    outline = Ika.ArenaOscura,
    outlineVariant = Ika.ArenaOscura,
    error = Ika.Critico,
    onError = Ika.Crema,
    errorContainer = Ika.CriticoFondo,
    onErrorContainer = Ika.Critico,
)

// Títulos con serif (Playfair Display en la web) y texto con sans (Source Sans 3 en la web).
private val tituloSerif = FontFamily.Serif
private val base = Typography()
private val tipografia = Typography(
    headlineLarge = TextStyle(fontFamily = tituloSerif, fontWeight = FontWeight.Bold, fontSize = 28.sp, color = Ika.Azul),
    headlineMedium = TextStyle(fontFamily = tituloSerif, fontWeight = FontWeight.Bold, fontSize = 24.sp),
    headlineSmall = TextStyle(fontFamily = tituloSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleLarge = TextStyle(fontFamily = tituloSerif, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
    bodyLarge = base.bodyLarge.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = base.bodyMedium.copy(fontSize = 15.sp, lineHeight = 22.sp),
    labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold),
)

private val formas = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(10.dp),   // --radio de la PWA
    large = RoundedCornerShape(14.dp),
)

@Composable
fun IkaMoneyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colores, typography = tipografia, shapes = formas, content = content)
}
