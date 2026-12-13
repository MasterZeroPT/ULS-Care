package ipca.healthcode.ulscare.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Cores do mockup «Claro» e «Escuro» (ULS-Care-Mockups/design/uls.css), com os valores
// da Proposta de Sistema (2.3): fundo #F7F7FA / #1E1F23, texto #1C1D22 e verde #0A7A64.
// Verde só na ação principal e no separador ativo. Laranja = falta fazer,
// vermelho = perigo, verde-folha = feito. No modo Criança a ação é azul.
@Immutable
data class UlsColors(
    val bg : Color,
    val surface : Color,
    val surface2 : Color,
    val cardTop : Color,
    val cardBottom : Color,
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
    val accentTint2 : Color,
    val onAccent : Color,
    val btnSecondaryBg : Color,
    val btnSecondaryHeroBg : Color,
    val btnSecondaryFg : Color,
    val orange : Color,
    val orangeTint : Color,
    val red : Color,
    val redTint : Color,
    val green : Color,
    val greenTint : Color,
    val cardAmber : Color,
    val ringGreenStart : Color,
    val ringGreenEnd : Color,
    val ringTealStart : Color,
    val ringTealEnd : Color,
    val ringAmberStart : Color,
    val ringAmberEnd : Color,
    val ringWell : Color,
    val ringPlateTop : Color,
    val ringPlateBottom : Color,
    val ringDiscTop : Color,
    val ringDiscBottom : Color,
    val dialTop : Color,
    val dialMid : Color,
    val dialBottom : Color,
    val dialBand : Color,
    val dialTickLit : Color,
    val dialTickWarn : Color,
    val dialTickWarnMuted : Color,
    val dialTickMajor : Color,
    val dialTickMinor : Color,
    val dialMarkerFill : Color,
    val dialMarkerRing : Color,
    val dockHint : Color,
    val dockPillBg : Color,
    val mapBg : Color,
    val mapRoad : Color,
    val settingsGreen : Color,
    val settingsGray : Color,
    val settingsOrange : Color,
    val settingsBlue : Color,
    val settingsTeal : Color,
    val settingsRed : Color,
    val blue : Color,
    val sun : Color,
    val glass : Color,
    val glassStrong : Color,
    val glassEdge : Color,
    val shadow : Color,
    val isDark : Boolean,
)

// Cores fixas da ilustração vetorial da caixa de medicamento (MedBoxArt).
object UlsBoxArtColors {
    val boxTop = Color(0xFFFFFFFF)
    val boxBottom = Color(0xFFF1F5F3)
    val boxBorder = Color(0xFFD0DDD6)
    val dotHighlight = Color(0xD9FFFFFF)
    val labelTitle = Color(0xFFD3DFD8)
    val labelSubtitle = Color(0xFFE2EBE6)
    val barcode = Color(0xFF899F95)
}

// Paleta escura do visor da câmara local (mockups claro-cam-code / claro-cam-box / claro-cam-rx).
object UlsCameraColors {
    val backdrop = Color(0xFF000000)
    val codeBackdrop = Color(0xFF1A1814)
    val viewfinderFallback = Color(0xFF23221F)
    val scrim = Color(0xA6000000)
    val controlBg = Color(0x4DFFFFFF)
    val controlBgDark = Color(0x33FFFFFF)
    val controlBorder = Color(0x2EFFFFFF)
    val ink = Color(0xFFFFFFFF)
    val inkSub = Color(0xCCFFFFFF)
    val zoomPillBg = Color(0x73000000)
    val zoomSelectedBg = Color(0xFFFFFFFF)
    val zoomSelectedInk = Color(0xFF1C1D22)
}

// Paleta do ecrã de lembrete estilo chamada do perfil Sénior (mockup claro-senior-call).
object UlsCallColors {
    val backdrop = Color(0xFF121A16)
    val surface = Color(0xFF1E2622)
    val ring = Color(0x24FFFFFF)
    val ink = Color(0xFFFFFFFF)
    val inkSub = Color(0xBAFFFFFF)
    val snoozeBg = Color(0xFFF59E0B)
    val answerBg = Color(0xFF22C55E)
}

// Nome simples da cor da embalagem em português de Portugal para o perfil Sénior («caixa verde»).
fun boxColorLabelPt(colorHex : Long) : String = when (colorHex) {
    0xFF1A5F54L, 0xFF0A7A64L, 0xFF1F9D55L -> "caixa verde"
    0xFF9E6D38L -> "caixa castanha"
    0xFF2B6699L, 0xFF2563D9L -> "caixa azul"
    0xFFD97706L, 0xFFC25E00L -> "caixa laranja"
    0xFFD23B2CL -> "caixa vermelha"
    else -> "caixa de medicação"
}

