package ipca.healthcode.ulscare.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.ui.theme.Uls

// Ecrã «a carregar» enquanto se fala com o servidor (entrar, criar conta, recuperar).
@Composable
fun LoadingOverlay(visible : Boolean, text : String) {
    AnimatedVisibility(visible = visible, enter = fadeIn(tween(200)), exit = fadeOut(tween(200))) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Uls.colors.bg.copy(alpha = 0.94f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .semantics { liveRegion = LiveRegionMode.Polite },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Mascot(size = 72.dp)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator(color = Uls.colors.accent, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(16.dp))
            Text(text, style = Uls.type.headline, color = Uls.colors.ink)
        }
    }
}
