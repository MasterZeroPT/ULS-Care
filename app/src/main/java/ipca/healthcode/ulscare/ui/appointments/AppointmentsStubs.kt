package ipca.healthcode.ulscare.ui.appointments

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.home.TabView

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
    TabView(
        tab = Tab.APPOINTMENTS,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
    )
}

@Composable
fun AppointmentEditView(
    appointmentId : String?,
    onBack : () -> Unit,
) {
    FormScaffold(title = if (appointmentId == null) "Nova consulta" else "Editar consulta", onBack = onBack, isSheet = true) {}
}

@Composable
fun PrepareView(
    onBack : () -> Unit,
    onSummary : () -> Unit,
    onQuestions : () -> Unit,
) {
    FormScaffold(title = "Preparar a consulta", onBack = onBack) {}
}

@Composable
fun SummaryView(
    settings : UserSettings,
    onBack : () -> Unit,
) {
    FormScaffold(title = "Resumo para a consulta", onBack = onBack) {}
}

@Composable
fun QuestionsView(
    onBack : () -> Unit,
    onSummary : () -> Unit,
) {
    FormScaffold(title = "Dúvidas", onBack = onBack) {}
}

@Composable
fun SurgeryView(
    onBack : () -> Unit,
) {
    FormScaffold(title = "Cirurgia segura", onBack = onBack) {}
}

@Composable
fun FallsView(
    onBack : () -> Unit,
) {
    FormScaffold(title = "Depois da cirurgia", onBack = onBack) {}
}

@Composable
fun PlacesView(
    onBack : () -> Unit,
) {
    FormScaffold(title = "Lugares", onBack = onBack) {}
}
