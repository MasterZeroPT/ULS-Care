package ipca.healthcode.ulscare.database

import ipca.healthcode.ulscare.models.Appointment
import ipca.healthcode.ulscare.models.ChecklistItem
import ipca.healthcode.ulscare.models.DayMoment
import ipca.healthcode.ulscare.models.Intake
import ipca.healthcode.ulscare.models.IntakeStatus
import ipca.healthcode.ulscare.models.Medication
import ipca.healthcode.ulscare.models.MedicationStatus
import ipca.healthcode.ulscare.models.Question

// Dados iniciais do perfil Adulto (Ricardo) copiados do mockup para demonstração local.
object Seed {

    val demoSupplements = listOf(
        "Chá de camomila ao deitar",
        "Hipericão (a validar na consulta)",
    )

    const val DEMO_ALLERGIES = "Penicilina (urticária em 2018) · Não sei confirmar outras"

    fun medications(nowMillis : Long) : List<Medication> = listOf(
        Medication(
            id = "m1",
            name = "Metformina · Caixa A",
            activeIngredient = "Metformina",
            strength = "850 mg",
            purpose = "Açúcar no sangue",
            form = "Comprimido redondo, branco",
            dose = "1 comprimido com o jantar",
            instructions = "Tome a Metformina a meio ou no fim do jantar, nunca em jejum. Se sentir enjoo nos primeiros dias, é normal e costuma passar.",
            moments = listOf(DayMoment.MANHA, DayMoment.JANTAR),
            times = listOf("08:00", "20:00"),
            asNeeded = false,
            status = MedicationStatus.ATIVO,
            stockQty = 12,
            stockAlertAt = 7,
            colorHex = 0xFF1A5F54L,
            source = "Receita SNS 24 · conferida a 02 nov",
            createdAt = nowMillis - 7L * 86_400_000L,
        ),
        Medication(
            id = "m2",
            name = "Losartan · Caixa B",
            activeIngredient = "Losartan de potássio",
            strength = "50 mg",
            purpose = "Tensão arterial",
            form = "Comprimido revestido branco",
            dose = "1 comprimido de manhã",
            instructions = "Tome de manhã à mesma hora para criar uma rotina diária previsível.",
            moments = listOf(DayMoment.MANHA),
            times = listOf("08:00"),
            asNeeded = false,
            status = MedicationStatus.ATIVO,
            stockQty = 26,
            stockAlertAt = 7,
            colorHex = 0xFF9E6D38L,
            source = "Registo manual · conferido a 20 out",
            createdAt = nowMillis - 7L * 86_400_000L,
        ),
        Medication(
            id = "m3",
            name = "Paracetamol · Caixa C",
            activeIngredient = "Paracetamol",
            strength = "500 mg",
            purpose = "Dor ou febre",
            form = "Comprimido ranhurado",
            dose = "Tomar apenas em caso de dor ou febre (máx. 3/dia)",
            instructions = "Tome apenas se tiver dor ou febre, respeitando pelo menos 6 horas entre tomas.",
            moments = emptyList(),
            times = emptyList(),
            asNeeded = true,
            status = MedicationStatus.ATIVO,
            stockQty = 8,
            stockAlertAt = 4,
            colorHex = 0xFF2B6699L,
            source = "Receita SNS 24 · conferida a 01 nov",
            createdAt = nowMillis - 7L * 86_400_000L,
        ),
    )

    // Regista a toma das 08:00 de hoje e os dias anteriores da semana (para anel semanal realista).
    fun intakes(today : String, pastDates : List<String>, nowMillis : Long) : List<Intake> {
        val list = mutableListOf(
            Intake(
                id = Intake.key("m1", today, "08:00"),
                medicationId = "m1",
                date = today,
                time = "08:00",
                status = IntakeStatus.TOMADA,
                registeredBy = "Ricardo",
                registeredAt = nowMillis - 1_000L,
            )
        )
        // Nos 5 dias anteriores: dias completos exceto um dia com 2/3 para reproduzir o mockup.
        pastDates.forEachIndexed { index, date ->
            list += Intake(
                id = Intake.key("m1", date, "08:00"),
                medicationId = "m1",
                date = date,
                time = "08:00",
                status = IntakeStatus.TOMADA,
                registeredBy = "Ricardo",
                registeredAt = nowMillis - (index + 1) * 86_400_000L,
            )
            list += Intake(
                id = Intake.key("m2", date, "08:00"),
                medicationId = "m2",
                date = date,
                time = "08:00",
                status = IntakeStatus.TOMADA,
                registeredBy = "Ricardo",
                registeredAt = nowMillis - (index + 1) * 86_400_000L,
            )
            if (index != 1) {
                list += Intake(
                    id = Intake.key("m1", date, "20:00"),
                    medicationId = "m1",
                    date = date,
                    time = "20:00",
                    status = IntakeStatus.TOMADA,
                    registeredBy = "Ricardo",
                    registeredAt = nowMillis - (index + 1) * 86_400_000L,
                )
            }
        }
        return list
    }

