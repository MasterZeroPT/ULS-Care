package ipca.healthcode.ulscare.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface IntakeDao {

    @Query("SELECT * FROM intakes WHERE date = :date ORDER BY time ASC")
    fun observeByDate(date : String) : Flow<List<IntakeEntity>>

    @Query("SELECT * FROM intakes WHERE medicationId = :medicationId ORDER BY date DESC, time DESC")
    fun observeByMedication(medicationId : String) : Flow<List<IntakeEntity>>

    @Query("SELECT * FROM intakes WHERE date >= :fromDate ORDER BY date ASC, time ASC")
    fun observeFromDate(fromDate : String) : Flow<List<IntakeEntity>>

    @Query("SELECT * FROM intakes WHERE medicationId = :medicationId AND date = :date AND time = :time LIMIT 1")
    suspend fun getByKeyOnce(medicationId : String, date : String, time : String) : IntakeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity : IntakeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities : List<IntakeEntity>)

    @Query("DELETE FROM intakes WHERE medicationId = :medicationId AND date = :date AND time = :time")
    suspend fun deleteByKey(medicationId : String, date : String, time : String)

    @Query("DELETE FROM intakes")
    suspend fun deleteAll()
}
