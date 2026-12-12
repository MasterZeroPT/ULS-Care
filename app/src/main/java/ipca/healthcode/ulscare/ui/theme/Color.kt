package ipca.healthcode.ulscare.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Cores do mockup «Claro» (ULS-Care-Mockups/design/uls.css), com os valores
// da Proposta de Sistema (2.3): fundo #F7F7F7, texto #111214 e verde #0E6F59.
// Verde só na ação principal e no separador ativo. Laranja = falta fazer,
// vermelho = perigo, verde-folha = feito. No modo Criança a ação é azul.
@Immutable
data class UlsColors(
    val bg : Color,
    val surface : Color,
    val surface2 : Color,
    val ink : Color,
    val ink2 : Color,
    val ink3 : Color,
    val sep : Color,
    val fill : Color,
    val fill2 : Color,
    val well : Color,
    val accent : Color,
    val accentPress : Color,
    val accentTint : Color,
    val onAccent : Color,
    val orange : Color,
    val orangeTint : Color,
    val red : Color,
    val redTint : Color,
    val green : Color,
    val greenTint : Color,
    val blue : Color,
    val sun : Color,
    val glass : Color,
    val glassStrong : Color,
    val glassEdge : Color,
    val shadow : Color,
    val isDark : Boolean,
)

val LightColors = UlsColors(
    bg = Color(0xFFF7F7FA),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF7F8FA),
    ink = Color(0xFF1C1D22),
    ink2 = Color(0xFF7D7E83),
    ink3 = Color(0xFFB5B6BA),
    sep = Color(0xFFE7E7E9),
    fill = Color(0x14767680),
    fill2 = Color(0x26767680),
    well = Color(0xFFC5C5C9),
    accent = Color(0xFF0A7A64),
    accentPress = Color(0xFF08624F),
    accentTint = Color(0x1C0A7A64),
    onAccent = Color(0xFFFFFFFF),
    orange = Color(0xFFC25E00),
    orangeTint = Color(0x24C25E00),
    red = Color(0xFFD23B2C),
    redTint = Color(0x1AD23B2C),
    green = Color(0xFF1F9D55),
    greenTint = Color(0x211F9D55),
    blue = Color(0xFF5B86F2),
    sun = Color(0xFFF2B200),
    glass = Color(0x94FAFAFC),
    glassStrong = Color(0xCCFAFAFC),
    glassEdge = Color(0xF2FFFFFF),
    shadow = Color(0xFF101413),
    isDark = false,
)

val DarkColors = UlsColors(
    bg = Color(0xFF1E1F23),
    surface = Color(0xFF2C2E34),
    surface2 = Color(0xFF33353C),
    ink = Color(0xFFF4F5F7),
    ink2 = Color(0xFFA6A9B0),
    ink3 = Color(0xFF757982),
    sep = Color(0x12FFFFFF),
    fill = Color(0x24FFFFFF),
    fill2 = Color(0x2EFFFFFF),
    well = Color(0xFF17181B),
    accent = Color(0xFF26B08F),
    accentPress = Color(0xFF1E9478),
    accentTint = Color(0x2926B08F),
    onAccent = Color(0xFF07140F),
    orange = Color(0xFFFF9F43),
    orangeTint = Color(0x29FF9F43),
    red = Color(0xFFFF6B5E),
    redTint = Color(0x29FF6B5E),
    green = Color(0xFF3DD68C),
    greenTint = Color(0x293DD68C),
    blue = Color(0xFF5C9DFF),
    sun = Color(0xFFFFC933),
    glass = Color(0x8C3A3C43),
    glassStrong = Color(0xE63A3C43),
    glassEdge = Color(0x26FFFFFF),
    shadow = Color(0xFF000000),
    isDark = true,
)

// Sénior: contraste ≥ 7:1 no texto (Proposta 2.3).
fun UlsColors.forSenior() : UlsColors {
    if (isDark) return copy(ink2 = Color(0xFFC4C7CD), ink3 = Color(0xFFA9ADB4))
    return copy(
        ink = Color(0xFF0B0F0D),
        ink2 = Color(0xFF3F4945),
        ink3 = Color(0xFF4F5854),
        sep = Color(0x240B0F0D),
    )
}

// Criança: a mesma base, com azul na ação e amarelo nas estrelas.
fun UlsColors.forKids() : UlsColors {
    if (isDark) return copy(
        accent = Color(0xFF5B8DEF),
        accentPress = Color(0xFF4A78D6),
        accentTint = Color(0x295B8DEF),
        onAccent = Color(0xFFFFFFFF),
    )
    return copy(
        accent = Color(0xFF2563D9),
        accentPress = Color(0xFF1D4FB0),
        accentTint = Color(0x1A2563D9),
    )
}
