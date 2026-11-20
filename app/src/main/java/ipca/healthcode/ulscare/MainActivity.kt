package ipca.healthcode.ulscare

import ipca.healthcode.ulscare.ui.prescription.PrescriptionView
import ipca.healthcode.ulscare.ui.scan.ScanView
import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import ipca.healthcode.ulscare.reminders.ReminderReceiver
import ipca.healthcode.ulscare.ui.care.CareView
import ipca.healthcode.ulscare.ui.care.QuestionsView
import ipca.healthcode.ulscare.ui.caregiver.CaregiverView
import ipca.healthcode.ulscare.ui.components.MyBottomBar
import ipca.healthcode.ulscare.ui.components.MyTopBar
import ipca.healthcode.ulscare.ui.help.HelpView
import ipca.healthcode.ulscare.ui.home.HomeView
import ipca.healthcode.ulscare.ui.learn.LearnView
import ipca.healthcode.ulscare.ui.learn.LessonView
import ipca.healthcode.ulscare.ui.login.LoginView
import ipca.healthcode.ulscare.ui.medication.AddMedicationView
import ipca.healthcode.ulscare.ui.medication.MedicationDetailView
import ipca.healthcode.ulscare.ui.medication.MedicationsView
import ipca.healthcode.ulscare.ui.settings.SettingsView
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        installAppCheck(this)
        Speaker.init(this)
        ReminderReceiver.createChannel(this)

        val preferences = getSharedPreferences("settings", MODE_PRIVATE)

        setContent {
            val navController = rememberNavController()
            var title by remember { mutableStateOf("ULS Care") }
            var subtitle by remember { mutableStateOf("") }
            var isBaseScreen by remember { mutableStateOf(true) }
            var showBars by remember { mutableStateOf(true) }
            var screenText by remember { mutableStateOf("") }
            var bigText by remember { mutableStateOf(preferences.getBoolean("bigText", false)) }
            var personName by remember { mutableStateOf(Firebase.auth.currentUser?.displayName ?: "") }

            val notificationPermission = rememberLauncherForActivityResult(
                ActivityResultContracts.RequestPermission()
            ) { }

            LaunchedEffect(Unit) {
                val currentUser = Firebase.auth.currentUser
                if (currentUser != null) {
                    navController.navigate(Screen.Home.route)
                } else {
                    navController.navigate(Screen.Login.route)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }

            val toggleBigText = {
                bigText = !bigText
                preferences.edit().putBoolean("bigText", bigText).apply()
            }

            ULSCareTheme(bigText = bigText) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        if (showBars) {
                            MyTopBar(
                                navController = navController,
                                title = title,
                                subtitle = subtitle,
                                personName = personName,
                                isBaseScreen = isBaseScreen,
                                onListen = { Speaker.speak("$title. $subtitle. $screenText") },
                                onBigText = toggleBigText,
                                actions = {
                                    IconButton(
                                        onClick = {
                                            navController.navigate(Screen.Settings.route)
                                        }
                                    ) {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_settings),
                                            contentDescription = "Definições"
                                        )
                                    }
                                }
                            )
                        }
                    },
                    bottomBar = {
                        if (showBars) {
                            MyBottomBar(navController = navController)
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Login.route) {
                            showBars = false
                            LoginView(navController = navController)
                        }
                        composable(Screen.Home.route) {
                            // o nome pode ter mudado (conta acabada de criar ou outra sessão)
                            personName = Firebase.auth.currentUser?.displayName ?: ""
                            showBars = true
                            isBaseScreen = true
                            title = "${greeting()}${if (personName.isNotEmpty()) ", $personName" else ""}."
                            subtitle = "Vamos cuidar de si, um passo de cada vez."
                            HomeView(
                                navController = navController,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.Medications.route) {
                            showBars = true
                            isBaseScreen = true
                            title = "As minhas caixas"
                            subtitle = "Reconheça a embalagem. Confirme o nome."
                            MedicationsView(
                                navController = navController,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.PatientMedications.route) { backStackEntry ->
                            val patientId = backStackEntry.arguments?.getString("patientId")!!
                            val patientName = backStackEntry.arguments?.getString("patientName") ?: ""
                            showBars = true
                            isBaseScreen = false
                            title = "Caixas de $patientName"
                            subtitle = "Acompanhamento autorizado pelo utente."
                            MedicationsView(
                                navController = navController,
                                patientId = patientId,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.AddMedication.route) {
                            showBars = true
                            isBaseScreen = false
                            title = "Adicionar uma caixa"
                            subtitle = "Copie as indicações que recebeu."
                            screenText = "A fotografia ajuda a reconhecer a caixa. Os campos devem ser confirmados por si."
                            AddMedicationView(navController = navController)
                        }
                        composable(Screen.Scan.route) {
                            showBars = true
                            isBaseScreen = false
                            title = "Confirmar a caixa"
                            subtitle = "Aponte ao código quadrado da embalagem."
                            ScanView(
                                navController = navController,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.Prescription.route) {
                            showBars = true
                            isBaseScreen = false
                            title = "Fotografar receita"
                            subtitle = "A fotografia nunca sai do telemóvel."
                            PrescriptionView(
                                navController = navController,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.MedicationDetail.route) { backStackEntry ->
                            val patientId = backStackEntry.arguments?.getString("patientId")!!
                            val medicationId = backStackEntry.arguments?.getString("medicationId")!!
                            showBars = true
                            isBaseScreen = false
                            title = "O meu medicamento"
                            subtitle = "Informação introduzida por si ou pelo cuidador."
                            MedicationDetailView(
                                navController = navController,
                                patientId = patientId,
                                medicationId = medicationId,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.Care.route) {
                            showBars = true
                            isBaseScreen = true
                            title = "Os meus cuidados"
                            subtitle = "Preparar, perguntar e regressar a casa."
                            screenText = "Em que momento está? Vou à consulta. Vou ser operado. Vou para casa. Quero evitar quedas. Sou cuidador."
                            CareView(navController = navController)
                        }
                        composable(Screen.Questions.route) {
                            showBars = true
                            isBaseScreen = false
                            title = "Preparar a consulta"
                            subtitle = "Uma pergunta de cada vez."
                            QuestionsView(
                                navController = navController,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.Learn.route) {
                            showBars = true
                            isBaseScreen = true
                            title = "Aprender a cuidar"
                            subtitle = "Informação simples, para ouvir e ver."
                            LearnView(
                                navController = navController,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.Lesson.route) { backStackEntry ->
                            val lessonId = backStackEntry.arguments?.getString("lessonId")!!
                            showBars = true
                            isBaseScreen = false
                            title = "Uma dica em 1 minuto"
                            subtitle = "Para cuidar com mais segurança."
                            LessonView(
                                lessonId = lessonId,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.Help.route) {
                            showBars = true
                            isBaseScreen = false
                            title = "Preciso de ajuda"
                            subtitle = "Escolha o contacto de que precisa."
                            screenText = "112, emergência. SNS 24, 808 24 24 24. Gabinete do Cidadão da sua unidade."
                            HelpView()
                        }
                        composable(Screen.Caregiver.route) {
                            showBars = true
                            isBaseScreen = false
                            title = "Apoiar quem cuida"
                            subtitle = "Partilhar e acompanhar com autorização."
                            CaregiverView(
                                navController = navController,
                                onScreenText = { screenText = it }
                            )
                        }
                        composable(Screen.Settings.route) {
                            showBars = true
                            isBaseScreen = false
                            title = "Usar à minha maneira"
                            subtitle = "Ajuste a leitura e o som."
                            screenText = "Pode usar letra maior e ouvir cada ecrã."
                            SettingsView(
                                navController = navController,
                                bigText = bigText,
                                onBigText = toggleBigText
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        Speaker.shutdown()
        super.onDestroy()
    }
}

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Home : Screen("home")
    object Medications : Screen("medications")
    object PatientMedications : Screen("patient_medications/{patientId}/{patientName}")
    object AddMedication : Screen("add_medication")
    object MedicationDetail : Screen("medication_detail/{patientId}/{medicationId}")
    object Care : Screen("care")
    object Questions : Screen("questions")
    object Learn : Screen("learn")
    object Lesson : Screen("lesson/{lessonId}")
    object Help : Screen("help")
    object Caregiver : Screen("caregiver")
    object Settings : Screen("settings")
    object Scan : Screen("scan")
    object Prescription : Screen("prescription")
}
