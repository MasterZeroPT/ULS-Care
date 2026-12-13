package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.AppClock
import ipca.healthcode.ulscare.database.QuestionDao
import ipca.healthcode.ulscare.database.QuestionEntity
import ipca.healthcode.ulscare.models.Question
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestionRepository @Inject constructor(
    private val dao : QuestionDao,
    private val clock : AppClock,
) {
    fun observeAll() : Flow<List<Question>> =
        dao.observeAll().map { rows -> rows.map { it.toModel() } }

    suspend fun add(
        text : String,
        context : String = "Registada pelo utente",
        byVoice : Boolean = false,
        intakeId : String? = null,
    ) : ResultWrapper<Question> {
        val clean = text.trim()
        if (clean.isBlank()) {
            return ResultWrapper.Error("Escreva a sua dúvida antes de guardar.")
        }
        val cleanContext = context.trim()
        return try {
            val existing = dao.getAllOnce().firstOrNull {
                !it.done &&
                    it.text.trim().equals(clean, ignoreCase = true) &&
                    it.context.trim().equals(cleanContext, ignoreCase = true)
            }?.toModel()
            if (existing != null) {
                return ResultWrapper.Success(existing)
            }
            val question = Question(
                id = UUID.randomUUID().toString(),
                text = clean,
                context = cleanContext,
                byVoice = byVoice,
                done = false,
                createdAt = clock.nowMillis(),
                intakeId = intakeId,
            )
            dao.upsert(QuestionEntity.fromModel(question))
            ResultWrapper.Success(question)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Não foi possível guardar a dúvida.")
        }
    }

    suspend fun toggleDone(id : String, done : Boolean) : ResultWrapper<Unit> {
        return try {
            dao.setDone(id, done)
            ResultWrapper.Success(Unit)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Erro ao atualizar dúvida.")
        }
    }

    suspend fun delete(id : String) : ResultWrapper<Unit> {
        return try {
            dao.deleteById(id)
            ResultWrapper.Success(Unit)
        } catch (e : Exception) {
            ResultWrapper.Error(e.message ?: "Erro ao remover dúvida.")
        }
    }
}
