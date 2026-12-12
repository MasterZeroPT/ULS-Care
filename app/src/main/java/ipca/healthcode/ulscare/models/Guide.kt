package ipca.healthcode.ulscare.models

data class GuideSection(
    val question : String,
    val excerpt : String,
    val plain : String,
    val tip : String,
)

// Guia de literacia validado pela ULS-BE (disponível sem Internet).
data class HealthGuide(
    val id : String,
    val title : String,
    val subtitle : String,
    val sections : List<GuideSection>,
)

data class GlossaryTerm(
    val id : String,
    val term : String,
    val definition : String,
)

data class CarePlace(
    val id : String,
    val name : String,
    val radius : String,
    val trigger : String,
    val rule : String,
)
