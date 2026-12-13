import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    id("com.google.gms.google-services")
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
}

android {
    namespace = "ipca.healthcode.ulscare"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "ipca.healthcode.ulscare"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "0.1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // cada teste de integração começa com a app acabada de instalar (sem dados)
        testInstrumentationRunnerArguments["clearPackageData"] = "true"

        // Servidor de IA com API compatível com OpenAI (MedGemma), como na Proposta (4.2).
        // Muda-se só o endereço em local.properties (ai.baseUrl, ai.model e ai.key).
        // Sem servidor, a app mostra o texto validado do folheto (Plano B).
        val props = Properties()
        val localFile = rootProject.file("local.properties")
        if (localFile.exists()) localFile.inputStream().use { props.load(it) }
        buildConfigField("String", "AI_BASE_URL", "\"${props.getProperty("ai.baseUrl", "")}\"")
        buildConfigField("String", "AI_MODEL", "\"${props.getProperty("ai.model", "medgemma")}\"")
        buildConfigField("String", "AI_KEY", "\"${props.getProperty("ai.key", "")}\"")
    }

    buildTypes {
        release {
            optimization {
                enable = true
                packageScope = setOf("androidx.**", "kotlin.**", "kotlinx.**")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    testOptions {
        execution = "ANDROIDX_TEST_ORCHESTRATOR"
        // nos testes unitários (JVM) as classes do Android devolvem valores por omissão
        unitTests.isReturnDefaultValues = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.compose.ui)
    implementation(libs.haze)
    implementation(libs.haze.glass)
    implementation(libs.androidx.compose.ui.graphics)
    // Previews do Jetpack Compose no Android Studio
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    // runner e Espresso recentes: as versões antigas não funcionam no Android 17 (API 37)
    androidTestImplementation("androidx.test:runner:1.7.0")
    // carregar em «Usar PIN» no pedido de impressão digital do Android (fora da app)
    androidTestImplementation("androidx.test.uiautomator:uiautomator:2.3.0")
    androidTestUtil("androidx.test:orchestrator:1.5.1")
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    // Ferramentas de renderização e inspeção de Previews no Android Studio (só em debug)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.tooling.data)
    debugImplementation(libs.androidx.customview.poolingcontainer)

    // ViewModel para Compose
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.11.0")

    // firebase (só a Extensão D01: conta do cuidador e partilha)
    implementation(platform("com.google.firebase:firebase-bom:35.1.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    // App Check: o Firestore só aceita pedidos da nossa app (RNF08)
    implementation("com.google.firebase:firebase-appcheck-playintegrity")
    implementation("com.google.firebase:firebase-appcheck-debug")

    // injeção de dependências
    implementation("com.google.dagger:hilt-android:2.60.1")
    ksp("com.google.dagger:hilt-android-compiler:2.60.1")
    implementation("androidx.hilt:hilt-navigation-compose:1.3.0")

    // preferências guardadas só no telemóvel (perfil, nome curto, tema, letra)
    implementation("androidx.datastore:datastore-preferences:1.1.7")
    // impressão digital para desbloquear a app (BiometricPrompt)
    implementation("androidx.biometric:biometric:1.1.0")

    // OCR no telemóvel (versão bundled: funciona logo, mesmo sem rede)
    implementation(libs.mlkit.text.recognition)
    // Código DataMatrix / EAN-13 das caixas, também no telemóvel
    implementation(libs.mlkit.barcode.scanning)

    // Câmara: CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // testes unitários de ViewModels e repositórios
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")

    // base de dados local (Room) — dados de saúde ficam só no telemóvel
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.androidx.room.testing)
    androidTestImplementation(libs.androidx.room.testing)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Tarefas separadas para os dois tipos de teste:
//   ./gradlew unitTests          -> app/src/test (JVM, sem telemóvel)
//   ./gradlew integrationTests   -> app/src/androidTest (emulador ou telemóvel ligado)
tasks.register("unitTests") {
    group = "verification"
    description = "Testes unitários (JVM)"
    dependsOn("testDebugUnitTest")
}
tasks.register("integrationTests") {
    group = "verification"
    description = "Testes de integração no emulador ou telemóvel"
    dependsOn("connectedDebugAndroidTest")
}
