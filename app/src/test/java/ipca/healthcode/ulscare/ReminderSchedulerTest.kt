package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.reminders.ReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class ReminderSchedulerTest {

    @Test
    fun proximoDisparoNoProprioDiaOuNoDiaSeguinte() {
        val zone = TimeZone.getTimeZone("Europe/Lisbon")
        val now = Calendar.getInstance(zone).apply {
            set(2026, Calendar.NOVEMBER, 21, 18, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val today20 = ReminderScheduler.nextTriggerMillis(now, "20:00", zone)!!
        val calToday = Calendar.getInstance(zone).apply { timeInMillis = today20 }
        assertEquals(21, calToday.get(Calendar.DAY_OF_MONTH))
        assertEquals(20, calToday.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, calToday.get(Calendar.MINUTE))

        val tomorrow08 = ReminderScheduler.nextTriggerMillis(now, "08:00", zone)!!
        val calTomorrow = Calendar.getInstance(zone).apply { timeInMillis = tomorrow08 }
        assertEquals(22, calTomorrow.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, calTomorrow.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, calTomorrow.get(Calendar.MINUTE))
    }

    @Test
    fun horaLocalMantemSeNaMudancaDeHoraDst() {
        val zone = TimeZone.getTimeZone("Europe/Lisbon")
        // Sábado antes da mudança de hora de primavera (último domingo de março 2026: 29 mar)
        val beforeSpringDst = Calendar.getInstance(zone).apply {
            set(2026, Calendar.MARCH, 28, 22, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val next08 = ReminderScheduler.nextTriggerMillis(beforeSpringDst, "08:00", zone)!!
        val cal = Calendar.getInstance(zone).apply { timeInMillis = next08 }
        assertEquals(29, cal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, cal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, cal.get(Calendar.MINUTE))
    }

    @Test
    fun adiarSomaExatamenteVinteMinutosEHoraInvalidaDevolveNull() {
        val now = 1_700_000_000_000L
        assertEquals(now + 20 * 60_000L, ReminderScheduler.snoozeTriggerMillis(now))
        assertNull(ReminderScheduler.nextTriggerMillis(now, "99:99"))
        assertNotNull(ReminderScheduler.nextTriggerMillis(now, "00:00"))
        assertTrue(ReminderScheduler.requestCode("m1|20:00") >= 0)
    }
}
