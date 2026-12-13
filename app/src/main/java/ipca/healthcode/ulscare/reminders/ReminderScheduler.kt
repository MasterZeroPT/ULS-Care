package ipca.healthcode.ulscare.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.toMinutesOfDay
import java.util.Calendar
import java.util.TimeZone

// Agenda alarmes diários e adiamentos de 20 minutos via AlarmManager (estilo 03-classes-app.puml).
object ReminderScheduler {

    const val SNOOZE_MINUTES = 20

    fun scheduleAll(
        context : Context,
        medications : List<Medication>,
        nowMillis : Long = System.currentTimeMillis(),
    ) {
        medications.forEach { med ->
            if (med.status == MedicationStatus.ATIVO && !med.asNeeded) {
                schedule(context, med, nowMillis)
            } else {
                cancel(context, med)
            }
        }
    }

    fun schedule(
        context : Context,
        medication : Medication,
        nowMillis : Long = System.currentTimeMillis(),
    ) {
        if (medication.status != MedicationStatus.ATIVO || medication.asNeeded) {
            cancel(context, medication)
            return
        }
        medication.times.forEach { time ->
            val trigger = nextTriggerMillis(nowMillis, time) ?: return@forEach
            scheduleOccurrence(
                context = context,
                medicationId = medication.id,
                medicationName = medication.activeIngredient.ifBlank { medication.name },
                dose = medication.dose,
                time = time,
                triggerAtMillis = trigger,
            )
        }
    }

    fun scheduleOccurrence(
        context : Context,
        medicationId : String,
        medicationName : String,
        dose : String,
        time : String,
        triggerAtMillis : Long,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = alarmPendingIntent(
            context = context,
            medicationId = medicationId,
            medicationName = medicationName,
            dose = dose,
            time = time,
        )
        scheduleExactOrFallback(alarmManager, triggerAtMillis, pi)
    }

    fun snooze20Min(
        context : Context,
        medicationId : String,
        medicationName : String,
        dose : String,
        date : String? = null,
        time : String,
        nowMillis : Long = System.currentTimeMillis(),
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val pi = alarmPendingIntent(
            context = context,
            medicationId = medicationId,
            medicationName = medicationName,
            dose = dose,
            time = time,
            date = date,
            isSnooze = true,
            snoozeSuffix = ":snooze",
        )
        scheduleExactOrFallback(alarmManager, snoozeTriggerMillis(nowMillis), pi)
    }

    fun cancel(context : Context, medication : Medication) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        medication.times.forEach { time ->
            alarmManager.cancel(
                alarmPendingIntent(
                    context = context,
                    medicationId = medication.id,
                    medicationName = medication.activeIngredient,
                    dose = medication.dose,
                    time = time,
                )
            )
            cancelSnooze(context, medication.id, time)
        }
    }

    fun cancelSnooze(context : Context, medicationId : String, time : String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(
            alarmPendingIntent(
                context = context,
                medicationId = medicationId,
                medicationName = "",
                dose = "",
                time = time,
                snoozeSuffix = ":snooze",
            )
        )
    }

    fun canScheduleExactAlarms(context : Context) : Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun hasNotificationPermission(context : Context) : Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun openNotificationSettings(context : Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
        }
        context.startActivity(intent)
    }

    private fun scheduleExactOrFallback(
        alarmManager : AlarmManager,
        triggerAtMillis : Long,
        pendingIntent : PendingIntent,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } else {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } catch (_ : SecurityException) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }
    }

    private fun alarmPendingIntent(
        context : Context,
        medicationId : String,
        medicationName : String,
        dose : String,
        time : String,
        date : String? = null,
        isSnooze : Boolean = false,
        snoozeSuffix : String = "",
    ) : PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ReminderReceiver.ACTION_ALARM
            putExtra(ReminderReceiver.EXTRA_MEDICATION_ID, medicationId)
            putExtra(ReminderReceiver.EXTRA_MEDICATION_NAME, medicationName)
            putExtra(ReminderReceiver.EXTRA_DOSE, dose)
            putExtra(ReminderReceiver.EXTRA_TIME, time)
            if (!date.isNullOrBlank()) putExtra(ReminderReceiver.EXTRA_DATE, date)
            if (isSnooze) putExtra(ReminderReceiver.EXTRA_IS_SNOOZE, true)
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode("$medicationId|$time$snoozeSuffix"),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    // Cálculo puro do próximo disparo na hora local HH:mm (seguro para virada de dia e DST).
    fun nextTriggerMillis(
        nowMillis : Long,
        timeHHmm : String,
        zone : TimeZone = TimeZone.getDefault(),
    ) : Long? {
        val mins = timeHHmm.toMinutesOfDay() ?: return null
        val hour = mins / 60
        val minute = mins % 60
        val cal = Calendar.getInstance(zone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }

    fun snoozeTriggerMillis(nowMillis : Long) : Long =
        nowMillis + SNOOZE_MINUTES * 60_000L

    fun requestCode(key : String) : Int = key.hashCode() and 0x7FFFFFFF
}
