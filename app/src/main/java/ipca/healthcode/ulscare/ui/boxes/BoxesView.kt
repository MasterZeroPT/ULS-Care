package ipca.healthcode.ulscare.ui.boxes

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ocr.ScanMode
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.GlassIconButton
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.MedBoxArt
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.ScreenHeader
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SegmentedBar
import ipca.healthcode.ulscare.ui.components.SettingsIcon
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.glass
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.components.staggerItem
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.SquircleShape
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun BoxesView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onMedicationDetail : (String) -> Unit,
    onAddMedication : () -> Unit,
    onScanCamera : (ScanMode) -> Unit = {},
    onStock : () -> Unit,
    onDuplicateCheck : () -> Unit,
) {
    val viewModel : BoxesViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    BoxesContent(
        uiState = uiState,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
        onMedicationDetail = onMedicationDetail,
        onAddMedication = onAddMedication,
        onScanCamera = onScanCamera,
        onStock = onStock,
        onDuplicateCheck = onDuplicateCheck,
    )
}

@Composable
fun BoxesContent(
    uiState : BoxesViewState,
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onMedicationDetail : (String) -> Unit = {},
    onAddMedication : () -> Unit = {},
    onScanCamera : (ScanMode) -> Unit = {},
    onStock : () -> Unit = {},
    onDuplicateCheck : () -> Unit = {},
) {
    val colors = Uls.colors
    var menuOpen by remember { mutableStateOf(false) }
    var photoSheetOpen by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

    Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.bg)
                .profileWash()
                .verticalScroll(scrollState)
        ) {
            ScreenHeader(
                eyebrow = "",
                subtitle = "",
                initials = settings.initials,
                onSearch = onSearch,
                onProfile = onProfile,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Uls.metrics.screenPadding)
                    .padding(top = 8.dp, bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Medicamentos",
                        style = Uls.type.largeTitle,
                        color = colors.ink,
                        modifier = Modifier.semantics { heading() }
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "${uiState.active.size} na lista · conferidos por si",
                        style = Uls.type.sub,
                        color = colors.ink2
                    )
                }
            Box {
                GlassIconButton(
                    icon = R.drawable.ph_dots_three_bold,
                    contentDescription = "Mais opções das caixas",
                    onClick = { menuOpen = true },
                    size = 44.dp
                )
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = colors.surface
                ) {
                    DropdownMenuItem(
                        text = { Text("Adicionar caixa", style = Uls.type.body, color = colors.ink) },
                        leadingIcon = { Icon(painterResource(R.drawable.ph_plus_bold), contentDescription = null, tint = colors.ink, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            menuOpen = false
                            onAddMedication()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Comparar caixa nova", style = Uls.type.body, color = colors.ink) },
                        leadingIcon = { Icon(painterResource(R.drawable.ph_shield_check_fill), contentDescription = null, tint = colors.ink, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            menuOpen = false
                            onDuplicateCheck()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Quanto tenho em casa", style = Uls.type.body, color = colors.ink) },
                        leadingIcon = { Icon(painterResource(R.drawable.ph_package_fill), contentDescription = null, tint = colors.ink, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            menuOpen = false
                            onStock()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Fotografar nova caixa", style = Uls.type.body, color = colors.ink) },
                        leadingIcon = { Icon(painterResource(R.drawable.ph_camera_fill), contentDescription = null, tint = colors.ink, modifier = Modifier.size(18.dp)) },
                        onClick = {
                            menuOpen = false
                            onScanCamera(ScanMode.BOX)
                        }
                    )
                }
            }
        }

        Column(Modifier.padding(horizontal = Uls.metrics.screenPadding)) {
            if (uiState.isLoading) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.fillMaxWidth().height(92.dp).clip(UlsShapes.card).background(colors.fill))
                    Box(Modifier.fillMaxWidth().height(92.dp).clip(UlsShapes.card).background(colors.fill))
                }
            } else if (uiState.totalCount == 0) {
                EmptyState(
                    icon = R.drawable.ph_package_fill,
                    title = "A sua lista está vazia",
                    text = "Medicamentos, suplementos e chás que toma. Ficam só neste telemóvel.",
                    showGhostBox = true,
                    ctaLabel = "Adicionar caixa",
                    onCta = onAddMedication,
                )
            } else {
                if (uiState.active.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.active.forEachIndexed { index, med ->
                            MedicationCard(
                                med = med,
                                onClick = { onMedicationDetail(med.id) },
                                modifier = Modifier.staggerItem(index)
                            )
                        }
                    }
                }

                if (uiState.suspended.isNotEmpty()) {
                    SectionHeader("Suspensos")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.suspended.forEach { med ->
                            MedicationCard(med = med, onClick = { onMedicationDetail(med.id) })
                        }
                    }
                }

                if (uiState.finished.isNotEmpty()) {
                    SectionHeader("Terminados")
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        uiState.finished.forEach { med ->
                            MedicationCard(med = med, onClick = { onMedicationDetail(med.id) })
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    "Os dias contam-se pelo que tem em casa.",
                    style = Uls.type.foot,
                    color = colors.ink3,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                PrimaryButton(
                    text = "Fotografar nova caixa",
                    icon = R.drawable.ph_camera_fill,
                    onClick = { photoSheetOpen = true }
                )
                Spacer(Modifier.height(8.dp))
                SecondaryButton(
                    text = "Mudaram a caixa? Comparar",
                    icon = R.drawable.ph_shield_check_fill,
                    onClick = onDuplicateCheck,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Spacer(Modifier.height(bottomPadding + 16.dp))
        }

        BackHandler(enabled = photoSheetOpen) { photoSheetOpen = false }
        AnimatedVisibility(
            visible = photoSheetOpen,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = if (Uls.metrics.glassBlur) 0.24f else 0.56f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { photoSheetOpen = false }
                    )
            )
        }
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            AnimatedVisibility(
                visible = photoSheetOpen,
                enter = slideInVertically { it / 2 } + fadeIn(),
                exit = slideOutVertically { it / 2 } + fadeOut(),
            ) {
                Column(
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(16.dp)
                        .fillMaxWidth()
                        .glass(UlsShapes.sheet, strong = true, corner = 30.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(18.dp)
                ) {
                    Text("Adicionar caixa", style = Uls.type.title, color = colors.ink)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Escolha como prefere registar o medicamento neste telemóvel.",
                        style = Uls.type.sub,
                        color = colors.ink2
                    )
                    Spacer(Modifier.height(14.dp))
                    GroupedList {
                        ListRow(
                            title = "Ler código da caixa",
                            subtitle = "DataMatrix ou código de barras EAN-13 (mais rápido)",
                            leading = { SettingsIcon(R.drawable.ph_barcode_bold, colors.accent) },
                            onClick = {
                                photoSheetOpen = false
                                onScanCamera(ScanMode.CODE)
                            }
                        )
                        RowDivider(startIndent = 62.dp)
                        ListRow(
                            title = "Fotografar caixa ou frasco",
                            subtitle = "Lê o nome e a dose na frente da embalagem",
                            leading = { SettingsIcon(R.drawable.ph_camera_fill, colors.settingsBlue) },
                            onClick = {
                                photoSheetOpen = false
                                onScanCamera(ScanMode.BOX)
                            }
                        )
                        RowDivider(startIndent = 62.dp)
                        ListRow(
                            title = "Fotografar receita",
                            subtitle = "Remove dados pessoais automaticamente no telemóvel",
                            leading = { SettingsIcon(R.drawable.ph_file_text_fill, colors.settingsOrange) },
                            onClick = {
                                photoSheetOpen = false
                                onScanCamera(ScanMode.PRESCRIPTION)
                            }
                        )
                        RowDivider(startIndent = 62.dp)
                        ListRow(
                            title = "Escrever à mão",
                            subtitle = "Preencher nome, dose e horários manualmente",
                            leading = { SettingsIcon(R.drawable.ph_pencil_simple_fill, colors.settingsTeal) },
                            onClick = {
                                photoSheetOpen = false
                                onAddMedication()
                            }
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    SecondaryButton(
                        text = "Fechar",
                        onClick = { photoSheetOpen = false },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicationCard(
    med : Medication,
    onClick : () -> Unit,
    modifier : Modifier = Modifier,
) {
    val colors = Uls.colors
    val days = med.daysRemaining()
    val boxColor = Color(med.colorHex)

    UlsCard(
        onClick = onClick,
        shape = SquircleShape(22.dp),
        contentPadding = 16.dp,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MedBoxArt(
                bandColor = boxColor,
                strength = med.strength,
                width = 50.dp,
                height = 58.dp
            )
            Column(Modifier.weight(1f)) {
                Text(
                    buildAnnotatedString {
                        append(med.activeIngredient.ifBlank { med.name })
                        if (med.strength.isNotBlank()) {
                            append(" ")
                            withStyle(SpanStyle(color = colors.ink2, fontWeight = FontWeight.Normal)) {
                                append(med.strength)
                            }
                        }
                    },
                    style = Uls.type.sub.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (med.purpose.isNotBlank() || med.status != MedicationStatus.ATIVO) {
                    Spacer(Modifier.height(3.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (med.status == MedicationStatus.ATIVO) boxColor else colors.ink3)
                        )
                        Text(
                            text = if (med.status == MedicationStatus.ATIVO) med.purpose else "${med.status.label} · ${med.purpose}".trim(' ', '·'),
                            style = Uls.type.sub,
                            color = colors.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(3.dp))
                Text(
                    med.dose,
                    style = Uls.type.foot,
                    color = colors.ink3,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    buildAnnotatedString {
                        if (days == null) {
                            append("—")
                        } else {
                            append("$days")
                            withStyle(SpanStyle(fontSize = 13.sp, color = colors.ink3)) {
                                append(" d")
                            }
                        }
                    },
                    style = Uls.type.title.copy(fontSize = 19.sp),
                    color = colors.ink
                )
                SegmentedBar(days = days, vertical = true)
            }
        }
    }
}

@UlsLightDarkPreview
@Composable
fun BoxesViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        BoxesContent(
            uiState = BoxesViewState(
                active = PreviewFixtures.medications,
                finished = listOf(PreviewFixtures.pausedMedication),
                totalCount = PreviewFixtures.medications.size + 1,
                isLoading = false,
            ),
            settings = PreviewFixtures.adultSettings,
            bottomPadding = 120.dp,
        )
    }
}
