package ipca.healthcode.ulscare.ui.medication

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun MedicationViewRow(
    modifier: Modifier = Modifier,
    medication: Medication
){
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Text(
            medication.name ?: "",
            style = MaterialTheme.typography.titleLarge,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            medication.dose ?: "",
            style = MaterialTheme.typography.bodyLarge
        )
        Text(
            "${medication.momentsLabel()}  ${medication.times?.joinToString(" · ") ?: ""}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MedicationViewRowPreview() {
    ULSCareTheme {
        MedicationViewRow(
            medication = Medication(
                name = "Metformina 850 mg",
                dose = "1 comprimido",
                moments = listOf("ALMOCO", "JANTAR"),
                times = listOf("13:00", "20:00")
            )
        )
    }
}
