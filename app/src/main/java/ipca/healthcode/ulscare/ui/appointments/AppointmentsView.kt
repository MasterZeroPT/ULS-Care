package ipca.healthcode.ulscare.ui.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.EmptyState
import ipca.healthcode.ulscare.ui.components.GlassIconButton
import ipca.healthcode.ulscare.ui.components.GroupedList
import ipca.healthcode.ulscare.ui.components.ListRow
import ipca.healthcode.ulscare.ui.components.PrimaryButton
import ipca.healthcode.ulscare.ui.components.RowDivider
import ipca.healthcode.ulscare.ui.components.ScreenHeader
import ipca.healthcode.ulscare.ui.components.SecondaryButton
import ipca.healthcode.ulscare.ui.components.SectionHeader
import ipca.healthcode.ulscare.ui.components.SectionHeaderWithLink
import ipca.healthcode.ulscare.ui.components.TextButtonLink
import ipca.healthcode.ulscare.ui.components.TrackDockScroll
import ipca.healthcode.ulscare.ui.components.UlsCard
import ipca.healthcode.ulscare.ui.components.profileWash
import ipca.healthcode.ulscare.ui.components.staggerItem
import ipca.healthcode.ulscare.ui.preview.PreviewFixtures
import ipca.healthcode.ulscare.ui.preview.UlsLightDarkPreview
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.theme.UlsShapes

@Composable
fun AppointmentsView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onAddEditAppointment : (String?) -> Unit,
    onPrepare : () -> Unit,
    onSummary : () -> Unit,
    onQuestions : () -> Unit,
    onSurgery : () -> Unit,
    onFalls : () -> Unit,
) {
    val viewModel : AppointmentsViewModel = hiltViewModel()
    val uiState by viewModel.uiState.collectAsState()

    AppointmentsContent(
        uiState = uiState,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
        onAddEditAppointment = onAddEditAppointment,
        onPrepare = onPrepare,
        onSummary = onSummary,
        onQuestions = onQuestions,
        onSurgery = onSurgery,
        onFalls = onFalls,
    )
}

