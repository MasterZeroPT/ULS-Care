package ipca.healthcode.ulscare.repositories

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import ipca.healthcode.ulscare.models.AccountType
import ipca.healthcode.ulscare.models.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

// Conta (Firebase Auth + Firestore) só para a Extensão D01: partilha com o cuidador.
// O MVP local funciona todo sem conta.
class LoginRepository @Inject constructor(
    private val auth : FirebaseAuth,
    private val db : FirebaseFirestore
) {
    val isLoggedIn : Boolean
        get() = auth.currentUser != null

    val currentEmail : String?
        get() = auth.currentUser?.email

    fun login(email : String, password : String) : Flow<ResultWrapper<User>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
            if (uid == null) {
                emit(ResultWrapper.Error(AuthMessages.WRONG_LOGIN))
                return@flow
            }
            val doc = db.collection("users")
                .document(uid)
                .get()
                .await()
            val user = doc.toObject(User::class.java) ?: User()
            user.id = uid
            emit(ResultWrapper.Success(user))
        } catch (e : Exception) {
            emit(ResultWrapper.Error(AuthMessages.fromException(e)))
        }
    }.flowOn(Dispatchers.IO)

    fun register(
        name : String,
        email : String,
        password : String,
        accountType : AccountType
    ) : Flow<ResultWrapper<User>> = flow {
        try {
            emit(ResultWrapper.Loading())
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
            if (uid == null) {
                emit(ResultWrapper.Error(AuthMessages.CANNOT_REGISTER))
                return@flow
            }
            val user = User(
                name = name,
                accountType = accountType.name,
                consentVersion = CONSENT_VERSION,
                consentAt = Timestamp.now()
            )
            db.collection("users")
                .document(uid)
                .set(user)
                .await()
            user.id = uid
            emit(ResultWrapper.Success(user))
        } catch (e : Exception) {
            emit(ResultWrapper.Error(AuthMessages.fromException(e, isRegister = true)))
        }
    }.flowOn(Dispatchers.IO)

    fun sendPasswordReset(email : String) : Flow<ResultWrapper<Unit>> = flow {
        try {
            emit(ResultWrapper.Loading())
            auth.setLanguageCode("pt")
            auth.sendPasswordResetEmail(email).await()
            emit(ResultWrapper.Success(Unit))
        } catch (e : Exception) {
            // a mesma resposta exista ou não a conta (não revelar emails)
            if (e is com.google.firebase.FirebaseNetworkException) {
                emit(ResultWrapper.Error(AuthMessages.NO_NETWORK))
            } else {
                emit(ResultWrapper.Success(Unit))
            }
        }
    }.flowOn(Dispatchers.IO)

    fun logout() {
        auth.signOut()
    }

    companion object {
        // versão do texto de consentimento que a pessoa aceitou
        const val CONSENT_VERSION = 1
    }
}
