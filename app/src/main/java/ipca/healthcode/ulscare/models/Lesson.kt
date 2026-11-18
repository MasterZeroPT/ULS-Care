package ipca.healthcode.ulscare.models

data class Lesson (
    var id : String? = null,
    var title : String? = null,
    var summary : String? = null,
    var body : String? = null,
    var checklist : List<String>? = null,
    var status : String? = null,
    var version : Long? = null,
) {
    companion object {
        // Conteúdos de exemplo enquanto a ULSBE não publica pelo backoffice.
        // Os textos finais têm de ser validados pela ULSBE.
        fun defaults() : List<Lesson> {
            return listOf(
                Lesson(
                    id = "quedas",
                    title = "Evitar quedas",
                    summary = "Em casa e no hospital",
                    body = "Muitas quedas acontecem em casa. Reveja a sua casa com quem o ajuda.",
                    checklist = listOf(
                        "Há boa luz nos caminhos, também à noite",
                        "Retirei tapetes e fios soltos",
                        "Uso calçado fechado e antiderrapante",
                        "Tenho apoio na casa de banho"
                    )
                ),
                Lesson(
                    id = "identificacao",
                    title = "Identificar-me em segurança",
                    summary = "Nome e data de nascimento",
                    body = "Antes de um exame, de uma análise ou de um medicamento, diga sempre o seu nome completo e a data de nascimento, mesmo que já o conheçam.",
                    checklist = listOf(
                        "Digo o meu nome completo",
                        "Digo a minha data de nascimento",
                        "Confirmo a pulseira, se estiver internado"
                    )
                ),
                Lesson(
                    id = "medicamentos",
                    title = "Medicamentos em segurança",
                    summary = "Reconhecer e organizar",
                    body = "Leve à consulta a lista de tudo o que toma: medicamentos, suplementos e chás. Alguns chás e suplementos mudam o efeito dos medicamentos.",
                    checklist = listOf(
                        "A minha lista inclui suplementos e chás",
                        "Sei para que serve cada medicamento",
                        "Pergunto quando a caixa muda de cor ou de nome"
                    )
                ),
                Lesson(
                    id = "maos",
                    title = "Higiene das mãos",
                    summary = "Vídeo e áudio a fornecer pela ULSBE",
                    body = "Lavar as mãos é a forma mais simples de evitar infeções. Pode pedir aos profissionais que lavem as mãos antes de lhe tocarem.",
                    checklist = listOf(
                        "Lavo as mãos antes de comer",
                        "Lavo as mãos depois de ir à casa de banho"
                    )
                ),
                Lesson(
                    id = "falar",
                    title = "Falar com os profissionais",
                    summary = "Perguntar sem receio",
                    body = "Se não percebeu, peça para repetir. Pode escrever ou gravar as suas perguntas na app e levá-las à consulta.",
                    checklist = listOf(
                        "Preparei as minhas perguntas",
                        "Levo a lista de medicamentos"
                    )
                )
            )
        }
    }
}
