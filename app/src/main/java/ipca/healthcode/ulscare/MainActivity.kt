package ipca.healthcode.ulscare

import android.content.Intent
import android.os.Bundle
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.currentStateAsState
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import dagger.hilt.android.AndroidEntryPoint
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import ipca.healthcode.ulscare.models.Profile
import ipca.healthcode.ulscare.models.Tab
import ipca.healthcode.ulscare.models.UserSettings
import ipca.healthcode.ulscare.ocr.ScanMode
import ipca.healthcode.ulscare.reminders.ReminderReceiver
import ipca.healthcode.ulscare.ui.AppViewModel
import ipca.healthcode.ulscare.ui.appointments.AppointmentEditView
import ipca.healthcode.ulscare.ui.appointments.AppointmentsView
import ipca.healthcode.ulscare.ui.appointments.FallsView
import ipca.healthcode.ulscare.ui.appointments.PlacesView
import ipca.healthcode.ulscare.ui.appointments.PrepareView
import ipca.healthcode.ulscare.ui.appointments.QuestionsView
import ipca.healthcode.ulscare.ui.appointments.SummaryView
import ipca.healthcode.ulscare.ui.appointments.SurgeryView
import ipca.healthcode.ulscare.ui.boxes.AddEditMedicationView
import ipca.healthcode.ulscare.ui.boxes.BoxesView
import ipca.healthcode.ulscare.ui.boxes.DuplicateMedicationView
import ipca.healthcode.ulscare.ui.boxes.MedicationDetailView
import ipca.healthcode.ulscare.ui.boxes.StockView
import ipca.healthcode.ulscare.ui.components.AskContext
import ipca.healthcode.ulscare.ui.components.BoundsRef
import ipca.healthcode.ulscare.ui.components.Dock
import ipca.healthcode.ulscare.ui.components.DockCollapseState
import ipca.healthcode.ulscare.ui.components.LocalDockCollapseState
import ipca.healthcode.ulscare.ui.components.LocalGlassHighLegibility
import ipca.healthcode.ulscare.ui.components.LocalGlassLiveBlur
import ipca.healthcode.ulscare.ui.components.LocalHazeState
import ipca.healthcode.ulscare.ui.components.PlusMenu
import ipca.healthcode.ulscare.ui.components.askHintsFor
import ipca.healthcode.ulscare.ui.guides.GuideDetailView
import ipca.healthcode.ulscare.ui.guides.GuidesView
import ipca.healthcode.ulscare.ui.home.TabView
import ipca.healthcode.ulscare.ui.lock.LockView
import ipca.healthcode.ulscare.ui.lock.PinSetupView
import ipca.healthcode.ulscare.ui.login.LoginView
import ipca.healthcode.ulscare.ui.login.RecoverView
import ipca.healthcode.ulscare.ui.login.RegisterView
import ipca.healthcode.ulscare.ui.scan.ScanCameraView
import ipca.healthcode.ulscare.ui.scan.ScanReviewView
import ipca.healthcode.ulscare.ui.search.SearchView
import ipca.healthcode.ulscare.ui.senior.CallReminderView
import ipca.healthcode.ulscare.ui.senior.SeniorBoxesView
import ipca.healthcode.ulscare.ui.senior.SeniorHelpView
import ipca.healthcode.ulscare.ui.senior.SeniorHomeView
import ipca.healthcode.ulscare.ui.senior.SeniorVoiceSheet
import ipca.healthcode.ulscare.ui.settings.SettingsView
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme
import ipca.healthcode.ulscare.ui.theme.Uls
import ipca.healthcode.ulscare.ui.today.HistoryView
import ipca.healthcode.ulscare.ui.today.NotTakenView
import ipca.healthcode.ulscare.ui.today.TodayView
import ipca.healthcode.ulscare.ui.welcome.WelcomeView

