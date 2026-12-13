package ipca.healthcode.ulscare.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        MedicationEntity::class,
        IntakeEntity::class,
        QuestionEntity::class,
        AppointmentEntity::class,
        ChecklistItemEntity::class,
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicationDao() : MedicationDao
    abstract fun intakeDao() : IntakeDao
    abstract fun questionDao() : QuestionDao
    abstract fun appointmentDao() : AppointmentDao
    abstract fun checklistDao() : ChecklistDao

    companion object {
        const val DATABASE_NAME = "ulscare.db"
    }
}
