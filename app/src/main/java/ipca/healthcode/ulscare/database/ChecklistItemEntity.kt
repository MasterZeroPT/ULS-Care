package ipca.healthcode.ulscare.database

import androidx.room.Entity
import ipca.healthcode.ulscare.models.ChecklistItem

@Entity(
    tableName = "checklist_items",
    primaryKeys = ["listId", "itemId"]
)
data class ChecklistItemEntity(
    val listId : String,
    val itemId : String,
    val checked : Boolean,
) {
    fun toModel() : ChecklistItem = ChecklistItem(
        listId = listId,
        itemId = itemId,
        checked = checked,
    )

    companion object {
        fun fromModel(model : ChecklistItem) : ChecklistItemEntity = ChecklistItemEntity(
            listId = model.listId,
            itemId = model.itemId,
            checked = model.checked,
        )
    }
}
