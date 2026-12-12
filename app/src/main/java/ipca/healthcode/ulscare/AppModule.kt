package ipca.healthcode.ulscare

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun firestore() : FirebaseFirestore {
        val db = FirebaseFirestore.getInstance()
        return db
    }

    @Provides
    @Singleton
    fun auth() : FirebaseAuth = FirebaseAuth.getInstance()

    @Provides
    @Singleton
    fun settingsDataStore(@ApplicationContext context : Context) : DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile(SETTINGS_FILE) }
        )
    }

    const val SETTINGS_FILE = "settings"
}
