package ipca.healthcode.ulscare.ui.help

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

data class Contact(
    val label : String,
    val number : String?
)

// A app só abre o marcador do telefone: a pessoa confirma a chamada.
// Não faz triagem nem confirma que a chamada foi atendida.
@Composable
fun HelpView(
    modifier: Modifier = Modifier
){
    val context = LocalContext.current
    HelpViewContent(
        modifier = modifier,
        onCall = { number ->
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$number"))
            context.startActivity(intent)
        }
    )
}

@Composable
fun HelpViewContent(
    modifier: Modifier = Modifier,
    onCall : (String) -> Unit = {}
){
    val emergency = Contact("112 · Emergência", "112")
    val sns24 = Contact("SNS 24 · 808 24 24 24", "808242424")
    // Contacto institucional a fornecer pela ULSBE
    val citizenOffice = Contact("Gabinete do Cidadão", null)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("A quem quer ligar?", style = MaterialTheme.typography.titleLarge)
        Button(
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.error
            ),
            onClick = { onCall(emergency.number!!) }
        ) {
            Icon(painterResource(R.drawable.ic_phone), contentDescription = null)
            Text("  ${emergency.label}")
        }
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = { onCall(sns24.number!!) }
        ) {
            Icon(painterResource(R.drawable.ic_phone), contentDescription = null)
            Text("  ${sns24.label}")
        }
        Text("Na sua unidade", style = MaterialTheme.typography.titleLarge)
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = citizenOffice.number != null,
            onClick = { citizenOffice.number?.let(onCall) }
        ) {
            Text("${citizenOffice.label} · contacto por configurar")
        }
        Text(
            "O chat com um profissional depende de um serviço a definir pela ULSBE.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun HelpViewPreview() {
    ULSCareTheme {
        HelpViewContent()
    }
}
