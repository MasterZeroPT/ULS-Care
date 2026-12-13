package ipca.healthcode.ulscare.ui.theme

import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.ThemeMode
import ipca.healthcode.ulscare.models.UserSettings

// Medidas que mudam com o perfil.
// Alvos de toque ≥ 48 dp; botões principais 56 dp e 64 dp no Sénior (Proposta 2.3).
@Immutable
data class UlsMetrics(
    val profile : Profile = Profile.ADULTO,
    val scale : Float = 1f,
    val controlHeight : Dp = 56.dp,
    val screenPadding : Dp = 16.dp,
    // escala de letra do próprio telemóvel (sem o Sénior nem «A+»)
    val baseFontScale : Float = 1f,
    // vidro com desfoque (Android 12+). Desliga-se com «Reduzir transparências».
    val glassBlur : Boolean = true,
    // movimento reduzido pelo sistema ou preferência visual de transparência
    val reduceMotion : Boolean = false,
)

val LocalUlsColors = staticCompositionLocalOf { LightColors }
val LocalUlsType = staticCompositionLocalOf { UlsType() }
val LocalUlsMetrics = staticCompositionLocalOf { UlsMetrics() }

object Uls {
    val colors : UlsColors
        @Composable @ReadOnlyComposable get() = LocalUlsColors.current
    val type : UlsType
        @Composable @ReadOnlyComposable get() = LocalUlsType.current
    val metrics : UlsMetrics
        @Composable @ReadOnlyComposable get() = LocalUlsMetrics.current
}

@Composable
fun ULSCareTheme(
    settings : UserSettings = UserSettings(),
    content : @Composable () -> Unit
) {
    val dark = when (settings.themeMode) {
        ThemeMode.SISTEMA -> isSystemInDarkTheme()
        ThemeMode.CLARO -> false
        ThemeMode.ESCURO -> true
    }
    val base = if (dark) DarkColors else LightColors
    val colors = when (settings.profile) {
        Profile.SENIOR -> base.forSenior()
        Profile.CRIANCA -> base.forKids()
        else -> base
    }
    val context = LocalContext.current
    val sysReduceMotion = remember(context) {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false)
    }
    val inspection = LocalInspectionMode.current
    val metrics = UlsMetrics(
        profile = settings.profile,
        scale = settings.textScale,
        controlHeight = if (settings.profile == Profile.SENIOR) 64.dp else 56.dp,
        screenPadding = 16.dp,
        baseFontScale = LocalDensity.current.fontScale,
        glassBlur = !settings.reduceTransparency && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
        // No Preview do Android Studio reduz movimento para anéis, mostrador e cartões aparecerem logo no estado final.
        reduceMotion = sysReduceMotion || settings.reduceTransparency || inspection,
    )

    val scheme = if (dark) {
        darkColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent,
            background = colors.bg, onBackground = colors.ink,
            surface = colors.surface, onSurface = colors.ink,
            onSurfaceVariant = colors.ink2, error = colors.red,
            outline = colors.sep,
        )
    } else {
        lightColorScheme(
            primary = colors.accent, onPrimary = colors.onAccent,
            background = colors.bg, onBackground = colors.ink,
            surface = colors.surface, onSurface = colors.ink,
            onSurfaceVariant = colors.ink2, error = colors.red,
            outline = colors.sep,
        )
    }

    // A letra cresce com o perfil e com «A+», em cima da escala do próprio telemóvel.
    val density = LocalDensity.current
    val scaled = Density(density.density, density.fontScale * settings.textScale)

    CompositionLocalProvider(
        LocalUlsColors provides colors,
        LocalUlsType provides UlsType(),
        LocalUlsMetrics provides metrics,
        LocalDensity provides scaled,
    ) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

// A doca e o cabeçalho têm o mesmo tamanho em todos os perfis, como no mockup:
// só o conteúdo do ecrã cresce no Sénior e com «A+».
@Composable
fun FixedTextSize(content : @Composable () -> Unit) {
    val density = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(density.density, Uls.metrics.baseFontScale), content = content)
}
