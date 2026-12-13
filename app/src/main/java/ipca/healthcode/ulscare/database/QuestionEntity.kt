package ipca.healthcode.ulscare.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import ipca.healthcode.ulscare.models.Question

@Entity(tableName = "questions")
data class QuestionEntity(
    @PrimaryKey val id : String,
    val text : String,
    val context : String,
    val byVoice : Boolean,
    val done : Boolean,
    val createdAt : Long,
    val intakeId : String?,
) {
    fun toModel() : Question = Question(
        id = id,
        text = text,
        context = context,
        byVoice = byVoice,
        done = done,
        createdAt = createdAt,
        intakeId = intakeId,
    )

    companion object {
        fun fromModel(model : Question) : QuestionEntity = QuestionEntity(
            id = model.id,
            text = model.text,
            context = model.context,
            byVoice = model.byVoice,
            done = model.done,
            createdAt = model.createdAt,
            intakeId = model.intakeId,
        )
    }
}
