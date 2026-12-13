package ipca.healthcode.ulscare.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus

@Entity(tableName = "medications")
data class MedicationEntity(
    @PrimaryKey val id : String,
    val name : String,
    val activeIngredient : String,
    val strength : String,
    val purpose : String,
    val form : String,
    val dose : String,
    val instructions : String,
    val moments : List<DayMoment>,
    val times : List<String>,
    val asNeeded : Boolean,
    val status : MedicationStatus,
    val stockQty : Int,
    val stockAlertAt : Int,
    val colorHex : Long,
    val photoText : String,
    val barcodeGtin : String?,
    val source : String,
    val createdAt : Long,
) {
    fun toModel() : Medication = Medication(
        id = id,
        name = name,
        activeIngredient = activeIngredient,
        strength = strength,
        purpose = purpose,
        form = form,
        dose = dose,
        instructions = instructions,
        moments = moments,
        times = times,
        asNeeded = asNeeded,
        status = status,
        stockQty = stockQty,
        stockAlertAt = stockAlertAt,
        colorHex = colorHex,
        photoText = photoText,
        barcodeGtin = barcodeGtin,
        source = source,
        createdAt = createdAt,
    )

    companion object {
        fun fromModel(model : Medication) : MedicationEntity = MedicationEntity(
            id = model.id,
            name = model.name,
            activeIngredient = model.activeIngredient,
            strength = model.strength,
            purpose = model.purpose,
            form = model.form,
            dose = model.dose,
            instructions = model.instructions,
            moments = model.moments,
            times = model.times,
            asNeeded = model.asNeeded,
            status = model.status,
            stockQty = model.stockQty,
            stockAlertAt = model.stockAlertAt,
            colorHex = model.colorHex,
            photoText = model.photoText,
            barcodeGtin = model.barcodeGtin,
            source = model.source,
            createdAt = model.createdAt,
        )
    }
}
