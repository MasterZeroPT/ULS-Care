package ipca.healthcode.ulscare.reminders

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import dagger.hilt.android.AndroidEntryPoint
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.MainActivity
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.database.IntakeDao
import ipca.healthcode.ulscare.database.MedicationDao
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.repositories.IntakeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

// Recebe alarmes e ações rápidas («Já tomei» / «Adiar 20 min») das notificações de medicação.
@AndroidEntryPoint
class ReminderReceiver : BroadcastReceiver() {

    @Inject lateinit var medicationDao : MedicationDao
    @Inject lateinit var intakeDao : IntakeDao
    @Inject lateinit var intakeRepository : IntakeRepository
    @Inject lateinit var clock : AppClock

    override fun onReceive(context : Context, intent : Intent) {
        val action = intent.action ?: return
        val medId = intent.getStringExtra(EXTRA_MEDICATION_ID) ?: return
        val time = intent.getStringExtra(EXTRA_TIME) ?: return
        val medName = intent.getStringExtra(EXTRA_MEDICATION_NAME).orEmpty()
        val dose = intent.getStringExtra(EXTRA_DOSE).orEmpty()
        val doseDate = intent.getStringExtra(EXTRA_DATE)?.takeIf { it.isNotBlank() } ?: clock.todayDate()
        val isSnooze = intent.getBooleanExtra(EXTRA_IS_SNOOZE, false)

        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                when (action) {
                    ACTION_ALARM -> handleAlarm(context, medId, medName, dose, doseDate, time, isSnooze)
                    ACTION_TAKE_DOSE -> handleTake(context, medId, doseDate, time)
                    ACTION_SNOOZE_DOSE -> handleSnooze(context, medId, medName, dose, doseDate, time)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handleAlarm(
        context : Context,
        medId : String,
        fallbackName : String,
        fallbackDose : String,
        doseDate : String,
        time : String,
        isSnooze : Boolean,
    ) {
        val med = medicationDao.getByIdOnce(medId)?.toModel() ?: return
        if (med.status != MedicationStatus.ATIVO || med.asNeeded || time !in med.times) return

        // Reagenda o alarme do dia seguinte apenas no disparo diário (no snooze o dia seguinte já está agendado).
        if (!isSnooze) {
            val nextDayMillis = ReminderScheduler.nextTriggerMillis(clock.nowMillis() + 60_000L, time)
            if (nextDayMillis != null) {
                ReminderScheduler.scheduleOccurrence(
                    context = context,
                    medicationId = med.id,
                    medicationName = med.activeIngredient.ifBlank { med.name },
                    dose = med.dose,
                    time = time,
                    triggerAtMillis = nextDayMillis,
                )
            }
        }

        if (intakeDao.getByKeyOnce(medId, doseDate, time) != null) return

        showNotification(
            context = context,
            medId = medId,
            medName = med.activeIngredient.ifBlank { fallbackName.ifBlank { med.name } },
            dose = med.dose.ifBlank { fallbackDose },
            doseDate = doseDate,
            time = time,
        )
    }

    private suspend fun handleTake(context : Context, medId : String, doseDate : String, time : String) {
        val med = medicationDao.getByIdOnce(medId)?.toModel()
        if (med == null || med.status != MedicationStatus.ATIVO || med.asNeeded || time !in med.times) {
            cancelNotification(context, medId, time)
            return
        }
        intakeRepository.register(
            medicationId = medId,
            date = doseDate,
            time = time,
            status = IntakeStatus.TOMADA,
            registeredBy = "Notificação",
        )
        cancelNotification(context, medId, time)
    }

    private suspend fun handleSnooze(
        context : Context,
        medId : String,
        @Suppress("UNUSED_PARAMETER") medName : String,
        @Suppress("UNUSED_PARAMETER") dose : String,
        doseDate : String,
        time : String,
    ) {
        val med = medicationDao.getByIdOnce(medId)?.toModel()
        if (med == null ||
            med.status != MedicationStatus.ATIVO ||
            med.asNeeded ||
            time !in med.times ||
            intakeDao.getByKeyOnce(medId, doseDate, time) != null
        ) {
            cancelNotification(context, medId, time)
            return
        }
        intakeRepository.snooze20Min(medicationId = medId, date = doseDate, time = time)
        cancelNotification(context, medId, time)
    }

    private fun showNotification(
        context : Context,
        medId : String,
        medName : String,
        dose : String,
        doseDate : String,
        time : String,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        NotificationChannels.ensureCreated(context)

        val openApp = PendingIntent.getActivity(
            context,
            ReminderScheduler.requestCode("open|$medId|$time"),
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_MEDICATION_ID, medId)
                putExtra(EXTRA_DATE, doseDate)
                putExtra(EXTRA_TIME, time)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val takePi = actionPendingIntent(context, ACTION_TAKE_DOSE, medId, medName, dose, doseDate, time, 1)
        val snoozePi = actionPendingIntent(context, ACTION_SNOOZE_DOSE, medId, medName, dose, doseDate, time, 2)

        // RGPD: no ecrã bloqueado não mostra o nome do medicamento.
        val publicNotification = NotificationCompat.Builder(context, NotificationChannels.DOSES_CHANNEL_ID)
            .setSmallIcon(R.drawable.ph_pill_fill)
            .setContentTitle("Lembrete de medicação")
            .setContentText("Tem um aviso de toma pendente.")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        val notification = NotificationCompat.Builder(context, NotificationChannels.DOSES_CHANNEL_ID)
            .setSmallIcon(R.drawable.ph_pill_fill)
            .setContentTitle("Hora da medicação · $time")
            .setContentText("$medName · $dose")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)
            .setPublicVersion(publicNotification)
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .addAction(R.drawable.ph_check_bold, "Já tomei", takePi)
            .addAction(R.drawable.ph_clock_fill, "Adiar 20 min", snoozePi)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId(medId, time), notification)
    }

    private fun actionPendingIntent(
        context : Context,
        action : String,
        medId : String,
        medName : String,
        dose : String,
        doseDate : String,
        time : String,
        salt : Int,
    ) : PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            this.action = action
            putExtra(EXTRA_MEDICATION_ID, medId)
            putExtra(EXTRA_MEDICATION_NAME, medName)
            putExtra(EXTRA_DOSE, dose)
            putExtra(EXTRA_DATE, doseDate)
            putExtra(EXTRA_TIME, time)
        }
        return PendingIntent.getBroadcast(
            context,
            ReminderScheduler.requestCode("$action|$medId|$time|$salt"),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun cancelNotification(context : Context, medId : String, time : String) {
        NotificationManagerCompat.from(context).cancel(notificationId(medId, time))
    }

    companion object {
        const val ACTION_ALARM = "ipca.healthcode.ulscare.ACTION_REMINDER_ALARM"
        const val ACTION_TAKE_DOSE = "ipca.healthcode.ulscare.ACTION_TAKE_DOSE"
        const val ACTION_SNOOZE_DOSE = "ipca.healthcode.ulscare.ACTION_SNOOZE_DOSE"

        const val EXTRA_MEDICATION_ID = "medication_id"
        const val EXTRA_MEDICATION_NAME = "medication_name"
        const val EXTRA_DOSE = "dose"
        const val EXTRA_DATE = "date"
        const val EXTRA_TIME = "time"
        const val EXTRA_IS_SNOOZE = "is_snooze"

        fun notificationId(medId : String, time : String) : Int =
            ReminderScheduler.requestCode("notif|$medId|$time")
    }
}
