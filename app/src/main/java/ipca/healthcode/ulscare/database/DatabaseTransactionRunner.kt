package ipca.healthcode.ulscare.database

import androidx.room.withTransaction

// Executa operações compostas de BD numa transação atómica (testável em JVM sem Room real).
interface DatabaseTransactionRunner {
    suspend fun <T> runInTransaction(block : suspend () -> T) : T
}

class RoomTransactionRunner(
    private val db : AppDatabase,
) : DatabaseTransactionRunner {
    override suspend fun <T> runInTransaction(block : suspend () -> T) : T =
        db.withTransaction { block() }
}
