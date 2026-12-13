package ipca.healthcode.ulscare.reminders

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import dagger.hilt.android.AndroidEntryPoint
import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.repositories.MedicationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

// Reagenda os lembretes ativos no arranque, mudança de hora/fuso ou alteração da permissão de alarme.
@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {

    @Inject lateinit var medicationRepository : MedicationRepository
    @Inject lateinit var clock : AppClock

    override fun onReceive(context : Context, intent : Intent) {
        val action = intent.action ?: return
        if (!isHandledAction(action)) return
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                val meds = medicationRepository.getActiveOnce()
                ReminderScheduler.scheduleAll(context, meds, clock.nowMillis())
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        private val BASE_HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
        )

        private fun isHandledAction(action : String) : Boolean {
            if (action in BASE_HANDLED_ACTIONS) return true
            return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        }
    }
}
