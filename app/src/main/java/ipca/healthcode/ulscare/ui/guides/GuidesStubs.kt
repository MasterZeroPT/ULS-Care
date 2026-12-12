package ipca.healthcode.ulscare.ui.guides

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ui.components.FormScaffold
import ipca.healthcode.ulscare.ui.home.TabView

@Composable
fun GuidesView(
    settings : UserSettings,
    bottomPadding : Dp,
    onSearch : () -> Unit,
    onProfile : () -> Unit,
    onGuideDetail : (String) -> Unit,
    onSurgery : () -> Unit,
    onFalls : () -> Unit,
    onPrepare : () -> Unit,
) {
    TabView(
        tab = Tab.GUIDES,
        settings = settings,
        bottomPadding = bottomPadding,
        onSearch = onSearch,
        onProfile = onProfile,
    )
}

@Composable
fun GuideDetailView(
    guideId : String,
    onBack : () -> Unit,
) {
    FormScaffold(title = "Explicar a medicação", onBack = onBack) {}
}