@Composable
fun AppointmentsContent(
    uiState : AppointmentsViewState,
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit = {},
    onProfile : () -> Unit = {},
    onAddEditAppointment : (String?) -> Unit = {},
    onPrepare : () -> Unit = {},
    onSummary : () -> Unit = {},
    onQuestions : () -> Unit = {},
    onSurgery : () -> Unit = {},
    onFalls : () -> Unit = {},
) {
    val colors = Uls.colors
    val nextAppointment = uiState.appointments.firstOrNull()
    val otherAppointments = uiState.appointments.drop(1)
    val scrollState = rememberScrollState()
    TrackDockScroll(scrollState)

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
                    text = "Consultas",
                    style = Uls.type.largeTitle,
                    color = colors.ink,
                    modifier = Modifier.semantics { heading() }
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Escritas por si ou pelo cuidador",
                    style = Uls.type.sub,
                    color = colors.ink2
                )
            }
            GlassIconButton(
                icon = R.drawable.ph_plus_bold,
                contentDescription = "Adicionar consulta",
                onClick = { onAddEditAppointment(null) },
                size = 44.dp
            )
        }

        Column(Modifier.padding(horizontal = Uls.metrics.screenPadding)) {
            if (uiState.isLoading) {
                Box(Modifier.fillMaxWidth().height(140.dp).clip(UlsShapes.card).background(colors.fill))
            } else if (nextAppointment == null) {
                EmptyState(
                    icon = R.drawable.ph_calendar_dots_fill,
                    title = "Sem consultas marcadas",
                    text = "Escreva as datas e prepare as perguntas para o médico. A app não se liga ao SNS 24.",
                    ctaLabel = "Adicionar consulta",
                    onCta = { onAddEditAppointment(null) },
                )
            } else {
                NextAppointmentCard(
                    appointment = nextAppointment,
                    onEdit = { onAddEditAppointment(nextAppointment.id) }
                )

                Spacer(Modifier.height(14.dp))
                PrimaryButton(
                    text = "Preparar o que levar à consulta",
                    icon = R.drawable.ph_check_bold,
                    onClick = onPrepare
                )
                Spacer(Modifier.height(10.dp))
                SecondaryButton(
                    text = "Ver resumo de 1 página para mostrar",
                    icon = R.drawable.ph_printer_fill,
                    onClick = onSummary,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (otherAppointments.isNotEmpty()) {
                SectionHeaderWithLink(
                    title = "Outras consultas",
                    linkLabel = "Nova",
                    onLinkClick = { onAddEditAppointment(null) }
                )
                GroupedList {
                    otherAppointments.forEachIndexed { index, apt ->
                        if (index > 0) RowDivider(startIndent = 52.dp)
                        val whenLabel = listOf(apt.dateText, apt.timeText).filter { it.isNotBlank() }.joinToString(" · ")
                        val sub = listOf(whenLabel, apt.place).filter { it.isNotBlank() }.joinToString(" · ")
                        ListRow(
                            title = apt.title,
                            subtitle = sub.ifBlank { null },
                            leading = { AppointmentTileIcon(R.drawable.ph_calendar_dots_fill) },
                            onClick = { onAddEditAppointment(apt.id) }
                        )
                    }
                }
            }

            SectionHeader("Preparação e segurança")
            GroupedList {
                ListRow(
                    title = "Dúvidas para a consulta",
                    subtitle = "${uiState.pendingQuestionsCount} pendente(s) para perguntar",
                    leading = { AppointmentTileIcon(R.drawable.ph_chat_circle_text_fill) },
                    onClick = onQuestions
                )
                RowDivider(startIndent = 52.dp)
                ListRow(
                    title = "Cirurgia segura",
                    subtitle = "Antes da cirurgia (${uiState.preOpReadyCount}/4) e sinais de alarme",
                    leading = { AppointmentTileIcon(R.drawable.ph_first_aid_kit_fill) },
                    onClick = onSurgery
                )
                RowDivider(startIndent = 52.dp)
                ListRow(
                    title = "Depois da cirurgia",
                    subtitle = "Cuidados nos primeiros 7 dias e casa segura",
                    leading = { AppointmentTileIcon(R.drawable.ph_person_simple_walk_fill) },
                    onClick = onFalls
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Spacer(Modifier.height(bottomPadding))
    }
}

@Composable
private fun NextAppointmentCard(
    appointment : Appointment,
    onEdit : () -> Unit,
) {
    val colors = Uls.colors
    UlsCard(onClick = onEdit, contentPadding = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Próxima consulta agendada",
                style = Uls.type.headline,
                color = colors.ink,
                modifier = Modifier.weight(1f)
            )
            TextButtonLink(text = "Editar", onClick = onEdit)
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = appointment.title,
            style = Uls.type.bodyStrong,
            color = colors.ink
        )
        Spacer(Modifier.height(8.dp))
        val dateTime = listOf(appointment.dateText, appointment.timeText)
            .filter { it.isNotBlank() }
            .joinToString(" · ")
        if (dateTime.isNotBlank()) {
            AppointmentDetailLine(label = "Data", value = dateTime)
        }
        if (appointment.place.isNotBlank()) {
            AppointmentDetailLine(label = "Local", value = appointment.place)
        }
        if (appointment.contact.isNotBlank()) {
            AppointmentDetailLine(label = "Contacto da unidade", value = appointment.contact)
        }
        if (appointment.notes.isNotBlank()) {
            AppointmentDetailLine(label = "Notas", value = appointment.notes)
        }
    }
}

@Composable
private fun AppointmentDetailLine(label : String, value : String) {
    val colors = Uls.colors
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = colors.ink)) {
                append("$label: ")
            }
            append(value)
        },
        style = Uls.type.sub,
        color = colors.ink2,
        modifier = Modifier.padding(top = 3.dp)
    )
}

@Composable
private fun AppointmentTileIcon(icon : Int) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(UlsShapes.icon)
            .background(Uls.colors.accentTint),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Uls.colors.accent,
            modifier = Modifier.size(18.dp)
        )
    }
}

@UlsLightDarkPreview
@Composable
fun AppointmentsViewPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        AppointmentsContent(
            uiState = AppointmentsViewState(
                appointments = PreviewFixtures.appointments,
                pendingQuestionsCount = PreviewFixtures.questions.size,
                consultReadyCount = 2,
                preOpReadyCount = 3,
                isLoading = false,
            ),
            settings = PreviewFixtures.adultSettings,
            bottomPadding = 120.dp,
        )
    }
}
