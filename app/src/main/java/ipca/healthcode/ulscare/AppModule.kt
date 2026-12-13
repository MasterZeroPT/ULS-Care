package ipca.healthcode.ulscare

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import ipca.healthcode.ulscare.database.AppDatabase
import ipca.healthcode.ulscare.database.AppointmentDao
import ipca.healthcode.ulscare.database.ChecklistDao
import ipca.healthcode.ulscare.database.DatabaseTransactionRunner
import ipca.healthcode.ulscare.database.IntakeDao
import ipca.healthcode.ulscare.database.MedicationDao
import ipca.healthcode.ulscare.database.QuestionDao
import ipca.healthcode.ulscare.database.RoomTransactionRunner
import ipca.healthcode.ulscare.reminders.AndroidReminderSync
import ipca.healthcode.ulscare.reminders.ReminderSync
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
            corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
            produceFile = { context.preferencesDataStoreFile(SETTINGS_FILE) }
        )
    }

    @Provides
    @Singleton
    fun appDatabase(@ApplicationContext context : Context) : AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun medicationDao(db : AppDatabase) : MedicationDao = db.medicationDao()

    @Provides
    fun intakeDao(db : AppDatabase) : IntakeDao = db.intakeDao()

    @Provides
    fun questionDao(db : AppDatabase) : QuestionDao = db.questionDao()

    @Provides
    fun appointmentDao(db : AppDatabase) : AppointmentDao = db.appointmentDao()

    @Provides
    fun checklistDao(db : AppDatabase) : ChecklistDao = db.checklistDao()

    @Provides
    @Singleton
    fun transactionRunner(db : AppDatabase) : DatabaseTransactionRunner = RoomTransactionRunner(db)

    @Provides
    @Singleton
    fun appClock() : AppClock = SystemAppClock()

    @Provides
    @Singleton
    fun reminderSync(impl : AndroidReminderSync) : ReminderSync = impl

    const val SETTINGS_FILE = "settings"
}
