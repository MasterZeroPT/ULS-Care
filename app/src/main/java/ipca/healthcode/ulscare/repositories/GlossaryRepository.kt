package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.models.CarePlace
import ipca.healthcode.ulscare.models.GlossaryTerm
import javax.inject.Inject
import javax.inject.Singleton

// Dicionário clínico em palavras simples e lugares informativos da ULS-BE.
@Singleton
class GlossaryRepository @Inject constructor() {

    private val terms : List<GlossaryTerm> = listOf(
        GlossaryTerm(
            id = "active_ingredient",
            term = "Princípio ativo",
            definition = "O verdadeiro ingrediente que trata a doença. O nome e as cores da caixa podem mudar na farmácia, mas o princípio ativo é o mesmo.",
        ),
        GlossaryTerm(
            id = "fasting",
            term = "Jejum absoluto",
            definition = "Não comer nem beber nada (nem água, nem café, nem pastilhas elásticas) a partir da hora indicada pela equipa hospitalar.",
        ),
        GlossaryTerm(
            id = "prn",
            term = "Toma apenas se necessário",
            definition = "Medicamento que só toma quando tem sintomas (por exemplo, dor ou febre). Se estiver a sentir-se bem, não toma.",
        ),
        GlossaryTerm(
            id = "wound_signs",
            term = "Sinais de alerta no penso cirúrgico",
            definition = "Pele muito vermelha à volta, calor ao toque, inchaço anormal ou penso ensopado com líquido. Contacte logo o hospital ou USF.",
        ),
    )

    private val places : List<CarePlace> = listOf(
        CarePlace(
            id = "farmacia",
            name = "Farmácia Central",
            radius = "150 m",
            trigger = "Ao chegar",
            rule = "Levantar receita de Metformina",
        ),
        CarePlace(
            id = "casa",
            name = "Casa",
            radius = "100 m",
            trigger = "Ao sair",
            rule = "Levar saco das caixas e resumo para a consulta",
        ),
        CarePlace(
            id = "usf",
            name = "USF Barcelos Saúde",
            radius = "200 m",
            trigger = "Ao chegar",
            rule = "Abrir resumo de 1 página e dúvidas",
        ),
    )

    fun allTerms() : List<GlossaryTerm> = terms

    fun carePlaces() : List<CarePlace> = places

    fun search(query : String) : List<GlossaryTerm> {
        val q = query.trim()
        if (q.isBlank()) return terms
        return terms.filter {
            it.term.contains(q, ignoreCase = true) ||
                it.definition.contains(q, ignoreCase = true)
        }
    }
}