private data class PendingCallReminder(
    val medicationId : String,
    val date : String?,
    val time : String?,
)

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
    private var pendingCallReminder by mutableStateOf<PendingCallReminder?>(null)

    override fun onCreate(savedInstanceState : Bundle?) {
        super.onCreate(savedInstanceState)
        captureReminderIntent(intent)

        enableEdgeToEdge()
        setContent {
            val appViewModel : AppViewModel = hiltViewModel()
            val settings by appViewModel.settings.collectAsState()
            val locked by appViewModel.locked.collectAsState()

            // volta a pedir o desbloqueio depois de 5 minutos fora da app e pára a leitura por voz
            LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
                Speaker.stop()
                appViewModel.onLeaveApp()
            }
            LifecycleEventEffect(Lifecycle.Event.ON_START) { appViewModel.onReturnToApp() }

            // enquanto o DataStore não é lido, só o fundo (evita abrir no ecrã errado)
            val current = settings
            if (current != null && locked != null) {
                LaunchedEffect(current.appLock) {
                    if (current.appLock) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                    }
                }
                ULSCareTheme(settings = current) {
                    // ícones da barra de estado escuros no tema claro e claros no escuro
                    // (e sempre claros sobre CallReminder ou ScanCamera que têm fundo escuro).
                    val dark = Uls.colors.isDark
                    var forceDarkStatusBar by remember { mutableStateOf(false) }
                    LaunchedEffect(dark, forceDarkStatusBar) {
                        val transparent = android.graphics.Color.TRANSPARENT
                        val lightIcons = dark || forceDarkStatusBar
                        enableEdgeToEdge(
                            statusBarStyle = if (lightIcons) SystemBarStyle.dark(transparent)
                                else SystemBarStyle.light(transparent, transparent),
                            navigationBarStyle = if (lightIcons) SystemBarStyle.dark(transparent)
                                else SystemBarStyle.light(transparent, transparent)
                        )
                    }
                    Box(Modifier.fillMaxSize()) {
                        // por baixo do bloqueio a app fica escondida também para o TalkBack
                        ULSCareApp(
                            current,
                            modifier = if (locked == true) Modifier.clearAndSetSemantics {} else Modifier,
                            isLocked = locked == true,
                            pendingCallReminder = pendingCallReminder,
                            onConsumeCallReminder = { pendingCallReminder = null },
                            onForceDarkStatusBar = { forceDarkStatusBar = it },
                            onLargeText = appViewModel::setLargeText,
                            onSaveSeniorQuestion = appViewModel::saveSeniorVoiceQuestion,
                            onReadNextDose = {
                                Speaker.init(this@MainActivity)
                                appViewModel.readNextDoseSummary { speech ->
                                    Speaker.speak(speech)
                                }
                            },
                        )
                        AnimatedVisibility(visible = locked == true, enter = fadeIn(), exit = fadeOut(tween(250))) {
                            LockView(name = current.name, onUnlocked = appViewModel::unlock)
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent : Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureReminderIntent(intent)
    }

    private fun captureReminderIntent(intent : Intent?) {
        val medId = intent?.getStringExtra(ReminderReceiver.EXTRA_MEDICATION_ID)?.takeIf { it.isNotBlank() } ?: return
        val date = intent.getStringExtra(ReminderReceiver.EXTRA_DATE)
        val time = intent.getStringExtra(ReminderReceiver.EXTRA_TIME)
        pendingCallReminder = PendingCallReminder(medId, date, time)
        intent.removeExtra(ReminderReceiver.EXTRA_MEDICATION_ID)
    }
}

@Composable
private fun ULSCareApp(
    settings : UserSettings,
    modifier : Modifier = Modifier,
    isLocked : Boolean = false,
    pendingCallReminder : PendingCallReminder? = null,
    onConsumeCallReminder : () -> Unit = {},
    onForceDarkStatusBar : (Boolean) -> Unit = {},
    onLargeText : (Boolean) -> Unit = {},
    onSaveSeniorQuestion : (text : String, byVoice : Boolean) -> Unit = { _, _ -> },
    onReadNextDose : () -> Unit = {},
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val backStackLifecycleState = backStackEntry?.lifecycle?.currentStateAsState()?.value
    val isSettled = backStackLifecycleState == Lifecycle.State.RESUMED
    val route = backStackEntry?.destination?.route
    val forceDarkStatusBar = route == Screen.CallReminder.route || route == Screen.ScanCamera.route
    LaunchedEffect(forceDarkStatusBar) { onForceDarkStatusBar(forceDarkStatusBar) }
    val currentTab = Tab.fromRoute(route)
    val isBaseScreen = currentTab != null && currentTab in settings.profile.tabs
    val showDock = isBaseScreen || route == Screen.Stock.route
    var plusOpen by rememberSaveable { mutableStateOf(false) }
    var seniorVoiceOpen by rememberSaveable { mutableStateOf(false) }
    val plusBoundsRef = remember { BoundsRef() }
    val context = LocalContext.current
    val hazeState = rememberHazeState()
    val dockCollapseState = remember { DockCollapseState() }
    LaunchedEffect(route) {
        dockCollapseState.expand()
        Speaker.stop()
    }
    LaunchedEffect(settings.profile) {
        if (settings.profile != Profile.SENIOR) seniorVoiceOpen = false
    }
    LaunchedEffect(pendingCallReminder, settings.profile, settings.onboardingDone, isLocked) {
        val reminder = pendingCallReminder ?: return@LaunchedEffect
        if (isLocked) return@LaunchedEffect
        onConsumeCallReminder()
        if (settings.onboardingDone && settings.profile == Profile.SENIOR) {
            navController.navigate(
                Screen.CallReminder.createRoute(
                    medicationId = reminder.medicationId,
                    date = reminder.date,
                    time = reminder.time,
                )
            ) {
                launchSingleTop = true
            }
        }
    }

    val bgBlur by animateDpAsState(
        targetValue = if (plusOpen && Uls.metrics.glassBlur) 18.dp else 0.dp,
        animationSpec = tween(if (Uls.metrics.reduceMotion) 0 else 200),
        label = "plusBgBlur"
    )
    val askContext = when {
        settings.profile == Profile.SENIOR -> AskContext.SENIOR
        route == Screen.Stock.route -> AskContext.STOCK
        currentTab == Tab.BOXES -> AskContext.BOXES
        currentTab == Tab.APPOINTMENTS -> AskContext.APPOINTMENTS
        currentTab == Tab.GUIDES -> AskContext.GUIDES
        route?.startsWith("not_taken") == true || route == Screen.History.route -> AskContext.INTAKE_OR_NOT_TAKEN
        route == Screen.Surgery.route || route == Screen.Falls.route -> AskContext.SURGERY_OR_POST_DISCHARGE
        else -> AskContext.TODAY
    }
    val questionHints = remember(askContext) { askHintsFor(askContext) }

    // destino inicial: o primeiro arranque pede o perfil; depois abre logo no início do perfil
    val startDestination = remember {
        if (settings.onboardingDone) settings.profile.homeRoute else Screen.Welcome.route
    }
    val dockHeight = (if (settings.profile.hasDockQuestion) 150.dp else 94.dp) +
            WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(modifier.fillMaxSize().background(Uls.colors.bg)) {
        // tudo o que fica por trás do vidro da doca (com desfoque total ao abrir o menu +);
        // hazeSource desliga durante transições ou ecrãs sem doca para manter 120fps estáveis.
        Box(
            Modifier
                .fillMaxSize()
                .then(if (bgBlur > 0.dp) Modifier.blur(bgBlur) else Modifier)
                .then(if (Uls.metrics.glassBlur && showDock && isSettled) Modifier.hazeSource(hazeState) else Modifier)
        ) {
            CompositionLocalProvider(LocalDockCollapseState provides dockCollapseState) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = { enterFor(this) },
                exitTransition = { exitFor(this) },
                popEnterTransition = { popEnterFor(this) },
                popExitTransition = { popExitFor(this) },
            ) {
                composable(route = Screen.Welcome.route) {
                    WelcomeView(
                        onContinue = { profile -> navController.goHome(profile) },
                        onLogin = { navController.navigate(Screen.Login.route) }
                    )
                }
                composable(route = Screen.Login.route) {
                    LoginView(
                        onBack = { navController.popBackStack() },
                        onSuccess = { profile -> navController.goHome(profile) },
                        onForgot = { navController.navigate(Screen.Recover.route) },
                        onRegister = { navController.navigate(Screen.Register.route) },
                        onWithoutAccount = { navController.popBackStack() }
                    )
                }
                composable(route = Screen.Register.route) {
                    RegisterView(
                        onBack = { navController.popBackStack() },
                        onSuccess = { profile -> navController.goHome(profile) }
                    )
                }
                composable(route = Screen.Recover.route) {
                    RecoverView(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.Settings.route,
                    enterTransition = { sheetEnter },
                    popExitTransition = { sheetExit },
                ) {
                    SettingsView(
                        onClose = { navController.popBackStack() },
                        onProfileChanged = { profile -> navController.goHome(profile) },
                        onLogin = { navController.navigate(Screen.Login.route) },
                        onRegister = { navController.navigate(Screen.Register.route) },
                        onSetPin = { navController.navigate(Screen.PinSetup.route) }
                    )
                }
                composable(route = Screen.PinSetup.route) {
                    PinSetupView(
                        onBack = { navController.popBackStack() },
                        onDone = { navController.popBackStack() }
                    )
                }
                Tab.entries.forEach { tab ->
                    composable(route = tab.route) {
                        val onSearch = { navController.navigate(Screen.Search.route) }
                        val onProfile = { navController.navigate(Screen.Settings.route) }
                        when (tab) {
                            Tab.TODAY -> TodayView(
                                settings = settings,
                                bottomPadding = dockHeight,
                                onSearch = onSearch,
                                onProfile = onProfile,
                                onHistory = { navController.navigate(Screen.History.route) },
                                onStock = { navController.navigate(Screen.Stock.route) },
                                onNotTaken = { medId, date, time ->
                                    navController.navigate(Screen.NotTaken.createRoute(medId, date, time))
                                },
                                onAppointment = { navController.goToTab(Tab.APPOINTMENTS, settings.profile) },
                                onPlaces = { navController.navigate(Screen.Places.route) },
                                onGuide = { id -> navController.navigate(Screen.GuideDetail.createRoute(id)) },
                                onAddMedication = { navController.navigate(Screen.AddEditMedication.createRoute()) },
                            )
                            Tab.BOXES -> when (settings.profile) {
                                Profile.ADULTO -> BoxesView(
                                    settings = settings,
                                    bottomPadding = dockHeight,
                                    onSearch = onSearch,
                                    onProfile = onProfile,
                                    onMedicationDetail = { id ->
                                        navController.navigate(Screen.MedicationDetail.createRoute(id))
                                    },
                                    onAddMedication = {
                                        navController.navigate(Screen.AddEditMedication.createRoute())
                                    },
                                    onScanCamera = { mode ->
                                        navController.navigate(Screen.ScanCamera.createRoute(mode))
                                    },
                                    onStock = { navController.navigate(Screen.Stock.route) },
                                    onDuplicateCheck = { navController.navigate(Screen.Duplicate.route) },
                                )
                                Profile.SENIOR -> SeniorBoxesView(
                                    settings = settings,
                                    bottomPadding = dockHeight,
                                    onSearch = onSearch,
                                    onProfile = onProfile,
                                    onLargeText = onLargeText,
                                    onMedicationDetail = { id ->
                                        navController.navigate(Screen.MedicationDetail.createRoute(id))
                                    },
                                    onAddMedication = {
                                        navController.navigate(Screen.ScanCamera.createRoute(ScanMode.CODE))
                                    },
                                )
                                else -> TabView(
                                    tab = tab,
                                    settings = settings,
                                    bottomPadding = dockHeight,
                                    onSearch = onSearch,
                                    onProfile = onProfile,
                                    onLargeText = onLargeText,
                                )
                            }
                            Tab.SENIOR_HOME -> SeniorHomeView(
                                settings = settings,
                                bottomPadding = dockHeight,
                                onSearch = onSearch,
                                onProfile = onProfile,
                                onLargeText = onLargeText,
                                onNotTaken = { medId, date, time ->
                                    navController.navigate(Screen.NotTaken.createRoute(medId, date, time))
                                },
                                onOpenBoxes = { navController.goToTab(Tab.BOXES, settings.profile) },
                                onOpenFalls = { navController.navigate(Screen.Falls.route) },
                                onOpenCallReminder = { medId, date, time ->
                                    navController.navigate(Screen.CallReminder.createRoute(medId, date, time))
                                },
                                onAddMedication = {
                                    navController.navigate(Screen.ScanCamera.createRoute(ScanMode.CODE))
                                },
                            )
                            Tab.HELP -> SeniorHelpView(
                                settings = settings,
                                bottomPadding = dockHeight,
                                onSearch = onSearch,
                                onProfile = onProfile,
                                onLargeText = onLargeText,
                                onOpenQuestions = { navController.navigate(Screen.Questions.route) },
                                onOpenFalls = { navController.navigate(Screen.Falls.route) },
                                onTestCallReminder = { navController.navigate(Screen.CallReminder.createRoute()) },
                            )
                            Tab.APPOINTMENTS -> AppointmentsView(
                                settings = settings,
                                bottomPadding = dockHeight,
                                onSearch = onSearch,
                                onProfile = onProfile,
                                onAddEditAppointment = { id ->
                                    navController.navigate(Screen.AppointmentEdit.createRoute(id))
                                },
                                onPrepare = { navController.navigate(Screen.Prepare.route) },
                                onSummary = { navController.navigate(Screen.Summary.route) },
                                onQuestions = { navController.navigate(Screen.Questions.route) },
                                onSurgery = { navController.navigate(Screen.Surgery.route) },
                                onFalls = { navController.navigate(Screen.Falls.route) },
                            )
                            Tab.GUIDES -> GuidesView(
                                settings = settings,
                                bottomPadding = dockHeight,
                                onSearch = onSearch,
                                onProfile = onProfile,
                                onGuideDetail = { id -> navController.navigate(Screen.GuideDetail.createRoute(id)) },
                                onSurgery = { navController.navigate(Screen.Surgery.route) },
                                onFalls = { navController.navigate(Screen.Falls.route) },
                                onPrepare = { navController.navigate(Screen.Prepare.route) },
                            )
                            else -> TabView(
                                tab = tab,
                                settings = settings,
                                bottomPadding = dockHeight,
                                onSearch = onSearch,
                                onProfile = onProfile,
                                onLargeText = onLargeText,
                            )
                        }
                    }
                }
                composable(
                    route = Screen.Search.route,
                    enterTransition = { sheetEnter },
                    popExitTransition = { sheetExit },
                ) {
                    SearchView(
                        onBack = { navController.popBackStack() },
                        onMedication = { id -> navController.navigate(Screen.MedicationDetail.createRoute(id)) },
                        onGuide = { id -> navController.navigate(Screen.GuideDetail.createRoute(id)) },
                        onSurgery = { navController.navigate(Screen.Surgery.route) },
                        onFalls = { navController.navigate(Screen.Falls.route) },
                        onSummary = { navController.navigate(Screen.Summary.route) },
                        onQuestions = { navController.navigate(Screen.Questions.route) },
                    )
                }
                composable(route = Screen.History.route) {
                    HistoryView(
                        onBack = { navController.popBackStack() },
                        onNotTaken = { medId, date, time ->
                            navController.navigate(Screen.NotTaken.createRoute(medId, date, time))
                        },
                        onGuide = { id -> navController.navigate(Screen.GuideDetail.createRoute(id)) },
                        onMedicationDetail = { id -> navController.navigate(Screen.MedicationDetail.createRoute(id)) },
                    )
                }
                composable(
                    route = Screen.NotTaken.route,
                    arguments = listOf(
                        navArgument("medicationId") { type = NavType.StringType },
                        navArgument("date") { type = NavType.StringType },
                        navArgument("time") { type = NavType.StringType },
                    ),
                    enterTransition = { sheetEnter },
                    popExitTransition = { sheetExit },
                ) { entry ->
                    val args = entry.arguments
                    NotTakenView(
                        medicationId = args?.getString("medicationId").orEmpty(),
                        date = args?.getString("date").orEmpty(),
                        time = args?.getString("time").orEmpty(),
                        onBack = { navController.popBackStack() },
                        onQuestions = {
                            navController.popBackStack(Screen.NotTaken.route, inclusive = true)
                            navController.navigate(Screen.Questions.route)
                        },
                    )
                }
                composable(route = Screen.Stock.route) {
                    StockView(
                        onBack = { navController.popBackStack() },
                        onSummary = { navController.navigate(Screen.Summary.route) },
                        onSearch = { navController.navigate(Screen.Search.route) },
                        onMedicationDetail = { id -> navController.navigate(Screen.MedicationDetail.createRoute(id)) },
                        bottomPadding = dockHeight,
                    )
                }
                composable(
                    route = Screen.MedicationDetail.route,
                    arguments = listOf(navArgument("medicationId") { type = NavType.StringType }),
                ) { entry ->
                    val medId = entry.arguments?.getString("medicationId").orEmpty()
                    MedicationDetailView(
                        medicationId = medId,
                        onBack = { navController.popBackStack() },
                        onEdit = { id -> navController.navigate(Screen.AddEditMedication.createRoute(id)) },
                        onGuide = { id -> navController.navigate(Screen.GuideDetail.createRoute(id)) },
                        onStock = { navController.navigate(Screen.Stock.route) },
                    )
                }
                composable(
                    route = Screen.AddEditMedication.route,
                    arguments = listOf(navArgument("medicationId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }),
                    enterTransition = { sheetEnter },
                    popExitTransition = { sheetExit },
                ) { entry ->
                    AddEditMedicationView(
                        medicationId = entry.arguments?.getString("medicationId"),
                        onBack = { navController.popBackStack() },
                        onOpenCamera = {
                            navController.navigate(Screen.ScanCamera.createRoute(ScanMode.BOX))
                        },
                        onDuplicate = { navController.navigate(Screen.Duplicate.route) },
                        onSaved = { navController.popBackStack() },
                    )
                }
                composable(
                    route = Screen.ScanCamera.route,
                    arguments = listOf(navArgument("mode") {
                        type = NavType.StringType
                        defaultValue = ScanMode.CODE.routeArg
                    }),
                    enterTransition = { sheetEnter },
                    popExitTransition = { sheetExit },
                ) { entry ->
                    val mode = ScanMode.fromRouteArg(entry.arguments?.getString("mode"))
                    ScanCameraView(
                        initialMode = mode,
                        onBack = { navController.popBackStack() },
                        onReadyForReview = { navController.navigate(Screen.ScanReview.route) },
                        onManualEntry = {
                            navController.popBackStack()
                            navController.navigate(Screen.AddEditMedication.createRoute())
                        },
                    )
                }
                composable(
                    route = Screen.ScanReview.route,
                    enterTransition = { sheetEnter },
                    popExitTransition = { sheetExit },
                ) {
                    ScanReviewView(
                        onBack = { navController.popBackStack() },
                        onRetryCamera = { navController.popBackStack() },
                        onManualEntry = {
                            navController.popBackStack(Screen.ScanCamera.route, inclusive = true)
                            navController.navigate(Screen.AddEditMedication.createRoute())
                        },
                        onSaved = {
                            navController.popBackStack(Screen.ScanCamera.route, inclusive = true)
                            navController.goToTab(Tab.BOXES, settings.profile)
                        },
                        onDuplicate = {
                            navController.popBackStack(Screen.ScanCamera.route, inclusive = true)
                            navController.navigate(Screen.Duplicate.route)
                        },
                    )
                }
                composable(
                    route = Screen.Duplicate.route,
                    enterTransition = { sheetEnter },
                    popExitTransition = { sheetExit },
                ) {
                    DuplicateMedicationView(
                        onBack = { navController.popBackStack() },
                        onGoBoxes = {
                            navController.popBackStack(Screen.Duplicate.route, inclusive = true)
                            navController.goToTab(Tab.BOXES, settings.profile)
                        },
                        onGoQuestions = {
                            navController.popBackStack(Screen.Duplicate.route, inclusive = true)
                            navController.navigate(Screen.Questions.route)
                        },
                    )
                }
                composable(route = Screen.Questions.route) {
                    QuestionsView(
                        onBack = { navController.popBackStack() },
                        onSummary = { navController.navigate(Screen.Summary.route) },
                    )
                }
                composable(
                    route = Screen.AppointmentEdit.route,
                    arguments = listOf(navArgument("appointmentId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }),
                    enterTransition = { sheetEnter },
                    popExitTransition = { sheetExit },
                ) { entry ->
                    AppointmentEditView(
                        appointmentId = entry.arguments?.getString("appointmentId"),
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(route = Screen.Prepare.route) {
                    PrepareView(
                        onBack = { navController.popBackStack() },
                        onSummary = { navController.navigate(Screen.Summary.route) },
                        onQuestions = { navController.navigate(Screen.Questions.route) },
                    )
                }
                composable(route = Screen.Summary.route) {
                    SummaryView(
                        settings = settings,
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(route = Screen.Surgery.route) {
                    SurgeryView(onBack = { navController.popBackStack() })
                }
                composable(route = Screen.Falls.route) {
                    FallsView(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.GuideDetail.route,
                    arguments = listOf(navArgument("guideId") { type = NavType.StringType }),
                ) { entry ->
                    GuideDetailView(
                        guideId = entry.arguments?.getString("guideId").orEmpty(),
                        onBack = { navController.popBackStack() },
                    )
                }
                composable(route = Screen.Places.route) {
                    PlacesView(onBack = { navController.popBackStack() })
                }
                composable(
                    route = Screen.CallReminder.route,
                    arguments = listOf(
                        navArgument("medicationId") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("date") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                        navArgument("time") {
                            type = NavType.StringType
                            nullable = true
                            defaultValue = null
                        },
                    ),
                    enterTransition = { fadeIn(tween(220)) },
                    popExitTransition = { fadeOut(tween(180)) },
                ) { entry ->
                    CallReminderView(
                        medicationId = entry.arguments?.getString("medicationId"),
                        date = entry.arguments?.getString("date"),
                        time = entry.arguments?.getString("time"),
                        onAnswer = {
                            navController.popBackStack()
                            navController.goToTab(Tab.SENIOR_HOME, settings.profile)
                        },
                        onDismiss = { navController.popBackStack() },
                    )
                }
            }
            }
        }

        CompositionLocalProvider(
            LocalHazeState provides hazeState,
            LocalGlassLiveBlur provides (showDock && isSettled),
            LocalGlassHighLegibility provides (settings.profile == Profile.SENIOR),
        ) {
            AnimatedVisibility(
                visible = showDock,
                enter = slideInVertically(spring(dampingRatio = 0.85f, stiffness = 400f)) { it } + fadeIn(),
                exit = slideOutVertically(tween(220)) { it } + fadeOut(tween(180)),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                Dock(
                    tabs = settings.profile.tabs,
                    current = currentTab,
                    onTab = { tab -> navController.goToTab(tab, settings.profile) },
                    showQuestion = settings.profile.hasDockQuestion,
                    questionHints = questionHints,
                    onQuestion = {
                        if (settings.profile == Profile.SENIOR) {
                            seniorVoiceOpen = true
                        } else {
                            Toast.makeText(context, "As perguntas chegam na fase da IA.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    showPlus = settings.profile.hasPlus,
                    showMic = settings.profile == Profile.SENIOR,
                    questionCollapsed = dockCollapseState.collapsed,
                    isScrolling = dockCollapseState.isScrolling,
                    plusOpen = plusOpen,
                    onPlusBounds = { plusBoundsRef.value = it },
                    onPlus = { plusOpen = true }
                )
            }
            PlusMenu(
                visible = plusOpen && showDock,
                onDismiss = { plusOpen = false },
                plusBoundsProvider = { plusBoundsRef.value },
                onAction = { action ->
                    plusOpen = false
                    when (action.id) {
                        "photo_box" -> navController.navigate(Screen.ScanCamera.createRoute(ScanMode.BOX))
                        "scan_code" -> navController.navigate(Screen.ScanCamera.createRoute(ScanMode.CODE))
                        "prescription" -> navController.navigate(Screen.ScanCamera.createRoute(ScanMode.PRESCRIPTION))
                        "ask" ->
                            Toast.makeText(context, "As perguntas chegam na fase da IA.", Toast.LENGTH_SHORT).show()
                        "log_intake" -> navController.navigate(Screen.History.route)
                        "record_question" -> navController.navigate(Screen.Questions.route)
                        "places" -> navController.navigate(Screen.Places.route)
                        "count_boxes" -> navController.navigate(Screen.Stock.route)
                        "search" -> navController.navigate(Screen.Search.route)
                    }
                }
            )
            if (seniorVoiceOpen && settings.profile == Profile.SENIOR && showDock) {
                SeniorVoiceSheet(
                    title = "Fale comigo, eu ouço",
                    subtitle = "Diga a sua dúvida para guardar para a próxima consulta, ou ouça a próxima toma.",
                    onSaveQuestion = { text, byVoice ->
                        onSaveSeniorQuestion(text, byVoice)
                        seniorVoiceOpen = false
                        Toast.makeText(context, "Dúvida guardada para a próxima consulta.", Toast.LENGTH_SHORT).show()
                    },
                    onDismiss = { seniorVoiceOpen = false },
                    onReadNextDose = onReadNextDose,
                )
            }
        }
    }
}

sealed class Screen(val route : String) {
    object Welcome : Screen("welcome")
    object Login : Screen("login")
    object Register : Screen("register")
    object Recover : Screen("recover")
    object Settings : Screen("settings")
    object PinSetup : Screen("pin_setup")
    object Search : Screen("search")
    object History : Screen("history")
    object NotTaken : Screen("not_taken/{medicationId}/{date}/{time}") {
        fun createRoute(medicationId : String, date : String, time : String) =
            "not_taken/${android.net.Uri.encode(medicationId)}/${android.net.Uri.encode(date)}/${android.net.Uri.encode(time)}"
    }
    object Stock : Screen("stock")
    object MedicationDetail : Screen("medication_detail/{medicationId}") {
        fun createRoute(medicationId : String) = "medication_detail/${android.net.Uri.encode(medicationId)}"
    }
    object AddEditMedication : Screen("medication_edit?medicationId={medicationId}") {
        fun createRoute(medicationId : String? = null) =
            if (medicationId.isNullOrBlank()) "medication_edit"
            else "medication_edit?medicationId=${android.net.Uri.encode(medicationId)}"
    }
    object ScanCamera : Screen("scan_camera?mode={mode}") {
        fun createRoute(mode : ScanMode = ScanMode.CODE) = "scan_camera?mode=${mode.routeArg}"
    }
    object ScanReview : Screen("scan_review")
    object Duplicate : Screen("duplicate")
    object Questions : Screen("questions")
    object AppointmentEdit : Screen("appointment_edit?appointmentId={appointmentId}") {
        fun createRoute(appointmentId : String? = null) =
            if (appointmentId.isNullOrBlank()) "appointment_edit"
            else "appointment_edit?appointmentId=${android.net.Uri.encode(appointmentId)}"
    }
    object Prepare : Screen("prepare")
    object Summary : Screen("summary")
    object Surgery : Screen("surgery")
    object Falls : Screen("falls")
    object GuideDetail : Screen("guide_detail/{guideId}") {
        fun createRoute(guideId : String) = "guide_detail/${android.net.Uri.encode(guideId)}"
    }
    object Places : Screen("places")
    object CallReminder : Screen("call_reminder?medicationId={medicationId}&date={date}&time={time}") {
        fun createRoute(medicationId : String? = null, date : String? = null, time : String? = null) : String {
            val parts = buildList {
                if (!medicationId.isNullOrBlank()) add("medicationId=${android.net.Uri.encode(medicationId)}")
                if (!date.isNullOrBlank()) add("date=${android.net.Uri.encode(date)}")
                if (!time.isNullOrBlank()) add("time=${android.net.Uri.encode(time)}")
            }
            return if (parts.isEmpty()) "call_reminder" else "call_reminder?${parts.joinToString("&")}"
        }
    }
}

// Vai para o início do perfil e limpa a pilha (depois do arranque, de entrar ou de mudar de perfil).
fun NavHostController.goHome(profile : Profile) {
    navigate(profile.homeRoute) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

// Troca de separador sem empilhar ecrãs, guardando o estado de cada um.
// Se estivermos num ecrã secundário com doca (ex.: Stock), descartamo-lo primeiro
// para não prender o separador raiz (Hoje) nesse ecrã ao voltar.
fun NavHostController.goToTab(tab : Tab, profile : Profile) {
    val currentRoute = currentBackStackEntry?.destination?.route
    if (Tab.fromRoute(currentRoute) == null) {
        popBackStack(profile.homeRoute, inclusive = false)
    }
    if (tab.route == profile.homeRoute) {
        if (!popBackStack(profile.homeRoute, inclusive = false)) {
            navigate(profile.homeRoute) {
                popUpTo(graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
        return
    }
    navigate(tab.route) {
        popUpTo(profile.homeRoute) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

// Curvas do iOS usadas no mockup: cubic-bezier(0.32, 0.72, 0, 1).
private val IosEase = CubicBezierEasing(0.32f, 0.72f, 0f, 1f)
private const val PUSH_MS = 420

private fun isTabSwitch(scope : AnimatedContentTransitionScope<NavBackStackEntry>) : Boolean {
    return Tab.fromRoute(scope.initialState.destination.route) != null &&
            Tab.fromRoute(scope.targetState.destination.route) != null
}

private fun tabDirection(scope : AnimatedContentTransitionScope<NavBackStackEntry>) : Int {
    val from = Tab.fromRoute(scope.initialState.destination.route) ?: return 0
    val to = Tab.fromRoute(scope.targetState.destination.route) ?: return 0
    return (Tab.entries.indexOf(to) - Tab.entries.indexOf(from)).coerceIn(-1, 1)
}

// Separadores: troca direcional (±12 % + fade). Outros ecrãs: o novo entra da direita e o antigo recua e escurece.
private fun enterFor(scope : AnimatedContentTransitionScope<NavBackStackEntry>) : EnterTransition =
    if (isTabSwitch(scope)) {
        val dir = tabDirection(scope).let { if (it == 0) 1 else it }
        slideInHorizontally(tween(240, easing = IosEase)) { (it * 0.12f * dir).toInt() } + fadeIn(tween(200))
    } else {
        slideInHorizontally(tween(PUSH_MS, easing = IosEase)) { it }
    }

private fun exitFor(scope : AnimatedContentTransitionScope<NavBackStackEntry>) : ExitTransition =
    if (isTabSwitch(scope)) {
        val dir = tabDirection(scope).let { if (it == 0) 1 else it }
        slideOutHorizontally(tween(200, easing = IosEase)) { -(it * 0.12f * dir).toInt() } + fadeOut(tween(160))
    } else {
        slideOutHorizontally(tween(PUSH_MS, easing = IosEase)) { -it / 4 } + fadeOut(tween(PUSH_MS), targetAlpha = 0.6f)
    }

private fun popEnterFor(scope : AnimatedContentTransitionScope<NavBackStackEntry>) : EnterTransition =
    if (isTabSwitch(scope)) {
        val dir = tabDirection(scope).let { if (it == 0) -1 else it }
        slideInHorizontally(tween(240, easing = IosEase)) { (it * 0.12f * dir).toInt() } + fadeIn(tween(200))
    } else {
        slideInHorizontally(tween(PUSH_MS, easing = IosEase)) { -it / 4 } + fadeIn(tween(PUSH_MS), initialAlpha = 0.6f)
    }

private fun popExitFor(scope : AnimatedContentTransitionScope<NavBackStackEntry>) : ExitTransition =
    if (isTabSwitch(scope)) {
        val dir = tabDirection(scope).let { if (it == 0) -1 else it }
        slideOutHorizontally(tween(200, easing = IosEase)) { -(it * 0.12f * dir).toInt() } + fadeOut(tween(160))
    } else {
        slideOutHorizontally(tween(PUSH_MS, easing = IosEase)) { it }
    }

// Folhas (Definições): sobem de baixo.
private val sheetEnter = slideInVertically(tween(PUSH_MS, easing = IosEase)) { it }
private val sheetExit = slideOutVertically(tween(320, easing = IosEase)) { it }
