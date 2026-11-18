package ipca.healthcode.ulscare.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.toMinutesOfDay
import java.util.Calendar

// Agenda um alarme diário por cada hora de cada medicamento ativo.
// Os alarmes ficam no telemóvel: funcionam sem Internet.
object ReminderScheduler {

    fun scheduleAll(context : Context, medications : List<Medication>) {
        medications.forEach { medication ->
            medication.times?.forEach { time ->
                schedule(context, medication, time)
            }
        }
    }

    fun schedule(context : Context, medication : Medication, time : String) {
        val minutes = time.toMinutesOfDay() ?: return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, minutes / 60)
        calendar.set(Calendar.MINUTE, minutes % 60)
        calendar.set(Calendar.SECOND, 0)
        if (calendar.timeInMillis <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent(context, medication, time)
        )
    }

    fun cancel(context : Context, medication : Medication, time : String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent(context, medication, time))
    }

    private fun pendingIntent(context : Context, medication : Medication, time : String) : PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_REMIND
            putExtra(ReminderReceiver.EXTRA_MEDICATION_ID, medication.id)
            putExtra(ReminderReceiver.EXTRA_MEDICATION_NAME, medication.name)
            putExtra(ReminderReceiver.EXTRA_TIME, time)
        }
        return PendingIntent.getBroadcast(
            context,
            "${medication.id}$time".hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
