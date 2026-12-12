package ipca.healthcode.ulscare

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ipca.healthcode.ulscare.database.AppDatabase
import ipca.healthcode.ulscare.database.AppointmentEntity
import ipca.healthcode.ulscare.database.ChecklistItemEntity
import ipca.healthcode.ulscare.database.IntakeEntity
import ipca.healthcode.ulscare.database.MedicationEntity
import ipca.healthcode.ulscare.database.QuestionEntity
import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.reminders.ReminderSync
import ipca.healthcode.ulscare.repositories.DemoDataRepository
import ipca.healthcode.ulscare.repositories.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var db : AppDatabase
    private lateinit var scope : CoroutineScope
    private lateinit var storeFile : File

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        storeFile = File(context.cacheDir, "db_test_${System.nanoTime()}.preferences_pb")
    }

    @After
    fun tearDown() {
        db.close()
        scope.cancel()
        storeFile.delete()
    }

    @Test
    fun seedEConversoresFuncionamNoRoom() = runBlocking {
        val now = 1_763_755_200_000L
        val today = "2026-11-21"
        val meds = Seed.medications(now)
        db.medicationDao().upsertAll(meds.map(MedicationEntity::fromModel))
        db.intakeDao().upsertAll(Seed.intakes(today, listOf("2026-11-20"), now).map(IntakeEntity::fromModel))
        db.questionDao().upsertAll(Seed.questions(now).map(QuestionEntity::fromModel))
        db.appointmentDao().upsertAll(Seed.appointments(now).map(AppointmentEntity::fromModel))
        db.checklistDao().upsertAll(Seed.checklistItems().map(ChecklistItemEntity::fromModel))

        val loadedMeds = db.medicationDao().observeAll().first().map { it.toModel() }
        assertEquals(3, loadedMeds.size)
        assertEquals(listOf("08:00", "20:00"), loadedMeds.first().times)
        assertEquals(MedicationStatus.ATIVO, loadedMeds.first().status)
        assertTrue(loadedMeds.last().asNeeded)

        val todayIntakes = db.intakeDao().observeByDate(today).first()
        assertEquals(1, todayIntakes.size)
        assertEquals(IntakeStatus.TOMADA, todayIntakes.first().status)

        assertEquals(2, db.questionDao().observeAll().first().size)
        assertEquals(1, db.appointmentDao().observeAll().first().size)
        assertEquals(4, db.checklistDao().observeByList("consult").first().size)
    }

    @Test
    fun seedIdempotenteDoAdultoAgendaAlarmesSoNoAdulto() = runBlocking {
        val store = PreferenceDataStoreFactory.create(scope = scope, produceFile = { storeFile })
        val settingsRepo = SettingsRepository(store)
        val clock = object : AppClock {
            override fun nowMillis() : Long = 1_763_755_200_000L
        }
        val scheduledBatches = mutableListOf<List<Medication>>()
        val cancelledMeds = mutableListOf<Medication>()
        val fakeSync = object : ReminderSync {
            override fun scheduleAll(medications : List<Medication>) { scheduledBatches += medications }
            override fun schedule(medication : Medication) {}
            override fun cancel(medication : Medication) { cancelledMeds += medication }
            override fun snooze20Min(medication : Medication, time : String) {}
            override fun cancelSnooze(medicationId : String, time : String) {}
        }
        val demoRepo = DemoDataRepository(db, settingsRepo, clock, fakeSync)

        assertFalse(demoRepo.ensureAdultSeedIfNeeded(Profile.SENIOR))
        assertTrue(scheduledBatches.isEmpty())

        assertTrue(demoRepo.ensureAdultSeedIfNeeded(Profile.ADULTO))
        assertEquals(1, scheduledBatches.size)
        assertEquals(3, scheduledBatches.first().size)

        // Segunda chamada é idempotente
        assertFalse(demoRepo.ensureAdultSeedIfNeeded(Profile.ADULTO))
        assertEquals(1, scheduledBatches.size)

        demoRepo.clearAllData()
        assertEquals(3, cancelledMeds.size)
        assertTrue(db.medicationDao().getAllOnce().isEmpty())
    }
}
