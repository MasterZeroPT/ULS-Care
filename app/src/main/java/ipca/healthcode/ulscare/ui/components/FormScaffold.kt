package ipca.healthcode.ulscare.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import ipca.healthcode.ulscare.ui.theme.TopSquircleShape
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.ui.theme.Uls

// Ecrã com barra de cima (← e título) e conteúdo que se desloca, com espaço para o teclado.
@Composable
fun FormScaffold(
    title : String,
    onBack : (() -> Unit)?,
    modifier : Modifier = Modifier,
    isSheet : Boolean = false,
    actions : @Composable () -> Unit = {},
    overlay : @Composable () -> Unit = {},
    content : @Composable ColumnScope.() -> Unit,
) {
    // As folhas (ex.: Definições) começam abaixo da barra de estado, com os cantos de cima
    // arredondados e a página de trás em cinzento, como no mockup.
    val sheetModifier = if (isSheet) {
        Modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 10.dp)
            .clip(TopSquircleShape(28.dp))
    } else Modifier
    Box(modifier.fillMaxSize().background(if (isSheet) Uls.colors.well else Uls.colors.bg)) {
        Column(Modifier.fillMaxSize().then(sheetModifier).background(Uls.colors.bg)) {
            MyTopBar(title = title, onBack = onBack, isSheet = isSheet, actions = actions)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = Uls.metrics.screenPadding),
                content = {
                    content()
                    Spacer(Modifier.height(24.dp))
                    Spacer(Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                }
            )
        }
        overlay()
    }
}
