package ipca.healthcode.ulscare

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class ULSCareApp : Application() {

    override fun onCreate() {
        super.onCreate()
        installAppCheck(this)
        Speaker.init(this)
    }
}
