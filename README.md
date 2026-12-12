# ULS Care

App Android de literacia e segurança do doente para a ULS Barcelos/Esposende.
HealthCode · Grupo 12 · Projeto Aplicado (LESI, IPCA) · 2026/27.

Aplicação Android desenvolvida em Kotlin e Jetpack Compose.

## Pastas

| Pasta | O que tem |
|---|---|
| `app/` | Código Kotlin + Jetpack Compose, arquitetura MVVM (`ui/<ecrã>/View + ViewModel`, `models/`, `sealed class Screen`) |
| `docs/Entrega-PA.pdf` | Entrega de PA: casos de uso, classes, estados, sequência por ecrã, arquitetura, mockups, código, feedback dos enfermeiros |
| `docs/Entrega-PA.typ` | Fonte Typst do PDF (`typst compile docs/Entrega-PA.typ`) |
| `docs/diagramas/` | Diagramas em PlantUML (`.puml`) e PNG |
| `docs/mockups/` | Mockups finais (v9) |
| `docs/proposta/` | Proposta do Sistema (1 nov) e diagramas draw.io da proposta |
| `firestore.rules` | Regras de segurança do Cloud Firestore |

## Correr a app

1. Clonar para uma pasta **sem acentos nem «º»** no caminho (o Android Gradle Plugin falha no Windows com caminhos não-ASCII).
2. Na consola Firebase: criar o projeto, adicionar a app Android `ipca.healthcode.ulscare` e pôr o `google-services.json` em `app/` (não vai para o git).
3. Ativar Authentication (email/palavra-passe) e Cloud Firestore (região UE); carregar os folhetos de `leaflets-demo.json` na coleção `leaflets`.
4. (Opcional) Servidor de IA com API compatível com OpenAI (MedGemma): em `local.properties` pôr `ai.baseUrl=https://…/v1`, `ai.model=…` e `ai.key=…`. Sem servidor, a app organiza a receita no telemóvel e mostra o texto validado do folheto.
4. Copiar `firestore.rules` para as regras do Firestore.
5. Abrir no Android Studio e correr.

## Ecrãs

Entrar/Criar conta · Início (próxima toma) · As minhas caixas · Adicionar caixa (fotografia + OCR, aviso de princípio ativo repetido) · Confirmar caixa (CameraX + ML Kit DataMatrix/EAN-13) · Fotografar receita (OCR + anonimização no telemóvel, IA organiza, revisão obrigatória) · O meu medicamento (ouvir, registar toma, explicar a medicação com RAG sobre o folheto validado, ajustado ao perfil) · Notificação de lembrete (Já tomei / Adiar 20 min) · Os meus cuidados · Preparar a consulta (perguntas por texto ou voz) · Aprender · Preciso de ajuda (112, SNS 24) · Apoiar quem cuida (convite, aceitação, terminar partilha) · Definições (letra maior, áudio, perfil sénior/adulto/criança).
