package ipca.healthcode.ulscare.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import ipca.healthcode.ulscare.models.MedicationStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicationDao {

    @Query("SELECT * FROM medications ORDER BY createdAt ASC")
    fun observeAll() : Flow<List<MedicationEntity>>

    @Query("SELECT * FROM medications WHERE id = :id LIMIT 1")
    fun observeById(id : String) : Flow<MedicationEntity?>

    @Query("SELECT * FROM medications ORDER BY createdAt ASC")
    suspend fun getAllOnce() : List<MedicationEntity>

    @Query("SELECT * FROM medications WHERE id = :id LIMIT 1")
    suspend fun getByIdOnce(id : String) : MedicationEntity?

    // @Upsert faz UPDATE em conflito sem disparar DELETE + CASCADE nas tomas (intakes).
    @Upsert
    suspend fun upsert(entity : MedicationEntity)

    @Upsert
    suspend fun upsertAll(entities : List<MedicationEntity>)

    @Query("UPDATE medications SET status = :status WHERE id = :id")
    suspend fun updateStatus(id : String, status : MedicationStatus)

    @Query("UPDATE medications SET stockQty = :qty WHERE id = :id")
    suspend fun updateStock(id : String, qty : Int)

    @Query("DELETE FROM medications")
    suspend fun deleteAll()
}
