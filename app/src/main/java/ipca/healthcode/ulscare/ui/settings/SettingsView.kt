package ipca.healthcode.ulscare.ui.settings

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import ipca.healthcode.ulscare.models.UserProfile
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.getValue
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun SettingsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    bigText : Boolean = false,
    onBigText : () -> Unit = {}
){
    val viewModel : SettingsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchProfile()
    }

    SettingsViewContent(
        modifier = modifier,
        bigText = bigText,
        onBigText = onBigText,
        profile = uiState.profile,
        onProfile = viewModel::setProfile,
        onTryAudio = { Speaker.speak("Olá. Este é o som da leitura em voz alta.") },
        onLogout = {
            Firebase.auth.signOut()
            navController.navigate(Screen.Login.route) {
                popUpTo(0)
            }
        }
    )
}

@Composable
fun SettingsViewContent(
    modifier: Modifier = Modifier,
    bigText : Boolean = false,
    onBigText : () -> Unit = {},
    profile : UserProfile = UserProfile.SENIOR,
    onProfile : (UserProfile) -> Unit = {},
    onTryAudio : () -> Unit = {},
    onLogout : () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Leitura", style = MaterialTheme.typography.titleLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Usar letra maior", modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Switch(checked = bigText, onCheckedChange = { onBigText() })
        }
        Text("Perfil", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            UserProfile.entries.forEach { p ->
                FilterChip(
                    selected = profile == p,
                    onClick = { onProfile(p) },
                    label = { Text(p.label) }
                )
            }
        }
        Text(
            "Muda a forma das explicações dos medicamentos. No perfil Criança não há texto gerado por IA.",
            style = MaterialTheme.typography.bodyMedium
        )
        Text("Ouvir", style = MaterialTheme.typography.titleLarge)
        Text(
            "Toque em «Ouvir este ecrã» para escutar cada ecrã. Pode tocar novamente para parar.",
            style = MaterialTheme.typography.bodyMedium
        )
        Button(modifier = Modifier.fillMaxWidth(), onClick = onTryAudio) {
            Text("Experimentar o áudio")
        }
        Text("Privacidade", style = MaterialTheme.typography.titleLarge)
        Text(
            "A app não tem acesso ao processo clínico. Só guarda o que escreve e partilha apenas com quem autorizar.",
            style = MaterialTheme.typography.bodyMedium
        )
        OutlinedButton(modifier = Modifier.fillMaxWidth(), onClick = onLogout) {
            Text("Terminar sessão")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsViewPreview() {
    ULSCareTheme {
        SettingsViewContent()
    }
}
