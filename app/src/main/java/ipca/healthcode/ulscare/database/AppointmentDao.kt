package ipca.healthcode.ulscare.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppointmentDao {

    @Query("SELECT * FROM appointments ORDER BY createdAt ASC")
    fun observeAll() : Flow<List<AppointmentEntity>>

    @Query("SELECT * FROM appointments WHERE id = :id LIMIT 1")
    fun observeById(id : String) : Flow<AppointmentEntity?>

    @Query("SELECT * FROM appointments ORDER BY createdAt ASC")
    suspend fun getAllOnce() : List<AppointmentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity : AppointmentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities : List<AppointmentEntity>)

    @Query("DELETE FROM appointments WHERE id = :id")
    suspend fun deleteById(id : String)

    @Query("DELETE FROM appointments")
    suspend fun deleteAll()
}
