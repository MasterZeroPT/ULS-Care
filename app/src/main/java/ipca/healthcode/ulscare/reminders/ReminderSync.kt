package ipca.healthcode.ulscare.reminders

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.models.Medication
import javax.inject.Inject
import javax.inject.Singleton

// Abstração testável do agendador de alarmes para repositórios e ViewModels.
interface ReminderSync {
    fun scheduleAll(medications : List<Medication>)
    fun schedule(medication : Medication)
    fun cancel(medication : Medication)
    fun snooze20Min(medication : Medication, date : String, time : String)
    fun cancelSnooze(medicationId : String, time : String)
}

@Singleton
class AndroidReminderSync @Inject constructor(
    @ApplicationContext private val context : Context,
    private val clock : AppClock,
) : ReminderSync {

    override fun scheduleAll(medications : List<Medication>) {
        ReminderScheduler.scheduleAll(context, medications, clock.nowMillis())
    }

    override fun schedule(medication : Medication) {
        ReminderScheduler.schedule(context, medication, clock.nowMillis())
    }

    override fun cancel(medication : Medication) {
        ReminderScheduler.cancel(context, medication)
    }

    override fun snooze20Min(medication : Medication, date : String, time : String) {
        ReminderScheduler.snooze20Min(
            context = context,
            medicationId = medication.id,
            medicationName = medication.activeIngredient.ifBlank { medication.name },
            dose = medication.dose,
            date = date,
            time = time,
            nowMillis = clock.nowMillis(),
        )
    }

    override fun cancelSnooze(medicationId : String, time : String) {
        ReminderScheduler.cancelSnooze(context, medicationId, time)
    }
}
