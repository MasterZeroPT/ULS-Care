package ipca.healthcode.ulscare.ui.today

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.home.TabView

@Composable
fun TodayView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onHistory : () -> Unit,
    onStock : () -> Unit,
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit,
    onAppointment : () -> Unit,
    onPlaces : () -> Unit,
    onGuide : (String) -> Unit,
) {
    TabView(
        tab = Tab.TODAY,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
    )
}

@Composable
fun HistoryView(
    onBack : () -> Unit,
    onNotTaken : (medicationId : String, date : String, time : String) -> Unit,
    onGuide : (String) -> Unit,
) {
    FormScaffold(title = "Registo", onBack = onBack) {}
}

@Composable
fun NotTakenView(
    medicationId : String,
    date : String,
    time : String,
    onBack : () -> Unit,
    onQuestions : () -> Unit,
) {
    FormScaffold(title = "Não tomei", onBack = onBack, isSheet = true) {}
}