val LightColors = UlsColors(
    bg = Color(0xFFF7F7FA),
    surface = Color(0xFFFFFFFF),
    surface2 = Color(0xFFF7F8FA),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFFFFFFF),
    ink = Color(0xFF1C1D22),
    ink2 = Color(0xFF7D7E83),
    ink3 = Color(0xFFB5B6BA),
    sep = Color(0xFFE7E7E9),
    fill = Color(0x14767680),
    fill2 = Color(0x26767680),
    well = Color(0xFFE6E8EB),
    accent = Color(0xFF0A7A64),
    accentPress = Color(0xFF08624F),
    accentTint = Color(0x1C0A7A64),
    accentTint2 = Color(0x2E0A7A64),
    onAccent = Color(0xFFFFFFFF),
    btnSecondaryBg = Color(0xFFEFEFF1),
    btnSecondaryHeroBg = Color(0xFFF0F0F2),
    btnSecondaryFg = Color(0xFF1C1D22),
    orange = Color(0xFFC25E00),
    orangeTint = Color(0x24C25E00),
    red = Color(0xFFD23B2C),
    redTint = Color(0x1AD23B2C),
    green = Color(0xFF1F9D55),
    greenTint = Color(0x211F9D55),
    cardAmber = Color(0xFFFFF6EA),
    ringGreenStart = Color(0xFF34C759),
    ringGreenEnd = Color(0xFF1F9D55),
    ringTealStart = Color(0xFF5AD6D8),
    ringTealEnd = Color(0xFF1E9FB4),
    ringAmberStart = Color(0xFFFFAD4D),
    ringAmberEnd = Color(0xFFF08A24),
    ringWell = Color(0xFFE2E3E3),
    ringPlateTop = Color(0xFFFFFFFF),
    ringPlateBottom = Color(0xFFFFFFFF),
    ringDiscTop = Color(0xFFFFFFFF),
    ringDiscBottom = Color(0xFFFFFFFF),
    dialTop = Color(0xFFFFFFFF),
    dialMid = Color(0xFFF3F4F6),
    dialBottom = Color(0xFFE9EAED),
    dialBand = Color(0xFFDADBDF),
    dialTickLit = Color(0xFF1C1D22),
    dialTickWarn = Color(0xFFF08A24),
    dialTickWarnMuted = Color(0xFFF6C58F),
    dialTickMajor = Color(0xFFA9AAAF),
    dialTickMinor = Color(0xFFD3D4D8),
    dialMarkerFill = Color(0xFFFFFFFF),
    dialMarkerRing = Color(0xFFF08A24),
    dockHint = Color(0xFF8A8B90),
    dockPillBg = Color(0x2476768C),
    mapBg = Color(0xFFEFECE4),
    mapRoad = Color(0xFFFFFFFF),
    settingsGreen = Color(0xFF34C46A),
    settingsGray = Color(0xFF8E8E93),
    settingsOrange = Color(0xFFFF8A3D),
    settingsBlue = Color(0xFF3F7CF4),
    settingsTeal = Color(0xFF2FB8A0),
    settingsRed = Color(0xFFEF4444),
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
    cardTop = Color(0xFF31333A),
    cardBottom = Color(0xFF2B2D33),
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
    accentTint2 = Color(0x3D26B08F),
    onAccent = Color(0xFF07140F),
    btnSecondaryBg = Color(0x2926B08F),
    btnSecondaryHeroBg = Color(0x2926B08F),
    btnSecondaryFg = Color(0xFF26B08F),
    orange = Color(0xFFFF9F43),
    orangeTint = Color(0x29FF9F43),
    red = Color(0xFFFF6B5E),
    redTint = Color(0x29FF6B5E),
    green = Color(0xFF3DD68C),
    greenTint = Color(0x293DD68C),
    cardAmber = Color(0xFF3A3228),
    ringGreenStart = Color(0xFF34C759),
    ringGreenEnd = Color(0xFF1F9D55),
    ringTealStart = Color(0xFF5AD6D8),
    ringTealEnd = Color(0xFF1E9FB4),
    ringAmberStart = Color(0xFFFFAD4D),
    ringAmberEnd = Color(0xFFF08A24),
    ringWell = Color(0xFF17181B),
    ringPlateTop = Color(0xFF33353C),
    ringPlateBottom = Color(0xFF2A2C31),
    ringDiscTop = Color(0xFF3A3C44),
    ringDiscBottom = Color(0xFF2F3137),
    dialTop = Color(0xFF2B2D33),
    dialMid = Color(0xFF18191D),
    dialBottom = Color(0xFF111215),
    dialBand = Color(0xFF000000),
    dialTickLit = Color(0xFFF2F2F4),
    dialTickWarn = Color(0xFFF59A3C),
    dialTickWarnMuted = Color(0xFF6A4A2A),
    dialTickMajor = Color(0xFF6B6D75),
    dialTickMinor = Color(0xFF3A3C43),
    dialMarkerFill = Color(0xFF1C1D22),
    dialMarkerRing = Color(0xFFF59A3C),
    dockHint = Color(0xFFA6A9B0),
    dockPillBg = Color(0x1FFFFFFF),
    mapBg = Color(0xFF33353C),
    mapRoad = Color(0xFF2C2E34),
    settingsGreen = Color(0xFF34C46A),
    settingsGray = Color(0xFF8E8E93),
    settingsOrange = Color(0xFFFF8A3D),
    settingsBlue = Color(0xFF3F7CF4),
    settingsTeal = Color(0xFF2FB8A0),
    settingsRed = Color(0xFFEF4444),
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
        btnSecondaryFg = Color(0xFF0B0F0D),
    )
}

// Criança: a mesma base, com azul na ação e amarelo nas estrelas.
fun UlsColors.forKids() : UlsColors {
    if (isDark) return copy(
        accent = Color(0xFF5B8DEF),
        accentPress = Color(0xFF4A78D6),
        accentTint = Color(0x295B8DEF),
        accentTint2 = Color(0x3D5B8DEF),
        btnSecondaryBg = Color(0x295B8DEF),
        btnSecondaryHeroBg = Color(0x295B8DEF),
        btnSecondaryFg = Color(0xFF5B8DEF),
        onAccent = Color(0xFFFFFFFF),
    )
    return copy(
        accent = Color(0xFF2563D9),
        accentPress = Color(0xFF1D4FB0),
        accentTint = Color(0x1A2563D9),
        accentTint2 = Color(0x2B2563D9),
    )
}
