package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.database.ChecklistDao
import ipca.healthcode.ulscare.database.ChecklistItemEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChecklistRepository @Inject constructor(
    private val dao : ChecklistDao,
) {
    fun observeList(listId : String) : Flow<Map<String, Boolean>> =
        dao.observeByList(listId).map { items -> items.associate { it.itemId to it.checked } }

    suspend fun setChecked(listId : String, itemId : String, checked : Boolean) {
        dao.upsert(ChecklistItemEntity(listId = listId, itemId = itemId, checked = checked))
    }
}
