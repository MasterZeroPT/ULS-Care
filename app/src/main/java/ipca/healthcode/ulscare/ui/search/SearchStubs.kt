package ipca.healthcode.ulscare.ui.search

import androidx.compose.runtime.Composable
import ipca.healthcode.ulscare.ui.components.FormScaffold

@Composable
fun SearchView(
    onBack : () -> Unit,
    onMedication : (String) -> Unit,
    onGuide : (String) -> Unit,
    onSurgery : () -> Unit,
    onFalls : () -> Unit,
    onSummary : () -> Unit,
) {
    FormScaffold(title = "Pesquisar", onBack = onBack, isSheet = true) {}
}
