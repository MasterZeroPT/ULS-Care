package ipca.healthcode.ulscare.ui.boxes

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.home.TabView

@Composable
fun BoxesView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onMedicationDetail : (String) -> Unit,
    onAddMedication : () -> Unit,
    onStock : () -> Unit,
    onDuplicateCheck : () -> Unit,
) {
    TabView(
        tab = Tab.BOXES,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
    )
}

@Composable
fun MedicationDetailView(
    medicationId : String,
    onBack : () -> Unit,
    onEdit : (String) -> Unit,
    onGuide : (String) -> Unit,
    onStock : () -> Unit,
) {
    FormScaffold(title = "Medicamento", onBack = onBack) {}
}

@Composable
fun AddEditMedicationView(
    medicationId : String?,
    onBack : () -> Unit,
    onDuplicate : () -> Unit,
    onSaved : () -> Unit,
) {
    FormScaffold(title = if (medicationId == null) "Nova caixa" else "Editar caixa", onBack = onBack, isSheet = true) {}
}

@Composable
fun DuplicateMedicationView(
    onBack : () -> Unit,
    onGoBoxes : () -> Unit,
    onGoQuestions : () -> Unit,
) {
    FormScaffold(title = "Caixa nova", onBack = onBack, isSheet = true) {}
}

@Composable
fun StockView(
    onBack : () -> Unit,
    onSummary : () -> Unit,
) {
    FormScaffold(title = "Quanto tenho em casa", onBack = onBack) {}
}
