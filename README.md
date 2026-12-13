# ULS-Care

Aplicação Android de literacia em saúde e segurança do doente, desenvolvida em parceria com a Unidade Local de Saúde de Barcelos/Esposende, E.P.E. (ULSBE).

A aplicação ajuda utentes polimedicados e respetivas famílias a gerir a medicação diária, confirmar embalagens por câmara, preparar consultas médicas e consultar guias práticos baseados no *e-book* oficial de literacia em saúde da ULSBE. Todo o núcleo funciona localmente no telemóvel, sem conta obrigatória.

- **Protótipo interativo (mockups):** [alequece2.github.io/ULS-Care-Mockups](https://alequece2.github.io/ULS-Care-Mockups/prototipo/ULS-Care-abrir.html)
- **Relatório técnico:** [docs/Entrega-PA.pdf](docs/Entrega-PA.pdf)

---

## Capturas da aplicação

| Perfil Adulto (Hoje) | Leitura de código DataMatrix | Perfil Sénior (Uma toma de cada vez) | Lembrete em chamada assistiva |
| :---: | :---: | :---: | :---: |
| ![Adulto Hoje](docs/screenshots/app/adult-home.png) | ![Câmara DataMatrix](docs/screenshots/app/cam-code.png) | ![Sénior Início](docs/screenshots/app/senior-home.png) | ![Chamada Assistiva](docs/screenshots/app/senior-call.png) |

---

## Funcionalidades principais

- **Acesso sem conta e privacidade local:** todos os dados clínicos ficam guardados no dispositivo (`Room` + `DataStore`, `allowBackup="false"`), com bloqueio opcional por impressão digital ou PIN de 4 algarismos (PBKDF2 com sal).
- **Gestão diária de tomas e caixas (Perfil Adulto):** cartão da próxima toma, registo de tomas (tomada, adiar 20 min, não tomada com motivo, desfazer), histórico mensal, controlo de *stock* em casa e alerta automático de princípio ativo duplicado.
- **Leitura local de embalagens e receitas:** câmara `CameraX` integrada com `ML Kit` (*bundled*, 100% *offline*) para códigos GS1 DataMatrix / EAN-13 e OCR local com filtro de remoção de dados pessoais (`Anonymizer`), seguida sempre de revisão humana obrigatória antes de guardar.
- **Perfil Sénior assistivo:** interface ampliada (`1,38×`) com uma toma de cada vez, controlo permanente «A+» (`+22%`), leitura em voz alta (`TextToSpeech` em `pt-PT`), gravação de dúvidas por voz (`RecognizerIntent`), atalhos para o SNS 24 (`808 24 24 24`) e 112 via marcador (`ACTION_DIAL`), e ecrã de lembrete em formato de chamada assistiva.
- **Preparação de consultas e guias da ULSBE:** lista de dúvidas, listas de verificação (consulta, cirurgia segura e prevenção de quedas), resumo clínico de uma página partilhável e guias práticos com glossário em linguagem simples.
- **Lembretes exatos:** notificações privadas no ecrã bloqueado (`VISIBILITY_PRIVATE`) agendadas via `AlarmManager`, com ações rápidas e reagendamento automático após reinício do telemóvel (`BootReceiver`).

---

## Arquitetura e tecnologias

- **Linguagem e UI:** Kotlin, Jetpack Compose, Material 3, modo claro e escuro adaptativos.
- **Arquitetura:** MVVM com `StateFlow` imutável, camada de repositórios e injeção de dependências com Hilt.
- **Persistência local:** Room (SQLite) para medicação, tomas, consultas, dúvidas e listas de verificação; DataStore para preferências e bloqueio local.
- **Captura e acessibilidade:** Jetpack CameraX, Google ML Kit Barcode Scanning e Text Recognition v2 (*bundled*), `TextToSpeech` e `SpeechRecognizer` (`pt-PT`).
- **Extensões planeadas:** simplificação de folhetos com `MedGemma` via `llama.cpp` (`/v1/chat/completions`, apenas sobre texto anonimizado), área pediátrica com conteúdos estáticos e acompanhamento opcional pelo cuidador com sincronização Cloud Firestore (`eur3`) e emparelhamento por QR/PIN temporário.

---

## Compilar e executar

### Requisitos

- Android Studio (JDK 11 ou superior)
- Android SDK (API 24 mínimo; compilação API 37)
- Clonar para um caminho sem acentos nem carateres especiais no Windows

### Comandos

```bash
# Compilar APK de depuração (funciona integralmente offline, sem Firebase)
./gradlew assembleDebug

# Executar testes unitários (JVM)
./gradlew unitTests

# Executar testes instrumentados (emulador ou dispositivo ligado)
./gradlew integrationTests
```

### Configuração opcional (desenvolvimento)

- **Conta opcional / Extensão de cuidador (Firebase):** colocar `google-services.json` em `app/` (excluído do Git) e aplicar `firestore.rules`.
- **Servidor local de IA (`llama.cpp` + `MedGemma`):** definir `ai.baseUrl`, `ai.model` e `ai.key` em `local.properties`. Sem servidor configurado, a aplicação apresenta automaticamente os conteúdos validados locais.

---

## Estrutura do repositório

| Caminho | Descrição |
|---|---|
| `app/` | Código-fonte Android (Kotlin, Jetpack Compose, Room, Hilt, CameraX/ML Kit) e testes |
| `docs/Entrega-PA.pdf` | Relatório técnico completo (análise, diagramas UML, arquitetura, mockups e implementação) |
| `docs/Entrega-PA.tex` | Código-fonte LaTeX do relatório técnico |
| `docs/diagramas/` | Diagramas de casos de uso, classes, estados, sequência e arquitetura (`.puml`, `.py` e PNG) |
| `docs/mockups/` | Ecrãs de referência dos quatro perfis |
| `docs/proposta/` | Proposta de Sistema |
| `docs/screenshots/` | Capturas reais da aplicação em execução |
| `firestore.rules` | Regras de segurança do Cloud Firestore (Extensão de cuidador) |

---

## Equipa

**Grupo 12 (HealthCode)** · Licenciatura em Engenharia de Sistemas Informáticos · Universidade Politécnica do Cávado e do Ave (UPCA) · Ano Letivo 2026/2027

- Afonso Teixeira Ferreira (27981)
- Alexandre Magalhães Martins Machado (31499)
- Pedro Filipe Martins Andrade (31497)
- Rodrigo Henrique Silva Pinheiro (31502)
