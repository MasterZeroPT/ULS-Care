package ipca.healthcode.ulscare.ui.care

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.ui.components.MenuRow
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun CareView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController()
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            "Em que momento está?",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.titleLarge
        )
        MenuRow(
            icon = R.drawable.ic_care,
            title = "Vou à consulta",
            subtitle = "Preparar perguntas e o que levar",
            onClick = { navController.navigate(Screen.Questions.route) }
        )
        MenuRow(
            icon = R.drawable.ic_care,
            title = "Vou ser operado",
            subtitle = "Antes e depois da cirurgia",
            onClick = {
                navController.navigate(Screen.Lesson.route.replace("{lessonId}", "identificacao"))
            }
        )
        MenuRow(
            icon = R.drawable.ic_home,
            title = "Vou para casa",
            subtitle = "Organizar as dúvidas após a alta",
            onClick = { navController.navigate(Screen.Questions.route) }
        )
        MenuRow(
            icon = R.drawable.ic_warning,
            title = "Quero evitar quedas",
            subtitle = "Uma casa mais segura",
            onClick = {
                navController.navigate(Screen.Lesson.route.replace("{lessonId}", "quedas"))
            }
        )
        MenuRow(
            icon = R.drawable.ic_person,
            title = "Sou cuidador",
            subtitle = "Acompanhar quem me autorizou",
            onClick = { navController.navigate(Screen.Caregiver.route) }
        )
        MenuRow(
            icon = R.drawable.ic_phone,
            title = "Tenho dúvidas. A quem ligar?",
            subtitle = "112, SNS 24 e Gabinete do Cidadão",
            onClick = { navController.navigate(Screen.Help.route) }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CareViewPreview() {
    ULSCareTheme {
        CareView()
    }
}
