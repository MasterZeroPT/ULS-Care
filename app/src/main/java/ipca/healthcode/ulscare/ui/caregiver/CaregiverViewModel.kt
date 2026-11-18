package ipca.healthcode.ulscare.ui.caregiver

import androidx.lifecycle.ViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore
import ipca.healthcode.ulscare.models.CareLink
import ipca.healthcode.ulscare.models.CareLinkStatus
import ipca.healthcode.ulscare.models.CarePermission
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

data class CaregiverViewState(
    val myCaregivers : List<CareLink> = emptyList(),   // eu sou o utente
    val peopleICare : List<CareLink> = emptyList(),    // eu sou o cuidador
    val inviteEmail : String = "",
    val invitePermissions : List<CarePermission> = listOf(CarePermission.VER_MEDICACAO),
    val linkToRevoke : CareLink? = null,
    val error : String? = null
)

class CaregiverViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CaregiverViewState())
    val uiState : StateFlow<CaregiverViewState> = _uiState.asStateFlow()

    fun fetchLinks() {
        val currentUser = Firebase.auth.currentUser ?: return
        val db = Firebase.firestore

        db.collection("careLinks")
            .whereEqualTo("patientId", currentUser.uid)
            .addSnapshotListener { value, e ->
                if (e != null) {
                    _uiState.value = _uiState.value.copy(error = e.localizedMessage)
                    return@addSnapshotListener
                }
                val links = ArrayList<CareLink>()
                for (doc in value!!) {
                    val link = doc.toObject(CareLink::class.java)
                    link.id = doc.id
                    links.add(link)
                }
                _uiState.value = _uiState.value.copy(myCaregivers = links)
            }

        val email = currentUser.email?.lowercase() ?: return
        db.collection("careLinks")
            .whereEqualTo("caregiverEmail", email)
            .addSnapshotListener { value, e ->
                if (e != null) return@addSnapshotListener
                val links = ArrayList<CareLink>()
                for (doc in value!!) {
                    val link = doc.toObject(CareLink::class.java)
                    link.id = doc.id
                    links.add(link)
                }
                _uiState.value = _uiState.value.copy(
                    peopleICare = links.filter { it.status != CareLinkStatus.REVOGADA.name }
                )
            }
    }

    fun editInviteEmail(email : String) {
        _uiState.value = _uiState.value.copy(inviteEmail = email)
    }

    fun togglePermission(permission : CarePermission) {
        val permissions = _uiState.value.invitePermissions.toMutableList()
        if (permissions.contains(permission)) permissions.remove(permission) else permissions.add(permission)
        _uiState.value = _uiState.value.copy(invitePermissions = permissions)
    }

    // O convite parte sempre do utente, com as permissões que ele escolhe.
    fun invite() {
        val currentUser = Firebase.auth.currentUser ?: return
        val email = _uiState.value.inviteEmail.trim().lowercase()
        if (!email.contains("@")) {
            _uiState.value = _uiState.value.copy(error = "Escreva o email de quem o vai ajudar")
            return
        }
        if (_uiState.value.invitePermissions.isEmpty()) {
            _uiState.value = _uiState.value.copy(error = "Escolha pelo menos uma permissão")
            return
        }
        val link = CareLink(
            patientId = currentUser.uid,
            patientName = currentUser.displayName,
            caregiverEmail = email,
            permissions = _uiState.value.invitePermissions.map { it.name },
            status = CareLinkStatus.PENDENTE.name,
            createdAt = Date()
        )
        Firebase.firestore.collection("careLinks")
            .document(CareLink.documentId(currentUser.uid, email))
            .set(link)
        _uiState.value = _uiState.value.copy(inviteEmail = "", error = null)
    }

    // A aceitação é do cuidador.
    fun answerInvite(link : CareLink, accept : Boolean) {
        val currentUser = Firebase.auth.currentUser ?: return
        val status = if (accept) CareLinkStatus.ATIVA else CareLinkStatus.RECUSADA
        Firebase.firestore.collection("careLinks")
            .document(link.id!!)
            .update(
                mapOf(
                    "status" to status.name,
                    "caregiverId" to currentUser.uid
                )
            )
    }

    // Terminar partilha: pede confirmação primeiro (CU12 + CU13).
    fun askRevoke(link : CareLink?) {
        _uiState.value = _uiState.value.copy(linkToRevoke = link)
    }

    fun confirmRevoke() {
        val link = _uiState.value.linkToRevoke ?: return
        Firebase.firestore.collection("careLinks")
            .document(link.id!!)
            .update("status", CareLinkStatus.REVOGADA.name)
        _uiState.value = _uiState.value.copy(linkToRevoke = null)
    }
}
