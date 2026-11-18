package ipca.healthcode.ulscare.ui.medication

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import ipca.healthcode.ulscare.addQuestion
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.toMinutesOfDay
import ipca.healthcode.ulscare.userCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

data class AddMedicationViewState(
    val name : String = "",
    val activeIngredient : String = "",
    val dose : String = "",
    val instructions : String = "",
    val moments : List<DayMoment> = emptyList(),
    val times : String = "",
    val photo : Bitmap? = null,
    val photoText : String? = null,
    val readFromPhoto : Boolean = false,
    val duplicateOf : Medication? = null,
    val isLoading : Boolean = false,
    val error : String? = null
)

// Hora sugerida para cada momento do dia (o utilizador pode alterar)
private val DEFAULT_TIMES = mapOf(
    DayMoment.MANHA to "08:00",
    DayMoment.ALMOCO to "13:00",
    DayMoment.JANTAR to "20:00",
    DayMoment.DEITAR to "22:30"
)

class AddMedicationViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AddMedicationViewState())
    val uiState : StateFlow<AddMedicationViewState> = _uiState.asStateFlow()

    fun editName(value : String) { _uiState.value = _uiState.value.copy(name = value) }
    fun editActiveIngredient(value : String) { _uiState.value = _uiState.value.copy(activeIngredient = value) }
    fun editDose(value : String) { _uiState.value = _uiState.value.copy(dose = value) }
    fun editInstructions(value : String) { _uiState.value = _uiState.value.copy(instructions = value) }
    fun editTimes(value : String) { _uiState.value = _uiState.value.copy(times = value) }

    fun toggleMoment(moment : DayMoment) {
        val moments = _uiState.value.moments.toMutableList()
        if (moments.contains(moment)) moments.remove(moment) else moments.add(moment)
        moments.sortBy { it.ordinal }
        _uiState.value = _uiState.value.copy(
            moments = moments,
            times = moments.mapNotNull { DEFAULT_TIMES[it] }.joinToString(", ")
        )
    }

    // OCR no próprio telemóvel com ML Kit: a fotografia não é enviada para nenhum servidor.
    fun readPhoto(bitmap : Bitmap) {
        _uiState.value = _uiState.value.copy(photo = bitmap, isLoading = true, error = null)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(InputImage.fromBitmap(bitmap, 0))
            .addOnSuccessListener { result ->
                val text = result.text
                val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
                val doseRegex = Regex("""(\d+[.,]?\d*)\s?(mg|g|ml|mcg|µg|UI)""", RegexOption.IGNORE_CASE)
                val doseFound = doseRegex.find(text)?.value ?: ""
                // a linha mais comprida com letras costuma ser o nome comercial
                val nameFound = lines
                    .filter { line -> line.any { it.isLetter() } }
                    .maxByOrNull { it.length } ?: ""
                _uiState.value = _uiState.value.copy(
                    name = _uiState.value.name.ifEmpty { nameFound },
                    dose = _uiState.value.dose.ifEmpty { doseFound },
                    photoText = text,
                    readFromPhoto = true,
                    isLoading = false
                )
            }
            .addOnFailureListener { e ->
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Não foi possível ler a caixa. Escreva os dados à mão. (${e.localizedMessage})"
                )
            }
    }

    private fun parsedTimes() : List<String>? {
        val times = _uiState.value.times
            .split(",", ";", " ")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (times.any { it.toMinutesOfDay() == null }) return null
        return times
    }

    // 1.º passo: valida e procura outra caixa com o mesmo princípio ativo.
    fun save(onSaved : () -> Unit) {
        val state = _uiState.value
        val currentUser = Firebase.auth.currentUser ?: return
        val times = parsedTimes()
        val error = when {
            state.name.isBlank() -> "Escreva o nome que aparece na caixa"
            times == null -> "Escreva as horas assim: 08:00, 20:00"
            else -> null
        }
        if (error != null) {
            _uiState.value = state.copy(error = error)
            return
        }
        _uiState.value = state.copy(isLoading = true, error = null)

        userCollection(currentUser.uid, "medications")
            .whereEqualTo("status", MedicationStatus.ATIVO.name)
            .get()
            .addOnSuccessListener { result ->
                val newMedication = buildMedication(currentUser.uid, times!!)
                val duplicate = result.documents
                    .mapNotNull { doc -> doc.toObject(Medication::class.java)?.apply { id = doc.id } }
                    .firstOrNull { it.sameActiveIngredient(newMedication) }
                if (duplicate != null) {
                    _uiState.value = _uiState.value.copy(isLoading = false, duplicateOf = duplicate)
                } else {
                    write(newMedication, onSaved)
                }
            }
            .addOnFailureListener {
                // sem ligação: o Firestore guarda localmente e sincroniza depois
                write(buildMedication(currentUser.uid, times!!), onSaved)
            }
    }

    // 2.º passo: depois do aviso, o utilizador decide guardar mesmo assim.
    fun saveAnyway(onSaved : () -> Unit) {
        val currentUser = Firebase.auth.currentUser ?: return
        write(buildMedication(currentUser.uid, parsedTimes() ?: emptyList()), onSaved)
    }

    // Ou guarda a dúvida para levar à consulta, sem criar a caixa.
    fun saveDoubt(onSaved : () -> Unit) {
        val currentUser = Firebase.auth.currentUser ?: return
        val state = _uiState.value
        addQuestion(
            currentUser.uid,
            "As caixas ${state.name} e ${state.duplicateOf?.name} têm o mesmo princípio ativo (${state.activeIngredient}). Devo tomar as duas?"
        )
        onSaved()
    }

    fun dismissDuplicate() {
        _uiState.value = _uiState.value.copy(duplicateOf = null)
    }

    private fun buildMedication(userId : String, times : List<String>) : Medication {
        val state = _uiState.value
        return Medication(
            name = state.name.trim(),
            activeIngredient = state.activeIngredient.trim().ifEmpty { null },
            dose = state.dose.trim(),
            instructions = state.instructions.trim(),
            moments = state.moments.map { it.name },
            times = times,
            photoText = state.photoText,
            status = MedicationStatus.ATIVO.name,
            createdBy = userId,
            createdAt = Date()
        )
    }

    private fun write(medication : Medication, onSaved : () -> Unit) {
        val currentUser = Firebase.auth.currentUser ?: return
        userCollection(currentUser.uid, "medications").add(medication)
        _uiState.value = _uiState.value.copy(isLoading = false, duplicateOf = null)
        onSaved()
    }
}
