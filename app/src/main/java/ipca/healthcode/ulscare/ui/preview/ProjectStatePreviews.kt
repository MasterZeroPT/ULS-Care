package ipca.healthcode.ulscare.ui.preview

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.ocr.ScanMode
import ipca.healthcode.ulscare.ocr.ScanOrigin
import ipca.healthcode.ulscare.ui.appointments.AppointmentsContent
import ipca.healthcode.ulscare.ui.appointments.AppointmentsViewState
import ipca.healthcode.ulscare.ui.boxes.BoxesContent
import ipca.healthcode.ulscare.ui.boxes.BoxesViewState
import ipca.healthcode.ulscare.ui.boxes.StockContent
import ipca.healthcode.ulscare.ui.boxes.StockItemUi
import ipca.healthcode.ulscare.ui.boxes.StockViewState
import ipca.healthcode.ulscare.ui.guides.GuidesContent
import ipca.healthcode.ulscare.ui.guides.GuidesViewState
import ipca.healthcode.ulscare.ui.home.TabView
import ipca.healthcode.ulscare.ui.lock.LockContent
import ipca.healthcode.ulscare.ui.lock.LockViewState
import ipca.healthcode.ulscare.ui.scan.ScanCameraContent
import ipca.healthcode.ulscare.ui.scan.ScanCameraViewState
import ipca.healthcode.ulscare.ui.scan.ScanReviewContent
import ipca.healthcode.ulscare.ui.scan.ScanReviewViewState
import ipca.healthcode.ulscare.ui.senior.CallReminderContent
import ipca.healthcode.ulscare.ui.senior.CallReminderViewState
import ipca.healthcode.ulscare.ui.senior.SeniorBoxesContent
import ipca.healthcode.ulscare.ui.senior.SeniorBoxesViewState
import ipca.healthcode.ulscare.ui.senior.SeniorHelpContent
import ipca.healthcode.ulscare.ui.senior.SeniorHelpViewState
import ipca.healthcode.ulscare.ui.senior.SeniorHomeContent
import ipca.healthcode.ulscare.ui.senior.SeniorHomeViewState
import ipca.healthcode.ulscare.ui.settings.SettingsContent
import ipca.healthcode.ulscare.ui.settings.SettingsViewState
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.today.TodayContent
import ipca.healthcode.ulscare.ui.today.TodayViewState
import ipca.healthcode.ulscare.ui.welcome.WelcomeContent
import ipca.healthcode.ulscare.ui.welcome.WelcomeViewState

// Galeria única do estado atual do projeto para inspecionar todas as fases no Android Studio
// (separador Split / Design -> filtrar por grupo).

@Preview(group = "Fase 0 · Base", name = "Boas-vindas", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase0WelcomePreview() {
    ULSCareTheme {
        WelcomeContent(
            uiState = WelcomeViewState(profile = Profile.ADULTO, name = "Ricardo"),
            onSelectProfile = {},
            onNameChange = {},
            onContinue = {},
            onLogin = {},
        )
    }
}

@Preview(group = "Fase 0 · Base", name = "Desbloqueio", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase0LockPreview() {
    ULSCareTheme {
        LockContent(
            name = "D. Maria",
            uiState = LockViewState(usePin = true, pin = "12"),
            hasFingerprint = true,
            deviceLockMissing = false,
            onFingerprint = {},
            onUsePin = {},
            onDigit = {},
            onDelete = {},
            onForgot = {},
        )
    }
}

@Preview(group = "Fase 0 · Base", name = "Definições", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase0SettingsPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        SettingsContent(
            uiState = SettingsViewState(settings = PreviewFixtures.adultSettings.copy(appLock = true)),
            notifGranted = true,
            exactGranted = true,
            onClose = {},
            onProfileSelect = { _, _ -> },
            onSaveName = {},
            onLargeTextChange = {},
            onReadAloudChange = {},
            onReduceTransparencyChange = {},
            onThemeModeChange = {},
            onAppLockChange = {},
            onSetPin = {},
            onNotificationsClick = {},
            onLogin = {},
            onRegister = {},
            onLogout = {},
            onResetDemoData = {},
            onClearAllData = {},
        )
    }
}

@Preview(group = "Fase 1 · Adulto", name = "Hoje (Claro)", showBackground = true, widthDp = 402, heightDp = 874)
@Preview(
    group = "Fase 1 · Adulto",
    name = "Hoje (Escuro)",
    showBackground = true,
    widthDp = 402,
    heightDp = 874,
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Composable
fun StateFase1TodayPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        TodayContent(
            uiState = TodayViewState(
                greetingTitle = "Boa tarde, Ricardo!",
                headerDate = PreviewFixtures.HEADER_DATE,
                nowMinutes = 18 * 60 + 30,
                todayDone = 2,
                todayTotal = 3,
                weekPct = 91,
                daysInHome = 6,
                nextDose = PreviewFixtures.nextDose,
                todayDoses = PreviewFixtures.todayDoses,
                stockTiles = PreviewFixtures.medications.take(2),
                nextAppointment = PreviewFixtures.appointments.first(),
                firstPlace = PreviewFixtures.carePlaces.first(),
                hasAnyMedication = true,
                activeRegularMeds = PreviewFixtures.medications.take(2),
                isLoading = false,
            ),
            settings = PreviewFixtures.adultSettings,
            bottomPadding = 120.dp,
        )
    }
}

