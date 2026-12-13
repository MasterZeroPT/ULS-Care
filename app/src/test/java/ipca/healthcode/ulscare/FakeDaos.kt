package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.database.DatabaseTransactionRunner
import ipca.healthcode.ulscare.database.IntakeDao
import ipca.healthcode.ulscare.database.IntakeEntity
import ipca.healthcode.ulscare.database.MedicationDao
import ipca.healthcode.ulscare.database.MedicationEntity
import ipca.healthcode.ulscare.database.QuestionDao
import ipca.healthcode.ulscare.database.QuestionEntity
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.reminders.ReminderSync
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeClock(initialNow : Long = 1_763_755_200_000L) : AppClock {
    private val ticks = MutableStateFlow(initialNow)

    var now : Long
        get() = ticks.value
        set(value) {
            ticks.value = value
        }

    override fun nowMillis() : Long = ticks.value

    override fun minuteTicks() : Flow<Long> = ticks
}

class FakeMedicationDao : MedicationDao {
    private val state = MutableStateFlow<List<MedicationEntity>>(emptyList())

    override fun observeAll() : Flow<List<MedicationEntity>> = state

    override fun observeById(id : String) : Flow<MedicationEntity?> =
        state.map { list -> list.find { it.id == id } }

    override suspend fun getAllOnce() : List<MedicationEntity> = state.value

    override suspend fun getByIdOnce(id : String) : MedicationEntity? =
        state.value.find { it.id == id }

    override suspend fun upsert(entity : MedicationEntity) {
        val next = state.value.filterNot { it.id == entity.id } + entity
        state.value = next.sortedBy { it.createdAt }
    }

    override suspend fun upsertAll(entities : List<MedicationEntity>) {
        val map = state.value.associateBy { it.id }.toMutableMap()
        entities.forEach { map[it.id] = it }
        state.value = map.values.sortedBy { it.createdAt }
    }

    override suspend fun updateStatus(id : String, status : MedicationStatus) {
        state.value = state.value.map { if (it.id == id) it.copy(status = status) else it }
    }

    override suspend fun updateStock(id : String, qty : Int) {
        state.value = state.value.map { if (it.id == id) it.copy(stockQty = qty) else it }
    }

    override suspend fun deleteAll() {
        state.value = emptyList()
    }
}

class FakeIntakeDao : IntakeDao {
    private val state = MutableStateFlow<List<IntakeEntity>>(emptyList())

    override fun observeByDate(date : String) : Flow<List<IntakeEntity>> =
        state.map { list -> list.filter { it.date == date }.sortedBy { it.time } }

    override fun observeByMedication(medicationId : String) : Flow<List<IntakeEntity>> =
        state.map { list -> list.filter { it.medicationId == medicationId } }

    override fun observeFromDate(fromDate : String) : Flow<List<IntakeEntity>> =
        state.map { list -> list.filter { it.date >= fromDate } }

    override suspend fun getByKeyOnce(medicationId : String, date : String, time : String) : IntakeEntity? =
        state.value.find { it.medicationId == medicationId && it.date == date && it.time == time }

    override suspend fun upsert(entity : IntakeEntity) {
        val next = state.value.filterNot {
            it.medicationId == entity.medicationId && it.date == entity.date && it.time == entity.time
        } + entity
        state.value = next
    }

    override suspend fun upsertAll(entities : List<IntakeEntity>) {
        entities.forEach { upsert(it) }
    }

    override suspend fun deleteByKey(medicationId : String, date : String, time : String) {
        state.value = state.value.filterNot {
            it.medicationId == medicationId && it.date == date && it.time == time
        }
    }

    override suspend fun deleteAll() {
        state.value = emptyList()
    }
}

class FakeQuestionDao : QuestionDao {
    private val state = MutableStateFlow<List<QuestionEntity>>(emptyList())

    override fun observeAll() : Flow<List<QuestionEntity>> = state

    override suspend fun getAllOnce() : List<QuestionEntity> = state.value

    override suspend fun upsert(entity : QuestionEntity) {
        state.value = state.value.filterNot { it.id == entity.id } + entity
    }

    override suspend fun upsertAll(entities : List<QuestionEntity>) {
        entities.forEach { upsert(it) }
    }

    override suspend fun setDone(id : String, done : Boolean) {
        state.value = state.value.map { if (it.id == id) it.copy(done = done) else it }
    }

    override suspend fun deleteById(id : String) {
        state.value = state.value.filterNot { it.id == id }
    }

    override suspend fun deleteAll() {
        state.value = emptyList()
    }
}

class FakeTransactionRunner : DatabaseTransactionRunner {
    override suspend fun <T> runInTransaction(block : suspend () -> T) : T = block()
}

class FakeReminderSync : ReminderSync {
    val scheduled = mutableListOf<Medication>()
    val cancelled = mutableListOf<Medication>()
    val snoozed = mutableListOf<Pair<String, String>>()
    val snoozedDates = mutableListOf<String>()
    val cancelledSnoozes = mutableListOf<Pair<String, String>>()
    val scheduleAllCalls = mutableListOf<List<Medication>>()

    override fun scheduleAll(medications : List<Medication>) {
        scheduleAllCalls += medications
    }

    override fun schedule(medication : Medication) {
        scheduled += medication
    }

    override fun cancel(medication : Medication) {
        cancelled += medication
    }

    override fun snooze20Min(medication : Medication, date : String, time : String) {
        snoozed += medication.id to time
        snoozedDates += date
    }

    override fun cancelSnooze(medicationId : String, time : String) {
        cancelledSnoozes += medicationId to time
    }
}

class FakeAppointmentDao : ipca.healthcode.ulscare.database.AppointmentDao {
    private val state = MutableStateFlow<List<ipca.healthcode.ulscare.database.AppointmentEntity>>(emptyList())

    override fun observeAll() : Flow<List<ipca.healthcode.ulscare.database.AppointmentEntity>> = state

    override fun observeById(id : String) : Flow<ipca.healthcode.ulscare.database.AppointmentEntity?> =
        state.map { list -> list.find { it.id == id } }

    override suspend fun getAllOnce() : List<ipca.healthcode.ulscare.database.AppointmentEntity> = state.value

    override suspend fun upsert(entity : ipca.healthcode.ulscare.database.AppointmentEntity) {
        state.value = state.value.filterNot { it.id == entity.id } + entity
    }

    override suspend fun upsertAll(entities : List<ipca.healthcode.ulscare.database.AppointmentEntity>) {
        entities.forEach { upsert(it) }
    }

    override suspend fun deleteById(id : String) {
        state.value = state.value.filterNot { it.id == id }
    }

    override suspend fun deleteAll() {
        state.value = emptyList()
    }
}
