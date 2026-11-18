package ipca.healthcode.ulscare.ui.care

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.Query
import ipca.healthcode.ulscare.addQuestion
import ipca.healthcode.ulscare.models.Question
import ipca.healthcode.ulscare.userCollection
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class QuestionsViewState(
    val questions : List<Question> = emptyList(),
    val newQuestion : String = "",
    val isLoading : Boolean = false,
    val error : String? = null
)

class QuestionsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(QuestionsViewState())
    val uiState : StateFlow<QuestionsViewState> = _uiState.asStateFlow()

    // Perguntas sugeridas nos mockups (escolher uma toca e guarda)
    val suggestions = listOf(
        "Para que serve este medicamento?",
        "O que mudou na minha medicação?",
        "O que devo vigiar em casa?",
        "Posso continuar a tomar os meus chás e suplementos?"
    )

    fun fetchQuestions() {
        val currentUser = Firebase.auth.currentUser ?: return
        _uiState.value = _uiState.value.copy(isLoading = true)
        userCollection(currentUser.uid, "questions")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { value, e ->
                if (e != null) {
                    _uiState.value = _uiState.value.copy(isLoading = false, error = e.localizedMessage)
                    return@addSnapshotListener
                }
                val questions = ArrayList<Question>()
                for (doc in value!!) {
                    val question = doc.toObject(Question::class.java)
                    question.id = doc.id
                    questions.add(question)
                }
                _uiState.value = _uiState.value.copy(
                    questions = questions,
                    isLoading = false,
                    error = null
                )
            }
    }

    fun editNewQuestion(text : String) {
        _uiState.value = _uiState.value.copy(newQuestion = text)
    }

    fun save(text : String = _uiState.value.newQuestion, byVoice : Boolean = false) {
        val currentUser = Firebase.auth.currentUser ?: return
        if (text.isBlank()) return
        addQuestion(currentUser.uid, text.trim(), byVoice)
        _uiState.value = _uiState.value.copy(newQuestion = "")
    }

    fun markAnswered(question : Question) {
        val currentUser = Firebase.auth.currentUser ?: return
        userCollection(currentUser.uid, "questions")
            .document(question.id!!)
            .update("answered", !(question.answered ?: false))
    }

    fun summary() : String {
        val pending = _uiState.value.questions.filter { it.answered != true }
        return "Perguntas para a consulta:\n" + pending.joinToString("\n") { "- ${it.text}" }
    }
}
