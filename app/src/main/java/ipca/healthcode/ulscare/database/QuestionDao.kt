package ipca.healthcode.ulscare.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {

    @Query("SELECT * FROM questions ORDER BY done ASC, createdAt DESC")
    fun observeAll() : Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions ORDER BY done ASC, createdAt DESC")
    suspend fun getAllOnce() : List<QuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity : QuestionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities : List<QuestionEntity>)

    @Query("UPDATE questions SET done = :done WHERE id = :id")
    suspend fun setDone(id : String, done : Boolean)

    @Query("DELETE FROM questions WHERE id = :id")
    suspend fun deleteById(id : String)

    @Query("DELETE FROM questions")
    suspend fun deleteAll()
}
