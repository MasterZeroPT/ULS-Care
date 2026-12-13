package ipca.healthcode.ulscare.repositories

import androidx.room.withTransaction
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.database.AppDatabase
import ipca.healthcode.ulscare.database.AppointmentEntity
import ipca.healthcode.ulscare.database.ChecklistItemEntity
import ipca.healthcode.ulscare.database.IntakeEntity
import ipca.healthcode.ulscare.database.MedicationEntity
import ipca.healthcode.ulscare.database.QuestionEntity
import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.reminders.ReminderSync
import javax.inject.Inject
import javax.inject.Singleton

// Pré-população determinística do perfil Adulto (Ricardo) e opções de reposição/limpeza.
@Singleton
class DemoDataRepository @Inject constructor(
    private val db : AppDatabase,
    private val settingsRepository : SettingsRepository,
    private val clock : AppClock,
    private val reminderSync : ReminderSync,
) {
    // Semeia apenas no 1.º acesso ao perfil Adulto para não afetar Sénior nem testes de arranque.
    suspend fun ensureAdultSeedIfNeeded(profile : Profile) : Boolean {
        if (profile != Profile.ADULTO) return false
        if (settingsRepository.isDemoSeeded()) return false
        if (db.medicationDao().getAllOnce().isNotEmpty()) {
            settingsRepository.setDemoSeeded(true)
            return false
        }
        val meds = insertSeed()
        settingsRepository.setDemoSeeded(true)
        reminderSync.scheduleAll(meds)
        return true
    }

    suspend fun resetDemo() {
        val old = db.medicationDao().getAllOnce().map { it.toModel() }
        old.forEach { reminderSync.cancel(it) }
        clearTables()
        val meds = insertSeed()
        settingsRepository.clearSnoozes()
        settingsRepository.setDemoSeeded(true)
        reminderSync.scheduleAll(meds)
    }

    suspend fun clearAllData() {
        val old = db.medicationDao().getAllOnce().map { it.toModel() }
        old.forEach { reminderSync.cancel(it) }
        clearTables()
        settingsRepository.clearSnoozes()
        settingsRepository.setAllergiesNote("")
        settingsRepository.setSupplementsNote("")
        settingsRepository.setDemoSeeded(true)
    }

    private suspend fun clearTables() {
        db.withTransaction {
            db.intakeDao().deleteAll()
            db.medicationDao().deleteAll()
            db.questionDao().deleteAll()
            db.appointmentDao().deleteAll()
            db.checklistDao().deleteAll()
        }
    }

    private suspend fun insertSeed() : List<ipca.healthcode.ulscare.models.Medication> {
        val now = clock.nowMillis()
        val today = clock.todayDate()
        val pastDates = clock.pastDates(5)
        val meds = Seed.medications(now)
        db.withTransaction {
            db.medicationDao().upsertAll(meds.map(MedicationEntity::fromModel))
            db.intakeDao().upsertAll(Seed.intakes(today, pastDates, now).map(IntakeEntity::fromModel))
            db.questionDao().upsertAll(Seed.questions(now).map(QuestionEntity::fromModel))
            db.appointmentDao().upsertAll(Seed.appointments(now).map(AppointmentEntity::fromModel))
            db.checklistDao().upsertAll(Seed.checklistItems().map(ChecklistItemEntity::fromModel))
        }
        settingsRepository.setAllergiesNote(Seed.DEMO_ALLERGIES)
        settingsRepository.setSupplementsNote(Seed.demoSupplements.joinToString(", "))
        return meds
    }
}