@Preview(group = "Fase 1 · Adulto", name = "Caixas", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase1BoxesPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        BoxesContent(
            uiState = BoxesViewState(
                active = PreviewFixtures.medications,
                totalCount = PreviewFixtures.medications.size,
                isLoading = false,
            ),
            settings = PreviewFixtures.adultSettings,
            bottomPadding = 120.dp,
        )
    }
}

@Preview(group = "Fase 1 · Adulto", name = "Em casa (Stock)", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase1StockPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        StockContent(
            uiState = StockViewState(
                minDays = 6,
                limitingName = "Metformina",
                untilDateLabel = "26 nov",
                items = listOf(
                    StockItemUi(PreviewFixtures.medications[0], daysLeft = 6, endsDateLabel = "26 nov", isLow = true),
                    StockItemUi(PreviewFixtures.medications[1], daysLeft = 26, endsDateLabel = "16 dez", isLow = false),
                ),
            ),
            bottomPadding = 120.dp,
        )
    }
}

@Preview(group = "Fase 1 · Adulto", name = "Consultas", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase1AppointmentsPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        AppointmentsContent(
            uiState = AppointmentsViewState(
                appointments = PreviewFixtures.appointments,
                pendingQuestionsCount = PreviewFixtures.questions.size,
                consultReadyCount = 2,
                preOpReadyCount = 3,
                isLoading = false,
            ),
            settings = PreviewFixtures.adultSettings,
            bottomPadding = 120.dp,
        )
    }
}

@Preview(group = "Fase 1 · Adulto", name = "Guias", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase1GuidesPreview() {
    ULSCareTheme(settings = PreviewFixtures.adultSettings) {
        GuidesContent(
            uiState = GuidesViewState(
                guides = PreviewFixtures.guides,
                terms = PreviewFixtures.glossaryTerms,
            ),
            settings = PreviewFixtures.adultSettings,
            bottomPadding = 120.dp,
        )
    }
}

@Preview(group = "Fase 2 · Câmara e OCR", name = "Câmara (Código)", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase2ScanCameraPreview() {
    ULSCareTheme {
        ScanCameraContent(uiState = ScanCameraViewState(mode = ScanMode.CODE))
    }
}

@Preview(group = "Fase 2 · Câmara e OCR", name = "Conferir leitura", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase2ScanReviewPreview() {
    ULSCareTheme {
        ScanReviewContent(
            uiState = ScanReviewViewState(
                origin = ScanOrigin.DATAMATRIX,
                mode = ScanMode.CODE,
                name = "Ben-u-ron 500 mg",
                activeIngredient = "Paracetamol",
                strength = "500 mg",
                dose = "1 comprimido de 8/8h se dor ou febre",
                expiryDate = "09/2027",
                batchNumber = "L4821A",
                confirmedByHuman = true,
                hasDraft = true,
            )
        )
    }
}

@Preview(group = "Fase 3 · Sénior", name = "Início Sénior", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase3SeniorHomePreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        SeniorHomeContent(
            uiState = SeniorHomeViewState(
                greetingTitle = "Boa tarde, D. Maria!",
                headerDate = PreviewFixtures.HEADER_DATE,
                currentDose = PreviewFixtures.nextDose,
                takenCount = 2,
                totalCount = 3,
                hasAnyMedication = true,
                isLoading = false,
            ),
            settings = PreviewFixtures.seniorSettings,
            bottomPadding = 120.dp,
        )
    }
}

@Preview(group = "Fase 3 · Sénior", name = "Caixas Sénior", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase3SeniorBoxesPreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        SeniorBoxesContent(
            uiState = SeniorBoxesViewState(
                active = PreviewFixtures.medications,
                isLoading = false,
            ),
            settings = PreviewFixtures.seniorSettings,
            bottomPadding = 120.dp,
        )
    }
}

@Preview(group = "Fase 3 · Sénior", name = "Ajuda Sénior", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase3SeniorHelpPreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        SeniorHelpContent(
            uiState = SeniorHelpViewState(pendingQuestionsCount = 2),
            settings = PreviewFixtures.seniorSettings,
            bottomPadding = 120.dp,
        )
    }
}

@Preview(group = "Fase 3 · Sénior", name = "Lembrete chamada", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase3CallReminderPreview() {
    ULSCareTheme(settings = PreviewFixtures.seniorSettings) {
        CallReminderContent(
            uiState = CallReminderViewState(
                dateLabel = "Quinta-feira, 20 de novembro",
                timeLabel = "20:00",
                medicationId = "m1",
                dateKey = PreviewFixtures.TODAY_KEY,
                doseTime = "20:00",
                medicationTitle = "Metformina 850 mg",
                doseLine = "1 comprimido com o jantar · caixa verde",
                isReady = true,
            )
        )
    }
}

@Preview(group = "Fases 5–6 · Por fazer", name = "Criança (base)", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase5KidsPlaceholderPreview() {
    ULSCareTheme(settings = PreviewFixtures.kidsSettings) {
        TabView(Tab.MISSIONS, PreviewFixtures.kidsSettings, 120.dp)
    }
}

@Preview(group = "Fases 5–6 · Por fazer", name = "Cuidador (base)", showBackground = true, widthDp = 402, heightDp = 874)
@Composable
fun StateFase6CaregiverPlaceholderPreview() {
    ULSCareTheme(settings = PreviewFixtures.caregiverSettings) {
        TabView(Tab.CARE_PANEL, PreviewFixtures.caregiverSettings, 120.dp)
    }
}
