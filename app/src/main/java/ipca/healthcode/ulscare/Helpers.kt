package ipca.healthcode.ulscare

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

const val TAG = "ULSCare"

val LOCALE_PT : Locale = Locale.forLanguageTag("pt-PT")

fun Date.toShortTime() : String {
    val format = SimpleDateFormat("HH:mm", LOCALE_PT)
    return format.format(this)
}

fun Date.toLongDate() : String {
    val format = SimpleDateFormat("EEEE, d 'de' MMMM", LOCALE_PT)
    return format.format(this).replaceFirstChar { it.uppercase() }
}

fun Date.isToday() : Boolean {
    val today = Calendar.getInstance()
    val other = Calendar.getInstance()
    other.time = this
    return today.get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
            today.get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)
}

// "08:30" -> 510 minutos desde a meia-noite
fun String.toMinutesOfDay() : Int? {
    val parts = this.trim().split(":")
    if (parts.size != 2) return null
    val hours = parts[0].toIntOrNull() ?: return null
    val minutes = parts[1].toIntOrNull() ?: return null
    if (hours !in 0..23 || minutes !in 0..59) return null
    return hours * 60 + minutes
}

fun nowInMinutes() : Int {
    val calendar = Calendar.getInstance()
    return calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
}

fun greeting() : String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when (hour) {
        in 6..12 -> "Bom dia"
        in 13..19 -> "Boa tarde"
        else -> "Boa noite"
    }
}
