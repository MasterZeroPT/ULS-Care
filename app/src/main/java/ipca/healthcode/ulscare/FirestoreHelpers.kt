package ipca.healthcode.ulscare

import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.CollectionReference
import com.google.firebase.firestore.firestore
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.Question
import java.util.Calendar
import java.util.Date

// Caminhos do Firestore usados em vários ecrãs:
// users/{uid}/medications, users/{uid}/intakes e users/{uid}/questions
fun userCollection(patientId : String, name : String) : CollectionReference {
    return Firebase.firestore
        .collection("users")
        .document(patientId)
        .collection(name)
}

fun startOfToday() : Date {
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    calendar.set(Calendar.MILLISECOND, 0)
    return calendar.time
}

// Usado pelo ecrã Início, pelo detalhe do medicamento e pela notificação do lembrete.
fun registerIntake(
    patientId : String,
    medicationId : String,
    medicationName : String,
    time : String,
    status : IntakeStatus
) {
    val intake = Intake(
        medicationId = medicationId,
        medicationName = medicationName,
        time = time,
        status = status.name,
        registeredBy = Firebase.auth.currentUser?.uid,
        registeredAt = Date()
    )
    userCollection(patientId, "intakes").add(intake)

    if (status == IntakeStatus.DUVIDA) {
        addQuestion(patientId, "Tive uma dúvida sobre o $medicationName das $time.")
    }
}

fun addQuestion(patientId : String, text : String, byVoice : Boolean = false) {
    val question = Question(
        text = text,
        byVoice = byVoice,
        answered = false,
        createdAt = Date()
    )
    userCollection(patientId, "questions").add(question)
}

// Próxima toma ainda sem registo hoje (a mais atrasada primeiro, até 2 h de atraso).
data class NextDose(
    val medication : Medication,
    val time : String
)

fun nextDose(medications : List<Medication>, todayIntakes : List<Intake>) : NextDose? {
    val now = nowInMinutes()
    return medications
        .flatMap { medication ->
            (medication.times ?: emptyList()).map { time -> NextDose(medication, time) }
        }
        .filter { dose ->
            todayIntakes.none { it.medicationId == dose.medication.id && it.time == dose.time }
        }
        .filter { dose -> (dose.time.toMinutesOfDay() ?: 0) >= now - 120 }
        .minByOrNull { dose -> dose.time.toMinutesOfDay() ?: 0 }
}
