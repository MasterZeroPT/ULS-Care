package ipca.healthcode.ulscare.ui.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.repositories.AppointmentRepository
import ipca.healthcode.ulscare.repositories.ResultWrapper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppointmentEditViewState(
    val id : String = "",
    val title : String = "",
    val dateText : String = "",
    val timeText : String = "",
    val place : String = "",
    val contact : String = "",
    val notes : String = "",
    val createdAt : Long = 0L,
    val isEditing : Boolean = false,
    val isSaving : Boolean = false,
    val error : String? = null,
)

@HiltViewModel
class AppointmentEditViewModel @Inject constructor(
    private val appointmentRepository : AppointmentRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AppointmentEditViewState())
    val uiState : StateFlow<AppointmentEditViewState> = _uiState
    private var loadedId : String? = null

    fun loadIfEditing(appointmentId : String?) {
        if (appointmentId.isNullOrBlank() || loadedId == appointmentId) return
        loadedId = appointmentId
        viewModelScope.launch {
            val existing = appointmentRepository.observeById(appointmentId).firstOrNull() ?: return@launch
            _uiState.value = AppointmentEditViewState(
                id = existing.id,
                title = existing.title,
                dateText = existing.dateText,
                timeText = existing.timeText,
                place = existing.place,
                contact = existing.contact,
                notes = existing.notes,
                createdAt = existing.createdAt,
                isEditing = true,
            )
        }
    }

    fun updateTitle(value : String) {
        _uiState.value = _uiState.value.copy(title = value, error = null)
    }

    fun updateDateText(value : String) {
        _uiState.value = _uiState.value.copy(dateText = value, error = null)
    }

    fun updateTimeText(value : String) {
        _uiState.value = _uiState.value.copy(timeText = value, error = null)
    }

    fun updatePlace(value : String) {
        _uiState.value = _uiState.value.copy(place = value, error = null)
    }

    fun updateContact(value : String) {
        _uiState.value = _uiState.value.copy(contact = value, error = null)
    }

    fun updateNotes(value : String) {
        _uiState.value = _uiState.value.copy(notes = value, error = null)
    }

    fun save(onSaved : () -> Unit) {
        val s = _uiState.value
        if (s.isSaving) return
        _uiState.value = s.copy(isSaving = true, error = null)
        viewModelScope.launch {
            val result = appointmentRepository.save(
                Appointment(
                    id = s.id,
                    title = s.title,
                    dateText = s.dateText,
                    timeText = s.timeText,
                    place = s.place,
                    contact = s.contact,
                    notes = s.notes,
                    createdAt = s.createdAt,
                )
            )
            when (result) {
                is ResultWrapper.Success -> {
                    _uiState.value = _uiState.value.copy(isSaving = false)
                    onSaved()
                }
                is ResultWrapper.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        error = result.message ?: "Não foi possível guardar a consulta."
                    )
                }
                is ResultWrapper.Loading -> Unit
            }
        }
    }

    fun delete(onDeleted : () -> Unit) {
        val id = _uiState.value.id
        if (id.isBlank()) return
        viewModelScope.launch {
            when (val result = appointmentRepository.delete(id)) {
                is ResultWrapper.Success -> onDeleted()
                is ResultWrapper.Error -> _uiState.value = _uiState.value.copy(error = result.message)
                is ResultWrapper.Loading -> Unit
            }
        }
    }
}
