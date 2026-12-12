package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.database.MedicationDao
import ipca.healthcode.ulscare.database.MedicationEntity
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.reminders.ReminderSync
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

sealed class SaveMedicationOutcome {
    data class Saved(val medication : Medication) : SaveMedicationOutcome()
    data class DuplicateFound(
        val candidate : Medication,
        val existing : List<Medication>,
    ) : SaveMedicationOutcome()
}

@Singleton
class MedicationRepository @Inject constructor(
    private val dao : MedicationDao,
    private val clock : AppClock,
    private val reminderSync : ReminderSync,
) {
    fun observeAll() : Flow<List<Medication>> =
        dao.observeAll().map { rows -> rows.map { it.toModel() } }

    fun observeActive() : Flow<List<Medication>> =
        observeAll().map { meds -> meds.filter { it.status == MedicationStatus.ATIVO } }

    fun observeById(id : String) : Flow<Medication?> =
        dao.observeById(id).map { it?.toModel() }

    suspend fun getActiveOnce() : List<Medication> =
        dao.getAllOnce().map { it.toModel() }.filter { it.status == MedicationStatus.ATIVO }

    suspend fun getByIdOnce(id : String) : Medication? =
        dao.getByIdOnce(id)?.toModel()

    // Guarda a caixa após verificar duplicação de princípio ativo e atualiza os alarmes.
    suspend fun save(
        medication : Medication,
        allowDuplicate : Boolean = false,
    ) : ResultWrapper<SaveMedicationOutcome> {
        return try {
            val clean = medication.copy(
                id = medication.id.ifBlank { UUID.randomUUID().toString() },
                name = medication.name.trim(),
                activeIngredient = medication.activeIngredient.trim(),
                strength = medication.strength.trim(),
                dose = medication.dose.trim(),
                instructions = medication.instructions.trim(),
                times = if (medication.asNeeded) emptyList() else medication.times.distinct().sorted(),
                stockQty = medication.stockQty.coerceAtLeast(0),
                createdAt = if (medication.createdAt > 0L) medication.createdAt else clock.nowMillis(),
            )
            if (!allowDuplicate && clean.status != MedicationStatus.TERMINADO) {
                val all = dao.getAllOnce().map { it.toModel() }
                val duplicates = findDuplicates(clean, all)
                if (duplicates.isNotEmpty()) {
                    return ResultWrapper.Success(SaveMedicationOutcome.DuplicateFound(clean, duplicates))
                }
            }
            val previous = dao.getByIdOnce(clean.id)?.toModel()
            dao.upsert(MedicationEntity.fromModel(clean))
            // Cancela horários antigos antes de reagendar para evitar alarmes órfãos.
            if (previous != null) reminderSync.cancel(previous)
            if (clean.status == MedicationStatus.ATIVO && !clean.asNeeded) {
                reminderSync.schedule(clean)
            }
            ResultWrapper.Success(SaveMedicationOutcome.Saved(clean))
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Não foi possível guardar o medicamento.")
        }
    }

    fun findDuplicates(candidate : Medication, existing : List<Medication>) : List<Medication> =
        existing.filter { it.id != candidate.id && candidate.sameActiveIngredient(it) }

    suspend fun suspendMedication(id : String) : ResultWrapper<Unit> = updateStatus(id, MedicationStatus.SUSPENSO)

    suspend fun resumeMedication(id : String) : ResultWrapper<Unit> = updateStatus(id, MedicationStatus.ATIVO)

    suspend fun finishMedication(id : String) : ResultWrapper<Unit> = updateStatus(id, MedicationStatus.TERMINADO)

    private suspend fun updateStatus(id : String, status : MedicationStatus) : ResultWrapper<Unit> {
        return try {
            val existing = dao.getByIdOnce(id)?.toModel()
                ?: return ResultWrapper.Error("Caixa não encontrada.")
            dao.updateStatus(id, status)
            val updated = existing.copy(status = status)
            if (status == MedicationStatus.ATIVO && !updated.asNeeded) {
                reminderSync.schedule(updated)
            } else {
                reminderSync.cancel(existing)
            }
            ResultWrapper.Success(Unit)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Erro ao atualizar estado da caixa.")
        }
    }

    suspend fun adjustStock(id : String, delta : Int) : ResultWrapper<Int> {
        return try {
            val current = dao.getByIdOnce(id)
                ?: return ResultWrapper.Error("Caixa não encontrada.")
            val next = (current.stockQty + delta).coerceAtLeast(0)
            dao.updateStock(id, next)
            ResultWrapper.Success(next)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Erro ao atualizar reservas.")
        }
    }

    suspend fun setStock(id : String, qty : Int) : ResultWrapper<Int> {
        return try {
            val next = qty.coerceAtLeast(0)
            dao.updateStock(id, next)
            ResultWrapper.Success(next)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Erro ao guardar reservas.")
        }
    }
}
