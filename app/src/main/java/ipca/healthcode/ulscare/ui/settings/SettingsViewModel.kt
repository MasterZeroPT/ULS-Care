package ipca.healthcode.ulscare.ui.settings

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore
import ipca.healthcode.ulscare.models.User
import ipca.healthcode.ulscare.models.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class SettingsViewState(
    val profile : UserProfile = UserProfile.SENIOR
)

class SettingsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsViewState())
    val uiState : StateFlow<SettingsViewState> = _uiState.asStateFlow()

    fun fetchProfile() {
        val currentUser = Firebase.auth.currentUser ?: return
        Firebase.firestore.collection("users").document(currentUser.uid).get()
            .addOnSuccessListener { doc ->
                val profile = doc.toObject(User::class.java)?.profile
                    ?.let { p -> UserProfile.entries.find { it.name == p } }
                    ?: UserProfile.SENIOR
                _uiState.value = _uiState.value.copy(profile = profile)
            }
    }

    // O perfil muda a forma das explicações (sénior, adulto, pais de uma criança)
    fun setProfile(profile : UserProfile) {
        val currentUser = Firebase.auth.currentUser ?: return
        _uiState.value = _uiState.value.copy(profile = profile)
        Firebase.firestore.collection("users").document(currentUser.uid)
            .set(mapOf("profile" to profile.name), SetOptions.merge())
    }
}
