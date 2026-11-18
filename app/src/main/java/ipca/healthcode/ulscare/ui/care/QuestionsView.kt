package ipca.healthcode.ulscare.ui.care

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.LOCALE_PT
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.models.Question
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun QuestionsView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    onScreenText : (String) -> Unit = {}
){
    val viewModel : QuestionsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    // Gravar uma pergunta: o Android passa a voz para texto
    val recordQuestion = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val text = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            text?.let { viewModel.save(it, byVoice = true) }
        }
    }

    LaunchedEffect(Unit) {
        viewModel.fetchQuestions()
    }

    LaunchedEffect(uiState.questions) {
        onScreenText("O que gostava de perguntar na consulta? " +
                uiState.questions.joinToString(". ") { it.text ?: "" })
    }

    QuestionsViewContent(
        modifier = modifier,
        uiState = uiState,
        suggestions = viewModel.suggestions,
        onNewQuestion = viewModel::editNewQuestion,
        onSave = { viewModel.save() },
        onSuggestion = { viewModel.save(it) },
        onAnswered = viewModel::markAnswered,
        onRecord = {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, LOCALE_PT.toLanguageTag())
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Diga a sua pergunta")
            }
            recordQuestion.launch(intent)
        },
        onShare = {
            val intentShare = Intent(Intent.ACTION_SEND)
            intentShare.setType("text/plain")
            intentShare.putExtra(Intent.EXTRA_TEXT, viewModel.summary())
            context.startActivity(Intent.createChooser(intentShare, "Partilhar"))
        }
    )
}

@Composable
fun QuestionsViewContent(
    modifier: Modifier = Modifier,
    uiState : QuestionsViewState = QuestionsViewState(),
    suggestions : List<String> = emptyList(),
    onNewQuestion : (String) -> Unit = {},
    onSave : () -> Unit = {},
    onSuggestion : (String) -> Unit = {},
    onAnswered : (Question) -> Unit = {},
    onRecord : () -> Unit = {},
    onShare : () -> Unit = {}
){
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                "O que gostava de perguntar na consulta?",
                modifier = Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.titleLarge
            )
            Text("Escolha uma ou mais perguntas, escreva ou grave.", style = MaterialTheme.typography.bodyMedium)
        }
        items(suggestions) { suggestion ->
            OutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onSuggestion(suggestion) }
            ) {
                Text(suggestion)
            }
        }
        item {
            OutlinedTextField(
                value = uiState.newQuestion,
                onValueChange = onNewQuestion,
                label = { Text("Escrever uma pergunta") },
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(modifier = Modifier.weight(1f), onClick = onSave) {
                    Text("Guardar")
                }
                OutlinedButton(modifier = Modifier.weight(1f), onClick = onRecord) {
                    Icon(painterResource(R.drawable.ic_mic), contentDescription = null)
                    Text(" Gravar")
                }
            }
            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
            Text(
                "As minhas perguntas",
                modifier = Modifier.padding(top = 8.dp),
                style = MaterialTheme.typography.titleLarge
            )
        }
        items(uiState.questions) { question ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onAnswered(question) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = question.answered ?: false,
                    onCheckedChange = { onAnswered(question) }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(question.text ?: "", style = MaterialTheme.typography.bodyLarge)
                    if (question.byVoice == true) {
                        Text("Gravada por voz", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
        item {
            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                onClick = onShare
            ) {
                Text("Levar à consulta (partilhar resumo)")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun QuestionsViewPreview() {
    ULSCareTheme {
        QuestionsViewContent(
            suggestions = listOf("Para que serve este medicamento?", "O que devo vigiar em casa?"),
            uiState = QuestionsViewState(
                questions = listOf(Question(text = "Posso beber chá de camomila?", byVoice = true))
            )
        )
    }
}
