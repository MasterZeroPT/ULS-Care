package ipca.healthcode.ulscare

import android.app.Application
import dagger.hilt.android.HiltAndroidApp
import ipca.healthcode.ulscare.reminders.NotificationChannels

@HiltAndroidApp
class ULSCareApp : Application() {

    override fun onCreate() {
        super.onCreate()
        installAppCheck(this)
        Speaker.init(this)
        NotificationChannels.ensureCreated(this)
    }
}
