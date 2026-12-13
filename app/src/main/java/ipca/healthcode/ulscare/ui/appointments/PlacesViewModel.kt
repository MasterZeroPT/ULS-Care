package ipca.healthcode.ulscare.ui.appointments

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import ipca.healthcode.ulscare.models.CarePlace
import ipca.healthcode.ulscare.repositories.GlossaryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID
import javax.inject.Inject

data class PlaceItemState(
    val place : CarePlace,
    val active : Boolean = true,
)

data class PlacesViewState(
    val places : List<PlaceItemState> = emptyList(),
    val isAdding : Boolean = false,
    val newName : String = "",
    val newRadius : String = "150 m",
    val newTrigger : String = "Ao chegar",
    val newRule : String = "",
    val error : String? = null,
)

@HiltViewModel
class PlacesViewModel @Inject constructor(
    glossaryRepository : GlossaryRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        PlacesViewState(
            places = glossaryRepository.carePlaces().map { PlaceItemState(place = it, active = true) }
        )
    )
    val uiState : StateFlow<PlacesViewState> = _uiState

    fun togglePlace(id : String) {
        _uiState.value = _uiState.value.copy(
            places = _uiState.value.places.map { item ->
                if (item.place.id == id) item.copy(active = !item.active) else item
            }
        )
    }

    fun openAdd() {
        _uiState.value = _uiState.value.copy(isAdding = true, error = null)
    }

    fun cancelAdd() {
        _uiState.value = _uiState.value.copy(
            isAdding = false,
            newName = "",
            newRadius = "150 m",
            newTrigger = "Ao chegar",
            newRule = "",
            error = null
        )
    }

    fun updateNewName(value : String) {
        _uiState.value = _uiState.value.copy(newName = value, error = null)
    }

    fun updateNewRadius(value : String) {
        _uiState.value = _uiState.value.copy(newRadius = value, error = null)
    }

    fun updateNewTrigger(value : String) {
        _uiState.value = _uiState.value.copy(newTrigger = value, error = null)
    }

    fun updateNewRule(value : String) {
        _uiState.value = _uiState.value.copy(newRule = value, error = null)
    }

    fun saveNewPlace() {
        val s = _uiState.value
        val name = s.newName.trim()
        val rule = s.newRule.trim()
        if (name.isBlank()) {
            _uiState.value = s.copy(error = "Indique o nome do lugar.")
            return
        }
        if (rule.isBlank()) {
            _uiState.value = s.copy(error = "Indique o aviso a mostrar neste lugar.")
            return
        }
        val created = PlaceItemState(
            place = CarePlace(
                id = UUID.randomUUID().toString(),
                name = name,
                radius = s.newRadius.trim().ifBlank { "150 m" },
                trigger = s.newTrigger.trim().ifBlank { "Ao chegar" },
                rule = rule,
            ),
            active = true,
        )
        _uiState.value = s.copy(
            places = s.places + created,
            isAdding = false,
            newName = "",
            newRadius = "150 m",
            newTrigger = "Ao chegar",
            newRule = "",
            error = null,
        )
    }
}
