package ipca.healthcode.ulscare.database

import androidx.room.TypeConverter
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.MedicationStatus

class Converters {

    @TypeConverter
    fun fromStringList(list : List<String>) : String = list.joinToString("\n")

    @TypeConverter
    fun toStringList(raw : String) : List<String> =
        if (raw.isBlank()) emptyList() else raw.split("\n").filter { it.isNotBlank() }

    @TypeConverter
    fun fromMomentList(list : List<DayMoment>) : String = list.joinToString(",") { it.name }

    @TypeConverter
    fun toMomentList(raw : String) : List<DayMoment> =
        if (raw.isBlank()) emptyList()
        else raw.split(",").mapNotNull { token -> DayMoment.entries.find { it.name == token } }

    @TypeConverter
    fun fromMedicationStatus(status : MedicationStatus) : String = status.name

    @TypeConverter
    fun toMedicationStatus(raw : String) : MedicationStatus =
        MedicationStatus.entries.find { it.name == raw } ?: MedicationStatus.ATIVO

    @TypeConverter
    fun fromIntakeStatus(status : IntakeStatus) : String = status.name

    @TypeConverter
    fun toIntakeStatus(raw : String) : IntakeStatus =
        IntakeStatus.entries.find { it.name == raw } ?: IntakeStatus.TOMADA
}
