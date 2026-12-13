package ipca.healthcode.ulscare.database

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus

@Entity(
    tableName = "intakes",
    foreignKeys = [
        ForeignKey(
            entity = MedicationEntity::class,
            parentColumns = ["id"],
            childColumns = ["medicationId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["medicationId", "date", "time"], unique = true),
        Index(value = ["date"])
    ]
)
data class IntakeEntity(
    @PrimaryKey val id : String,
    val medicationId : String,
    val date : String,
    val time : String,
    val status : IntakeStatus,
    val reason : String,
    val registeredBy : String,
    val registeredAt : Long,
) {
    fun toModel() : Intake = Intake(
        id = id,
        medicationId = medicationId,
        date = date,
        time = time,
        status = status,
        reason = reason,
        registeredBy = registeredBy,
        registeredAt = registeredAt,
    )

    companion object {
        fun fromModel(model : Intake) : IntakeEntity = IntakeEntity(
            id = model.id,
            medicationId = model.medicationId,
            date = model.date,
            time = model.time,
            status = model.status,
            reason = model.reason,
            registeredBy = model.registeredBy,
            registeredAt = model.registeredAt,
        )
    }
}
