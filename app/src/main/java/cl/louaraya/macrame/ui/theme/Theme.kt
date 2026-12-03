package cl.louaraya.macrame.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// Esquema de colores Diurno — Identidad Artesanal Lou Araya
private val LightColorScheme = lightColorScheme(
    primary = VerdeBosque,
    onPrimary = TextoSobreOscuro,
    primaryContainer = VerdeContenedor,
    onPrimaryContainer = VerdeSobreContenedor,
    secondary = Terracota,
    onSecondary = TextoSobreOscuro,
    secondaryContainer = TerracotaContenedor,
    onSecondaryContainer = TerracotaSobreContenedor,
    tertiary = BeigeAcento,
    onTertiary = TextoSobreBeige,
    background = CremaFondo,
    onBackground = TextoPrincipal,
    surface = CremaSuperficie,
    onSurface = TextoPrincipal,
    surfaceVariant = CremaSuperficieVariante,
    onSurfaceVariant = TextoSecundario,
    outline = BordeSuave,
    outlineVariant = BordeFuerte,
    error = ErrorArtesanal,
    onError = TextoSobreOscuro,
    errorContainer = ErrorContenedor,
    onErrorContainer = ErrorArtesanal
)

// Esquema de colores Nocturno — Cálido y Orgánico
private val DarkColorScheme = darkColorScheme(
    primary = VerdeBosqueDark,
    onPrimary = VerdeBosqueOscuro,
    primaryContainer = VerdeBosqueDarkContainer,
    onPrimaryContainer = VerdeContenedor,
    secondary = TerracotaDark,
    onSecondary = TerracotaOscuro,
    secondaryContainer = TerracotaDarkContainer,
    onSecondaryContainer = TerracotaContenedor,
    tertiary = BeigeAcento,
    onTertiary = TextoSobreBeige,
    background = FondoOscuro,
    onBackground = TextoOscuroPrincipal,
    surface = SuperficieOscura,
    onSurface = TextoOscuroPrincipal,
    surfaceVariant = SuperficieVarianteOscura,
    onSurfaceVariant = TextoOscuroSecundario,
    outline = BordeOscuro,
    outlineVariant = BordeFuerte,
    error = ErrorArtesanal,
    onError = TextoSobreOscuro,
    errorContainer = ErrorContenedor,
    onErrorContainer = ErrorArtesanal
)

@Composable
fun LouArayaMacrameTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Mantenemos dynamicColor en false por defecto para preservar rigurosamente
    // la identidad artesanal premium de Lou Araya Macramé en todas las versiones de Android
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
