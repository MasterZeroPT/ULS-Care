package ipca.healthcode.ulscare

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import ipca.healthcode.ulscare.database.AppDatabase
import ipca.healthcode.ulscare.database.AppointmentEntity
import ipca.healthcode.ulscare.database.ChecklistItemEntity
import ipca.healthcode.ulscare.database.IntakeEntity
import ipca.healthcode.ulscare.database.MedicationEntity
import ipca.healthcode.ulscare.database.QuestionEntity
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.ChecklistItem
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.models.Question
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

// Testes de persistência Room em memória (DAOs, TypeConverters, índice único e deleteAll).
@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var db : AppDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun crudConvertersEIndiceUnicoNaBdRoom() = runBlocking {
        val med = Medication(
            id = "m1",
            name = "Metformina · Caixa A",
            activeIngredient = "Metformina",
            strength = "850 mg",
            dose = "1 comp.",
            moments = listOf(DayMoment.MANHA, DayMoment.JANTAR),
            times = listOf("08:00", "20:00"),
            status = MedicationStatus.ATIVO,
            stockQty = 12,
        )
        db.medicationDao().upsert(MedicationEntity.fromModel(med))

        val loadedMed = db.medicationDao().getByIdOnce("m1")?.toModel()
        assertEquals(listOf(DayMoment.MANHA, DayMoment.JANTAR), loadedMed?.moments)
        assertEquals(listOf("08:00", "20:00"), loadedMed?.times)

        // Índice único (medicationId, date, time): segunda inserção substitui a anterior sem duplicar.
        val firstIntake = Intake(
            id = "m1|2026-12-12|08:00",
            medicationId = "m1",
            date = "2026-12-12",
            time = "08:00",
            status = IntakeStatus.NAO_TOMADA,
            reason = "Esquecimento",
        )
        val updatedIntake = firstIntake.copy(
            id = "m1|2026-12-12|08:00#v2",
            status = IntakeStatus.TOMADA,
            reason = "",
        )
        db.intakeDao().upsert(IntakeEntity.fromModel(firstIntake))
        db.intakeDao().upsert(IntakeEntity.fromModel(updatedIntake))

        val dayIntakes = db.intakeDao().observeByDate("2026-12-12").first()
        assertEquals(1, dayIntakes.size)
        assertEquals(IntakeStatus.TOMADA, dayIntakes.single().status)

        // Editar a medicação via @Upsert não pode apagar o histórico de tomas (sem CASCADE).
        db.medicationDao().upsert(MedicationEntity.fromModel(med.copy(dose = "1 comp. ao jantar", stockQty = 20)))
        val afterEditIntakes = db.intakeDao().observeByDate("2026-12-12").first()
        assertEquals(1, afterEditIntakes.size)
        assertEquals(IntakeStatus.TOMADA, afterEditIntakes.single().status)
        assertEquals("1 comp. ao jantar", db.medicationDao().getByIdOnce("m1")?.dose)

        // Consultas, dúvidas e checklists
        db.appointmentDao().upsert(
            AppointmentEntity.fromModel(
                Appointment(id = "a1", title = "Consulta Diabetes", dateText = "15 dez", timeText = "09:30", place = "USF")
            )
        )
        db.questionDao().upsert(
            QuestionEntity.fromModel(Question(id = "q1", text = "Tomar após a refeição?"))
        )
        db.checklistDao().upsert(
            ChecklistItemEntity.fromModel(
                ChecklistItem(listId = ChecklistItem.LIST_PREOP, itemId = "doc_id", checked = true)
            )
        )
        assertEquals(1, db.appointmentDao().getAllOnce().size)
        assertEquals(1, db.questionDao().getAllOnce().size)
        assertTrue(db.checklistDao().observeByList(ChecklistItem.LIST_PREOP).first().single().checked)

        // Cascata de limpeza ao apagar todos os medicamentos
        db.medicationDao().deleteAll()
        assertTrue(db.intakeDao().observeByDate("2026-12-12").first().isEmpty())
    }
}
