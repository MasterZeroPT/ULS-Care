package ipca.healthcode.ulscare.ui.learn

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import ipca.healthcode.ulscare.models.Lesson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LearnViewState(
    val lessons : List<Lesson> = emptyList(),
    val isLoading : Boolean = false,
    val error : String? = null
)

class LearnViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LearnViewState())
    val uiState : StateFlow<LearnViewState> = _uiState.asStateFlow()

    // Só aparecem conteúdos com estado PUBLICADA (aprovados no backoffice da ULSBE).
    // Sem conteúdos publicados ou sem Internet, mostra os conteúdos de exemplo.
    fun fetchLessons() {
        _uiState.value = _uiState.value.copy(isLoading = true)
        Firebase.firestore.collection("lessons")
            .whereEqualTo("status", "PUBLICADA")
            .addSnapshotListener { value, e ->
                val lessons = ArrayList<Lesson>()
                value?.forEach { doc ->
                    val lesson = doc.toObject(Lesson::class.java)
                    lesson.id = doc.id
                    lessons.add(lesson)
                }
                _uiState.value = _uiState.value.copy(
                    lessons = lessons.ifEmpty { Lesson.defaults() },
                    isLoading = false,
                    error = e?.localizedMessage
                )
            }
    }

    fun lesson(lessonId : String) : Lesson? {
        return (_uiState.value.lessons.ifEmpty { Lesson.defaults() })
            .find { it.id == lessonId }
    }
}