    fun questions(nowMillis : Long) : List<Question> = listOf(
        Question(
            id = "q1",
            text = "Posso tomar o comprimido da tensão (Losartan) com o pequeno-almoço?",
            context = "Losartan 50 mg · Dúvida de horário",
            byVoice = false,
            done = false,
            createdAt = nowMillis - 2_000L,
        ),
        Question(
            id = "q2",
            text = "O chá de hipericão interfere com os meus medicamentos habituais?",
            context = "Preparação de consulta · Suplementos e chás",
            byVoice = false,
            done = false,
            createdAt = nowMillis - 1_000L,
        ),
    )

    fun appointments(nowMillis : Long) : List<Appointment> = listOf(
        Appointment(
            id = "a1",
            title = "Consulta de Medicina Geral e Familiar",
            dateText = "28 nov",
            timeText = "10:30",
            place = "USF Barcelos Saúde · Dr. Silva Santos",
            contact = "253 800 100",
            notes = "Levar saco com as caixas e resumo de 1 página",
            createdAt = nowMillis,
        )
    )

    fun checklistItems() : List<ChecklistItem> = listOf(
        ChecklistItem(ChecklistItem.LIST_CONSULT, "meds", true),
        ChecklistItem(ChecklistItem.LIST_CONSULT, "supplements", false),
        ChecklistItem(ChecklistItem.LIST_CONSULT, "docs", true),
        ChecklistItem(ChecklistItem.LIST_CONSULT, "questions", false),
        ChecklistItem(ChecklistItem.LIST_PREOP, "fasting", true),
        ChecklistItem(ChecklistItem.LIST_PREOP, "shower", true),
        ChecklistItem(ChecklistItem.LIST_PREOP, "companion", true),
        ChecklistItem(ChecklistItem.LIST_PREOP, "metals", false),
        ChecklistItem(ChecklistItem.LIST_FALLS, "rugs", true),
        ChecklistItem(ChecklistItem.LIST_FALLS, "nightlight", true),
        ChecklistItem(ChecklistItem.LIST_FALLS, "shoes", true),
        ChecklistItem(ChecklistItem.LIST_FALLS, "rails", true),
    )

    // Dados de demonstração locais para visualização dos perfis Sénior, Criança e Cuidador (fluxos completos nas Fases 4–6).
    data class SeniorMedDemo(val name : String, val strength : String, val time : String, val dose : String, val days : Int, val colorHex : Long)
    val seniorMeds = listOf(
        SeniorMedDemo("Metformina", "850 mg", "20:00", "1 comprimido ao jantar", 6, 0xFF1A5F54L),
        SeniorMedDemo("Losartan de potássio", "50 mg", "08:00", "1 comprimido de manhã", 26, 0xFFB06D22L),
        SeniorMedDemo("Paracetamol", "500 mg", "Se precisar", "1 comprimido se dor ou febre", 14, 0xFF2B6699L),
    )

    data class KidMissionDemo(val title : String, val stars : Int, val done : Boolean)
    val kidMissions = listOf(
        KidMissionDemo("Tomar o xarope da manhã sem pressa", 2, true),
        KidMissionDemo("Beber um copo de água depois do comprimido", 1, true),
        KidMissionDemo("Contar aos pais como te sentes hoje", 2, false),
    )
    val kidMedals = listOf("Super Toma", "Corajoso", "Amigo da Água", "Campeão ULS")

    data class CarePatientDemo(val name : String, val relation : String, val progress : String, val alert : String?)
    val carePatients = listOf(
        CarePatientDemo("D. Maria", "Mãe · Perfil Sénior", "2/3 tomas hoje", null),
        CarePatientDemo("Ricardo", "Irmão · Perfil Adulto", "1/3 tomas hoje", "Metformina acaba em 6 dias"),
    )
}
