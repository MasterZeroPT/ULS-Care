package ipca.healthcode.ulscare

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import javax.inject.Inject
import javax.inject.Singleton

// Relógio injetável para datas locais e testes determinísticos (compatível com minSdk 24).
interface AppClock {
    fun nowMillis() : Long

    // Emite o instante atual e atualiza ao virar cada minuto (usado para próxima toma e meia-noite).
    fun minuteTicks() : Flow<Long> = flow {
        while (true) {
            val current = nowMillis()
            emit(current)
            val waitMs = (60_000L - (current % 60_000L)).coerceIn(1_000L, 60_000L)
            delay(waitMs)
        }
    }.distinctUntilChanged { a, b -> (a / 60_000L) == (b / 60_000L) }

    fun todayDate() : String = dateKey(nowMillis())

    fun nowTime() : String = timeKey(nowMillis())

    fun dateKey(millis : Long) : String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", LOCALE_PT)
        return fmt.format(Date(millis))
    }

    fun timeKey(millis : Long) : String {
        val fmt = SimpleDateFormat("HH:mm", LOCALE_PT)
        return fmt.format(Date(millis))
    }

    fun minutesOfDay(millis : Long = nowMillis()) : Int {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun pastDates(days : Int) : List<String> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis() }
        return (1..days).map { offset ->
            val copy = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -offset) }
            dateKey(copy.timeInMillis)
        }
    }
}

@Singleton
class SystemAppClock @Inject constructor() : AppClock {
    override fun nowMillis() : Long = System.currentTimeMillis()
}
