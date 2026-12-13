package ipca.healthcode.ulscare.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ChecklistDao {

    @Query("SELECT * FROM checklist_items WHERE listId = :listId")
    fun observeByList(listId : String) : Flow<List<ChecklistItemEntity>>

    @Query("SELECT * FROM checklist_items")
    fun observeAll() : Flow<List<ChecklistItemEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity : ChecklistItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities : List<ChecklistItemEntity>)

    @Query("DELETE FROM checklist_items")
    suspend fun deleteAll()
}
