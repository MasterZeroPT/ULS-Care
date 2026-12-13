package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.database.DatabaseTransactionRunner
import ipca.healthcode.ulscare.database.IntakeDao
import ipca.healthcode.ulscare.database.IntakeEntity
import ipca.healthcode.ulscare.database.MedicationDao
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.reminders.ReminderSync
import ipca.healthcode.ulscare.toMinutesOfDay
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class IntakeRepository @Inject constructor(
    private val medicationDao : MedicationDao,
    private val intakeDao : IntakeDao,
    private val settingsRepository : SettingsRepository,
    private val clock : AppClock,
    private val reminderSync : ReminderSync,
    private val transactionRunner : DatabaseTransactionRunner,
) {
    fun observeTodayDoses() : Flow<List<DoseOccurrence>> =
        clock.minuteTicks()
            .map { clock.dateKey(it) }
            .distinctUntilChanged()
            .flatMapLatest { date -> observeDosesForDate(date) }

    fun observeDosesForDate(date : String) : Flow<List<DoseOccurrence>> {
        return combine(
            medicationDao.observeAll(),
            intakeDao.observeByDate(date),
            settingsRepository.snoozedDoses,
            clock.minuteTicks(),
        ) { medEntities, intakeEntities, snoozes, nowMillis ->
            val meds = medEntities.map { it.toModel() }.filter {
                it.status == MedicationStatus.ATIVO && !it.asNeeded
            }
            val intakeByKey = intakeEntities.associateBy {
                Intake.key(it.medicationId, it.date, it.time)
            }
            buildOccurrences(meds, date, intakeByKey.mapValues { it.value.toModel() }, snoozes, nowMillis)
        }
    }

    fun observeFromDate(fromDate : String) : Flow<List<Intake>> =
        intakeDao.observeFromDate(fromDate).map { rows -> rows.map { it.toModel() } }

    fun observeByMedication(medicationId : String) : Flow<List<Intake>> =
        intakeDao.observeByMedication(medicationId).map { rows -> rows.map { it.toModel() } }

    suspend fun register(
        medicationId : String,
        date : String = clock.todayDate(),
        time : String,
        status : IntakeStatus,
        reason : String = "",
        registeredBy : String = "Utente",
    ) : ResultWrapper<Intake> {
        return try {
            val key = Intake.key(medicationId, date, time)
            val wasNotDeducted = settingsRepository.isStockNotDeducted(key)
            val entry = Intake(
                id = key,
                medicationId = medicationId,
                date = date,
                time = time,
                status = status,
                reason = reason,
                registeredBy = registeredBy,
                registeredAt = clock.nowMillis(),
            )
            // Grava toma e atualiza stock numa transação atómica, sem gerar unidades fantasma quando stock == 0.
            val nextNotDeducted = transactionRunner.runInTransaction {
                val previous = intakeDao.getByKeyOnce(medicationId, date, time)
                intakeDao.upsert(IntakeEntity.fromModel(entry))
                val med = medicationDao.getByIdOnce(medicationId)
                if (med != null) {
                    val wasTaken = previous?.status == IntakeStatus.TOMADA
                    val nowTaken = status == IntakeStatus.TOMADA
                    when {
                        !wasTaken && nowTaken && med.stockQty > 0 -> {
                            medicationDao.updateStock(medicationId, med.stockQty - 1)
                            false
                        }
                        !wasTaken && nowTaken -> true
                        wasTaken && !nowTaken -> {
                            if (!wasNotDeducted) {
                                medicationDao.updateStock(medicationId, med.stockQty + 1)
                            }
                            false
                        }
                        else -> wasNotDeducted
                    }
                } else {
                    false
                }
            }
            settingsRepository.setStockNotDeducted(key, nextNotDeducted)
            settingsRepository.setSnoozed(key, null)
            reminderSync.cancelSnooze(medicationId, time)
            ResultWrapper.Success(entry)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Não foi possível registar a toma.")
        }
    }

    suspend fun undo(
        medicationId : String,
        date : String = clock.todayDate(),
        time : String,
    ) : ResultWrapper<Unit> {
        return try {
            val key = Intake.key(medicationId, date, time)
            val wasNotDeducted = settingsRepository.isStockNotDeducted(key)
            transactionRunner.runInTransaction {
                val previous = intakeDao.getByKeyOnce(medicationId, date, time)
                intakeDao.deleteByKey(medicationId, date, time)
                if (previous?.status == IntakeStatus.TOMADA && !wasNotDeducted) {
                    val med = medicationDao.getByIdOnce(medicationId)
                    if (med != null) {
                        medicationDao.updateStock(medicationId, med.stockQty + 1)
                    }
                }
            }
            settingsRepository.setStockNotDeducted(key, false)
            reminderSync.cancelSnooze(medicationId, time)
            ResultWrapper.Success(Unit)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Não foi possível desfazer o registo.")
        }
    }

    suspend fun snooze20Min(
        medicationId : String,
        date : String = clock.todayDate(),
        time : String,
    ) {
        val med = medicationDao.getByIdOnce(medicationId)?.toModel() ?: return
        if (med.status != MedicationStatus.ATIVO || med.asNeeded || time !in med.times) return
        val key = Intake.key(medicationId, date, time)
        settingsRepository.setSnoozed(key, clock.nowMillis() + SNOOZE_MILLIS)
        reminderSync.snooze20Min(med, date, time)
    }

    companion object {
        const val SNOOZE_MINUTES = 20
        const val SNOOZE_MILLIS = SNOOZE_MINUTES * 60_000L

        fun buildOccurrences(
            activeMeds : List<Medication>,
            date : String,
            intakesByKey : Map<String, Intake>,
            snoozes : Map<String, Long>,
            nowMillis : Long,
        ) : List<DoseOccurrence> {
            return activeMeds.flatMap { med ->
                med.times.map { time ->
                    val key = Intake.key(med.id, date, time)
                    val snoozeUntil = snoozes[key]?.takeIf { it > nowMillis }
                    DoseOccurrence(
                        medication = med,
                        date = date,
                        time = time,
                        intake = intakesByKey[key],
                        snoozedUntilMillis = snoozeUntil,
                    )
                }
            }.sortedWith(compareBy({ it.time }, { it.medication.name }))
        }

        // Seleciona a próxima toma pendente (a partir de agora, senão a mais recente em atraso, senão a última registada).
        fun nextDose(doses : List<DoseOccurrence>, nowMinutes : Int) : DoseOccurrence? {
            if (doses.isEmpty()) return null
            val pending = doses.filter { it.intake == null }
            val upcoming = pending.firstOrNull { (it.time.toMinutesOfDay() ?: 0) >= nowMinutes }
            return upcoming ?: pending.firstOrNull() ?: doses.lastOrNull()
        }
    }
}
