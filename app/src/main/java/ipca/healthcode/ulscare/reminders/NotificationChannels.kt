package ipca.healthcode.ulscare.reminders

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

object NotificationChannels {

    const val DOSES_CHANNEL_ID = "reminders_doses"

    fun ensureCreated(context : Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        if (manager.getNotificationChannel(DOSES_CHANNEL_ID) != null) return

        val channel = NotificationChannel(
            DOSES_CHANNEL_ID,
            "Lembretes de medicação",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Avisos na hora de tomar os seus medicamentos"
            enableLights(true)
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }
}
