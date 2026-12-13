package ipca.healthcode.ulscare.ui.preview

import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview
import ipca.healthcode.ulscare.database.Seed
import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.CarePlace
import ipca.healthcode.ulscare.models.ChecklistItem
import ipca.healthcode.ulscare.models.DoseOccurrence
import ipca.healthcode.ulscare.models.GlossaryTerm
import ipca.healthcode.ulscare.models.HealthGuide
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.Question
import ipca.healthcode.ulscare.models.ThemeMode
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.repositories.GlossaryRepository
import ipca.healthcode.ulscare.repositories.LessonsRepository
import ipca.healthcode.ulscare.ui.components.MonthDaySummary

// Multipreview padrão da app com largura igual ao mockup (402 pt).
@Preview(
    name = "Claro",
    showBackground = true,
    widthDp = 402,
    heightDp = 874,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
annotation class UlsPreview

// Multipreview Claro + Escuro para confirmar os dois temas lado a lado no Android Studio.
@Preview(
    name = "Claro",
    showBackground = true,
    widthDp = 402,
    heightDp = 874,
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Escuro",
    showBackground = true,
    widthDp = 402,
    heightDp = 874,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
annotation class UlsLightDarkPreview

// Dados determinísticos de demonstração partilhados pelos Previews (baseados no Seed).
object PreviewFixtures {
    const val NOW_MILLIS = 1_763_640_000_000L
    const val TODAY_KEY = "2025-11-20"
    const val HEADER_DATE = "Quinta, 20 nov"

    val adultSettings = UserSettings(
        onboardingDone = true,
        profile = Profile.ADULTO,
        name = "Ricardo",
        themeMode = ThemeMode.SISTEMA,
    )

    val seniorSettings = UserSettings(
        onboardingDone = true,
        profile = Profile.SENIOR,
        name = "D. Maria",
        themeMode = ThemeMode.SISTEMA,
    )

    val kidsSettings = UserSettings(
        onboardingDone = true,
        profile = Profile.CRIANCA,
        name = "Lucas",
        themeMode = ThemeMode.SISTEMA,
    )

    val caregiverSettings = UserSettings(
        onboardingDone = true,
        profile = Profile.CUIDADOR,
        name = "Ana",
        themeMode = ThemeMode.SISTEMA,
    )

    val medications : List<Medication> = Seed.medications(NOW_MILLIS)

    val pausedMedication : Medication = medications[2].copy(
        id = "m4",
        name = "Amoxicilina · Caixa antiga",
        activeIngredient = "Amoxicilina",
        strength = "500 mg",
        purpose = "Infeção respiratória",
        status = MedicationStatus.TERMINADO,
        stockQty = 0,
    )

    val takenMorningIntake = Intake(
        id = Intake.key("m1", TODAY_KEY, "08:00"),
        medicationId = "m1",
        date = TODAY_KEY,
        time = "08:00",
        status = IntakeStatus.TOMADA,
        registeredBy = "Ricardo",
        registeredAt = NOW_MILLIS - 7_200_000L,
    )

    val todayDoses : List<DoseOccurrence> = listOf(
        DoseOccurrence(
            medication = medications[0],
            date = TODAY_KEY,
            time = "08:00",
            intake = takenMorningIntake,
        ),
        DoseOccurrence(
            medication = medications[1],
            date = TODAY_KEY,
            time = "08:00",
            intake = Intake(
                id = Intake.key("m2", TODAY_KEY, "08:00"),
                medicationId = "m2",
                date = TODAY_KEY,
                time = "08:00",
                status = IntakeStatus.TOMADA,
                registeredBy = "Ricardo",
                registeredAt = NOW_MILLIS - 7_000_000L,
            ),
        ),
        DoseOccurrence(
            medication = medications[0],
            date = TODAY_KEY,
            time = "20:00",
            intake = null,
        ),
    )

    val nextDose : DoseOccurrence = todayDoses.last()

    val appointments : List<Appointment> = Seed.appointments(NOW_MILLIS)

    val questions : List<Question> = Seed.questions(NOW_MILLIS)

    val guides : List<HealthGuide> = LessonsRepository().allGuides()

    val glossaryTerms : List<GlossaryTerm> = GlossaryRepository().allTerms()

    val carePlaces : List<CarePlace> = GlossaryRepository().carePlaces()

    val checklistMapConsult : Map<String, Boolean> = Seed.checklistItems()
        .filter { it.listId == ChecklistItem.LIST_CONSULT }
        .associate { it.itemId to it.checked }

    val checklistMapPreOp : Map<String, Boolean> = Seed.checklistItems()
        .filter { it.listId == ChecklistItem.LIST_PREOP }
        .associate { it.itemId to it.checked }

    val checklistMapFalls : Map<String, Boolean> = Seed.checklistItems()
        .filter { it.listId == ChecklistItem.LIST_FALLS }
        .associate { it.itemId to it.checked }

    fun sampleMonthGrid() : Pair<Int, List<MonthDaySummary>> {
        val days = (1..30).map { day ->
            MonthDaySummary(
                dayOfMonth = day,
                ratio = when {
                    day > 20 -> null
                    day == 14 || day == 18 -> 0.67f
                    else -> 1f
                },
                isToday = day == 20,
                isFuture = day > 20,
                dateKey = "2025-11-${day.toString().padStart(2, '0')}",
                isSelected = day == 20,
            )
        }
        return 5 to days
    }
}
