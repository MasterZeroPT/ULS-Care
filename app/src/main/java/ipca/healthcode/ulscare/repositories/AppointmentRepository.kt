package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.database.AppointmentDao
import ipca.healthcode.ulscare.database.AppointmentEntity
import ipca.healthcode.ulscare.models.Appointment
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppointmentRepository @Inject constructor(
    private val dao : AppointmentDao,
    private val clock : AppClock,
) {
    fun observeAll() : Flow<List<Appointment>> =
        dao.observeAll().map { rows -> rows.map { it.toModel() } }

    fun observeById(id : String) : Flow<Appointment?> =
        dao.observeById(id).map { it?.toModel() }

    suspend fun save(appointment : Appointment) : ResultWrapper<Appointment> {
        val cleanTitle = appointment.title.trim()
        if (cleanTitle.isBlank()) {
            return ResultWrapper.Error("Indique o nome da consulta.")
        }
        return try {
            val saved = appointment.copy(
                id = appointment.id.ifBlank { UUID.randomUUID().toString() },
                title = cleanTitle,
                dateText = appointment.dateText.trim(),
                timeText = appointment.timeText.trim(),
                place = appointment.place.trim(),
                contact = appointment.contact.trim(),
                notes = appointment.notes.trim(),
                createdAt = if (appointment.createdAt > 0L) appointment.createdAt else clock.nowMillis(),
            )
            dao.upsert(AppointmentEntity.fromModel(saved))
            ResultWrapper.Success(saved)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Não foi possível guardar a consulta.")
        }
    }

    suspend fun delete(id : String) : ResultWrapper<Unit> {
        return try {
            dao.deleteById(id)
            ResultWrapper.Success(Unit)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Não foi possível apagar a consulta.")
        }
    }
}
