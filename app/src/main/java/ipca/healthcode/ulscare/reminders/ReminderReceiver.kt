package ipca.healthcode.ulscare.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import ipca.healthcode.ulscare.MainActivity
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.registerIntake

// Recebe o alarme e mostra a notificação com "Já tomei" e "Adiar 20 min".
class ReminderReceiver : BroadcastReceiver() {

    companion object {
        const val CHANNEL_ID = "lembretes"
        const val ACTION_REMIND = "ipca.healthcode.ulscare.REMIND"
        const val ACTION_TAKEN = "ipca.healthcode.ulscare.TAKEN"
        const val ACTION_SNOOZE = "ipca.healthcode.ulscare.SNOOZE"
        const val EXTRA_MEDICATION_ID = "medicationId"
        const val EXTRA_MEDICATION_NAME = "medicationName"
        const val EXTRA_TIME = "time"
        const val SNOOZE_MINUTES = 20

        fun createChannel(context : Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Lembretes de medicação",
                NotificationManager.IMPORTANCE_HIGH
            )
            channel.description = "Avisos com som e luz à hora de cada toma"
            channel.enableLights(true)
            val manager = context.getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onReceive(context : Context, intent : Intent) {
        val medicationId = intent.getStringExtra(EXTRA_MEDICATION_ID) ?: return
        val medicationName = intent.getStringExtra(EXTRA_MEDICATION_NAME) ?: ""
        val time = intent.getStringExtra(EXTRA_TIME) ?: ""
        val notificationId = "$medicationId$time".hashCode()

        when (intent.action) {
            ACTION_REMIND -> showNotification(context, intent, notificationId, medicationName, time)
            ACTION_TAKEN -> {
                Firebase.auth.currentUser?.let { user ->
                    registerIntake(user.uid, medicationId, medicationName, time, IntakeStatus.TOMADA)
                }
                NotificationManagerCompat.from(context).cancel(notificationId)
            }
            ACTION_SNOOZE -> {
                NotificationManagerCompat.from(context).cancel(notificationId)
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
                val remind = Intent(intent).setAction(ACTION_REMIND)
                alarmManager.set(
                    android.app.AlarmManager.RTC_WAKEUP,
                    System.currentTimeMillis() + SNOOZE_MINUTES * 60_000L,
                    PendingIntent.getBroadcast(
                        context, notificationId + 1, remind,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            }
        }
    }

    private fun showNotification(
        context : Context,
        intent : Intent,
        notificationId : Int,
        medicationName : String,
        time : String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED) {
            return
        }

        val openApp = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val taken = PendingIntent.getBroadcast(
            context, notificationId + 2, Intent(intent).setAction(ACTION_TAKEN),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val snooze = PendingIntent.getBroadcast(
            context, notificationId + 3, Intent(intent).setAction(ACTION_SNOOZE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_medication)
            .setContentTitle("Está na hora · $time")
            .setContentText("$medicationName. Já tomou este medicamento?")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setContentIntent(openApp)
            .addAction(R.drawable.ic_check, "Já tomei", taken)
            .addAction(R.drawable.ic_add, "Adiar $SNOOZE_MINUTES min", snooze)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }
}
