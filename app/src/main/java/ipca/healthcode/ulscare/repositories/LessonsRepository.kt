package ipca.healthcode.ulscare.repositories

import ipca.healthcode.ulscare.models.GuideSection
import ipca.healthcode.ulscare.models.HealthGuide
import ipca.healthcode.ulscare.models.Medication
import javax.inject.Inject
import javax.inject.Singleton

// Conteúdo clínico offline dos guias ULS-BE, copiado do mockup aprovado.
@Singleton
class LessonsRepository @Inject constructor() {

    private val guides : List<HealthGuide> = listOf(
        HealthGuide(
            id = "metformina",
            title = "Metformina 850 mg · Comprimidos",
            subtitle = "Folheto Informativo Oficial (INFARMED)",
            sections = listOf(
                GuideSection(
                    question = "Para que serve este medicamento?",
                    excerpt = "Antidiabético oral do grupo das biguanidas que reduz a produção hepática de glicose e melhora a sensibilidade à insulina nos tecidos periféricos.",
                    plain = "Serve para controlar o nível de açúcar no sangue. Ajuda o seu corpo a aproveitar melhor a insulina natural que já produz.",
                    tip = "Tome sempre a meio ou no fim da refeição para evitar desconforto gástrico.",
                ),
                GuideSection(
                    question = "Posso tomar em jejum?",
                    excerpt = "Deve ser administrado durante ou após as refeições para diminuir as reações adversas gastrointestinais associadas ao princípio ativo.",
                    plain = "Não deve tomar em jejum. Tomar com comida protege o seu estômago de náuseas ou dores de barriga.",
                    tip = "Se se esquecer de tomar com a refeição, tome logo que comer algo leve.",
                ),
                GuideSection(
                    question = "O que fazer se me esquecer de uma toma?",
                    excerpt = "Não tome uma dose a dobrar para compensar a dose que se esqueceu de tomar. Retome o esquema posológico habitual na toma seguinte.",
                    plain = "Nunca tome dois comprimidos juntos para compensar. Espere pela hora habitual da próxima toma e tome apenas a dose normal.",
                    tip = "Pode registar no ULS-Care como «Não tomei» para manter o histórico exato para o médico.",
                ),
            ),
        ),
        HealthGuide(
            id = "losartan",
            title = "Losartan de potássio 50 mg",
            subtitle = "Folheto Informativo Oficial (INFARMED)",
            sections = listOf(
                GuideSection(
                    question = "Para que serve este medicamento?",
                    excerpt = "Antagonista dos recetores da angiotensina II indicado no tratamento da hipertensão arterial essencial e proteção renal.",
                    plain = "Serve para baixar a pressão arterial (tensão alta) e proteger os seus rins e coração a longo prazo.",
                    tip = "Tome de manhã à mesma hora para criar uma rotina diária previsível.",
                ),
                GuideSection(
                    question = "Posso tomar café ou chá com este medicamento?",
                    excerpt = "A absorção de losartan não é significativamente afetada por alimentos ou cafeína, mas estimulantes podem aumentar temporariamente a pressão arterial.",
                    plain = "Pode tomar o comprimido com água ou pequeno-almoço normal. Modere café ou chá forte se tiver a tensão instável.",
                    tip = "Deixe um intervalo de 30 minutos entre o medicamento e chás de ervanária.",
                ),
                GuideSection(
                    question = "O que sinto se a tensão baixar demasiado?",
                    excerpt = "Hipotensão sintomática pode manifestar-se por tonturas, desmaios ou sensação de cabeça leve, especialmente ao levantar.",
                    plain = "Pode sentir tonturas ou sensação de cabeça oca ao levantar-se depressa da cama ou de uma cadeira.",
                    tip = "Levante-se devagar: primeiro sente-se na borda da cama alguns segundos antes de ficar de pé.",
                ),
            ),
        ),
        HealthGuide(
            id = "paracetamol",
            title = "Paracetamol 500 mg · Comprimidos",
            subtitle = "Folheto Informativo Oficial (INFARMED)",
            sections = listOf(
                GuideSection(
                    question = "Para que serve este medicamento?",
                    excerpt = "Analgésico e antipirético indicado no alívio sintomático da dor ligeira a moderada e na redução da febre.",
                    plain = "Serve para aliviar dores (como dor de cabeça, costas ou dentes) e para baixar a febre. Não trata a causa, mas dá alívio.",
                    tip = "Use apenas a dose necessária e pelo menor tempo possível.",
                ),
                GuideSection(
                    question = "Qual o intervalo mínimo entre tomas e a dose máxima?",
                    excerpt = "Administrar com intervalo mínimo de 6 horas (habitualmente 6 a 8 horas), não excedendo a dose diária recomendada sem orientação médica.",
                    plain = "Deixe passar pelo menos 6 a 8 horas entre comprimidos e não ultrapasse o máximo diário indicado na caixa (habitualmente 3 comprimidos em uso autónomo).",
                    tip = "Atenção a antigripais ou outros medicamentos para a dor: muitos já contêm paracetamol e não devem ser somados.",
                ),
                GuideSection(
                    question = "Posso tomar com ou sem comida?",
                    excerpt = "A absorção oral é rápida; os alimentos podem atrasar ligeiramente o início de ação sem reduzir a eficácia total.",
                    plain = "Pode tomar com água, com ou sem comida. Se tiver o estômago sensível, tome após uma refeição ligeira.",
                    tip = "Se a dor ou febre persistirem por mais de 3 dias, consulte o seu médico ou ligue para a Linha SNS 24.",
                ),
            ),
        ),
        HealthGuide(
            id = "teas",
            title = "Chás, suplementos e alimentação",
            subtitle = "Interações e segurança nutricional (ULS-BE)",
            sections = listOf(
                GuideSection(
                    question = "Que chás posso beber em segurança à noite?",
                    excerpt = "Infusões de camomila, erva-cidreira e tília não apresentam interações clinicamente significativas com a terapêutica cardiovascular e antidiabética comum.",
                    plain = "Pode beber chá de camomila, erva-cidreira ou tília sem preocupação. São seguros e ajudam a relaxar ao deitar.",
                    tip = "Evite juntar açúcar em excesso se estiver a controlar o açúcar no sangue.",
                ),
                GuideSection(
                    question = "O café e o chá verde interferem com a tensão ou com os medicamentos?",
                    excerpt = "Bebidas ricas em cafeína e taninos podem diminuir a absorção de certos fármacos e provocar elevações transitórias da pressão arterial.",
                    plain = "Beba café ou chá verde com moderação e nunca tome os comprimidos diretamente com café. Tome sempre com um copo de água.",
                    tip = "Espere 30 a 60 minutos entre o medicamento da manhã e o café.",
                ),
                GuideSection(
                    question = "Porque devo ter cuidado com o hipericão e a toranja?",
                    excerpt = "O hipericão (erva-de-são-joão) reduz a eficácia de múltiplos fármacos; o sumo de toranja aumenta perigosamente a concentração sanguínea de vários medicamentos.",
                    plain = "O hipericão corta o efeito de muitos medicamentos essenciais, e a toranja faz com que fiquem demasiado fortes no sangue. Evite ambos sem falar com o médico.",
                    tip = "Nunca inicie suplementos de ervanária sem mostrar a caixa ao enfermeiro ou médico.",
                ),
            ),
        ),
        HealthGuide(
            id = "surgery",
            title = "Cirurgia de ambulatório · Guia do utente",
            subtitle = "Norma Clínica Hospital Santa Maria Maior (ULS-BE)",
            sections = listOf(
                GuideSection(
                    question = "Porque tenho de estar em jejum rigoroso?",
                    excerpt = "O jejum de pelo menos 6 horas para sólidos e 2 horas para líquidos claros previne a aspiração pulmonar durante a anestesia.",
                    plain = "O jejum evita que restos de comida ou líquidos entrem nos pulmões enquanto está a dormir na cirurgia. É uma regra vital de segurança.",
                    tip = "Se bebeu água ou café por engano nas últimas 6 horas, avise imediatamente o enfermeiro.",
                ),
                GuideSection(
                    question = "Posso tomar a minha medicação habitual na manhã da cirurgia?",
                    excerpt = "A medicação cardiovascular habitual deve ser mantida com um pequeno gole de água, exceto antidiabéticos orais e anticoagulantes suspensos.",
                    plain = "Tome apenas os medicamentos que o médico mandou manter, com um gole pequenino de água. Antidiabéticos e anticoagulantes geralmente param.",
                    tip = "Confirme na sua folha de preparação cirúrgica os medicamentos autorizados.",
                ),
                GuideSection(
                    question = "Quem me pode levar a casa após a intervenção?",
                    excerpt = "A alta de cirurgia de ambulatório exige acompanhante adulto responsável e transporte privado ou táxi durante as primeiras 24 horas.",
                    plain = "Tem de ter um familiar ou amigo adulto que o leve a casa de carro ou táxi e que fique consigo durante a primeira noite.",
                    tip = "Não pode conduzir nem andar de transportes públicos sozinho nas 24 horas após a cirurgia.",
                ),
            ),
        ),
        HealthGuide(
            id = "discharge",
            title = "Nota de alta · Cuidados domiciliários",
            subtitle = "Serviço de Medicina / Ortopedia (ULS-BE)",
            sections = listOf(
                GuideSection(
                    question = "Como evitar quedas em casa após a alta?",
                    excerpt = "Remoção de tapetes soltos, iluminação noturna contínua em corredores e calçado fechado antiderrapante reduzem o risco de quedas.",
                    plain = "Retire tapetes soltos, deixe uma luz de presença no caminho para a casa de banho e use sapatos fechados que não escorreguem.",
                    tip = "Reveja a lista «Casa segura» nesta aplicação antes de regressar.",
                ),
                GuideSection(
                    question = "O que fazer se notar o penso sujo ou com sangue?",
                    excerpt = "Penso cirúrgico com exsudado abundante ou febre superior a 38 °C requer contacto imediato com o serviço ou linha de apoio.",
                    plain = "Se o penso estiver muito molhado, manchado de sangue ou tiver febre, ligue logo para o hospital ou para a Linha SNS 24.",
                    tip = "Nunca retire o penso em casa sem indicação do enfermeiro.",
                ),
                GuideSection(
                    question = "Quando tenho a consulta de revisão dos pontos?",
                    excerpt = "O penso e remoção de suturas realizam-se habitualmente entre o 8.º e o 12.º dia de pós-operatório na USF da área de residência.",
                    plain = "A revisão e retirada de pontos costuma ser feita na sua USF entre o 8.º e o 12.º dia após a cirurgia.",
                    tip = "Registe a data no separador Consultas para não se esquecer.",
                ),
            ),
        ),
    )

    fun allGuides() : List<HealthGuide> = guides

    fun getGuide(id : String) : HealthGuide? = guides.find { it.id == id }

    fun guideIdFor(medication : Medication) : String? = LessonsRepository.guideIdFor(medication)

    companion object {
        fun guideIdFor(medication : Medication) : String? {
            val text = "${medication.activeIngredient} ${medication.name}".lowercase()
            return when {
                "metformina" in text -> "metformina"
                "losartan" in text -> "losartan"
                "paracetamol" in text || "ben-u-ron" in text -> "paracetamol"
                "chá" in text || "cha " in text || "ervan" in text -> "teas"
                else -> null
            }
        }
    }

    fun search(query : String) : List<HealthGuide> {
        val q = query.trim()
        if (q.isBlank()) return guides
        return guides.filter { g ->
            g.title.contains(q, ignoreCase = true) ||
                g.subtitle.contains(q, ignoreCase = true) ||
                g.sections.any { s ->
                    s.question.contains(q, ignoreCase = true) ||
                        s.plain.contains(q, ignoreCase = true) ||
                        s.tip.contains(q, ignoreCase = true)
                }
        }
    }
}
