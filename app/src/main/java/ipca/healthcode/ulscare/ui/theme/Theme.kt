package ipca.healthcode.ulscare.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Sem cores dinâmicas: o contraste tem de ser previsível para pessoas com pouca visão.
private val LightColorScheme = lightColorScheme(
    primary = Teal900,
    onPrimary = Color.White,
    primaryContainer = Teal100,
    onPrimaryContainer = Teal900,
    secondary = Teal700,
    onSecondary = Color.White,
    background = Paper,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Teal100,
    onSurfaceVariant = Ink,
    error = Danger,
    errorContainer = DangerLight,
    tertiaryContainer = Warning
)

@Composable
fun ULSCareTheme(
    bigText : Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = appTypography(if (bigText) 1.3f else 1f),
        content = content
    )
}
