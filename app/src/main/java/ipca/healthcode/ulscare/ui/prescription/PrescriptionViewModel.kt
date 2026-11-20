package ipca.healthcode.ulscare.ui.prescription

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import ipca.healthcode.ulscare.TAG
import ipca.healthcode.ulscare.ai.AiClient
import ipca.healthcode.ulscare.ai.Anonymizer
import ipca.healthcode.ulscare.ai.MedicationAi
import ipca.healthcode.ulscare.ai.PrescriptionItem
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.toMinutesOfDay
import ipca.healthcode.ulscare.userCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

enum class PrescriptionStep {
    FOTOGRAFAR,
    ANONIMIZADO,
    REVER
}

data class PrescriptionViewState(
    val step : PrescriptionStep = PrescriptionStep.FOTOGRAFAR,
    val photo : Bitmap? = null,
    val sentText : String = "",
    val removed : List<String> = emptyList(),
    val items : List<PrescriptionItem> = emptyList(),
    val organizedBy : String? = null,
    val isLoading : Boolean = false,
    val error : String? = null
)

private val DEFAULT_TIMES = mapOf(
    DayMoment.MANHA to "08:00",
    DayMoment.ALMOCO to "13:00",
    DayMoment.JANTAR to "20:00",
    DayMoment.DEITAR to "22:30"
)

// Fotografar receita: OCR local -> anonimização local -> IA organiza -> o utente confirma.
class PrescriptionViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(PrescriptionViewState())
    val uiState : StateFlow<PrescriptionViewState> = _uiState.asStateFlow()

    // 1) OCR e anonimização no telemóvel: a fotografia não sai daqui.
    fun readPhoto(bitmap : Bitmap) {
        _uiState.value = _uiState.value.copy(photo = bitmap, isLoading = true, error = null)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { result ->
                val anonymized = Anonymizer.anonymize(result.text)
                _uiState.value = _uiState.value.copy(
                    step = PrescriptionStep.ANONIMIZADO,
                    sentText = anonymized.text,
                    removed = anonymized.removed,
                    isLoading = false
                )
            }
            .addOnFailureListener { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Não foi possível ler a receita. Tente com mais luz. (${e.localizedMessage})"
                )
            }
    }

    // 2) Só o excerto clínico anonimizado vai para o servidor de IA, que devolve JSON.
    fun organize() {
        val text = _uiState.value.sentText
        _uiState.value = _uiState.value.copy(isLoading = true, error = null)
        viewModelScope.launch {
            var items : List<PrescriptionItem>
            var organizedBy : String
            try {
                val json = AiClient.chat(MedicationAi.extractSystemPrompt, text, json = true)
                items = MedicationAi.parsePrescription(json)
                organizedBy = "Organizado pela IA a partir do texto sem dados pessoais."
            } catch (e : Exception) {
                Log.w(TAG, "Sem servidor de IA, organização local", e)
                items = MedicationAi.parsePrescriptionLocally(text)
                organizedBy = "Organizado no telemóvel (servidor de IA indisponível)."
            }
            // hora sugerida pelo momento do dia, se a receita não tiver hora
            items = items.map { item ->
                if (item.time.isBlank() && item.moment != null) item.copy(time = DEFAULT_TIMES[item.moment] ?: "")
                else item
            }
            _uiState.value = _uiState.value.copy(
                step = PrescriptionStep.REVER,
                items = items,
                organizedBy = organizedBy,
                isLoading = false,
                error = if (items.isEmpty()) "Não encontrei medicamentos. Adicione a caixa à mão." else null
            )
        }
    }

    // 3) Revisão obrigatória: o utente corrige o que foi mal lido.
    fun editItem(index : Int, item : PrescriptionItem) {
        val items = _uiState.value.items.toMutableList()
        items[index] = item
        _uiState.value = _uiState.value.copy(items = items)
    }

    fun removeItem(index : Int) {
        val items = _uiState.value.items.toMutableList()
        items.removeAt(index)
        _uiState.value = _uiState.value.copy(items = items)
    }

    // Só depois de confirmar se criam as caixas (e com elas os lembretes).
    fun confirm(onSaved : () -> Unit) {
        val currentUser = Firebase.auth.currentUser ?: return
        val items = _uiState.value.items
        val invalid = items.firstOrNull { it.name.isBlank() || it.time.toMinutesOfDay() == null }
        if (invalid != null) {
            _uiState.value = _uiState.value.copy(error = "Confirme o nome e a hora (ex.: 20:00) de cada medicamento.")
            return
        }
        for (item in items) {
            val medication = Medication(
                name = "${item.name} ${item.dose}".trim(),
                activeIngredient = item.name.split(" ").first().ifBlank { null },
                dose = item.amount,
                instructions = item.instructions,
                moments = listOfNotNull(item.moment?.name),
                times = listOf(item.time),
                status = MedicationStatus.ATIVO.name,
                createdBy = currentUser.uid,
                createdAt = Date()
            )
            userCollection(currentUser.uid, "medications").add(medication)
        }
        onSaved()
    }
}
