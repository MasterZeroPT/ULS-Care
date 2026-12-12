package ipca.healthcode.ulscare.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import ipca.healthcode.ulscare.models.Appointment

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey val id : String,
    val title : String,
    val dateText : String,
    val timeText : String,
    val place : String,
    val contact : String,
    val notes : String,
    val createdAt : Long,
) {
    fun toModel() : Appointment = Appointment(
        id = id,
        title = title,
        dateText = dateText,
        timeText = timeText,
        place = place,
        contact = contact,
        notes = notes,
        createdAt = createdAt,
    )

    companion object {
        fun fromModel(model : Appointment) : AppointmentEntity = AppointmentEntity(
            id = model.id,
            title = model.title,
            dateText = model.dateText,
            timeText = model.timeText,
            place = model.place,
            contact = model.contact,
            notes = model.notes,
            createdAt = model.createdAt,
        )
    }
}
