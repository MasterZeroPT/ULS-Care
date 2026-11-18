package ipca.healthcode.ulscare.ui.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import ipca.healthcode.ulscare.Speaker
import ipca.healthcode.ulscare.models.Lesson
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun LessonView(
    modifier: Modifier = Modifier,
    lessonId : String,
    onScreenText : (String) -> Unit = {}
){
    val viewModel : LearnViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchLessons()
    }

    val lesson = viewModel.lesson(lessonId)
    LaunchedEffect(uiState.lessons) {
        lesson?.let { onScreenText(it.toSpeech()) }
    }

    lesson?.let {
        LessonViewContent(
            modifier = modifier,
            lesson = it,
            onListen = { Speaker.speak(it.toSpeech()) }
        )
    } ?: Text("Conteúdo não encontrado.", modifier = Modifier.padding(16.dp))
}

fun Lesson.toSpeech() : String {
    return "$title. $body. ${checklist?.joinToString(". ") ?: ""}"
}

@Composable
fun LessonViewContent(
    modifier: Modifier = Modifier,
    lesson : Lesson,
    onListen : () -> Unit = {}
){
    // A lista de verificação é só no ecrã: serve para a pessoa rever com quem a ajuda.
    val checked = remember(lesson.id) { mutableStateListOf<String>() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(lesson.title ?: "", style = MaterialTheme.typography.headlineMedium)
        Text(lesson.body ?: "", style = MaterialTheme.typography.bodyLarge)
        Button(
            modifier = Modifier.fillMaxWidth(),
            onClick = onListen
        ) {
            Text("Ouvir a dica")
        }
        lesson.checklist?.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = checked.contains(item),
                    onCheckedChange = { isChecked ->
                        if (isChecked) checked.add(item) else checked.remove(item)
                    }
                )
                Text(item, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Text(
            "Conteúdo de exemplo. Os textos finais são validados e publicados pela ULSBE.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.secondary
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LessonViewPreview() {
    ULSCareTheme {
        LessonViewContent(lesson = Lesson.defaults().first())
    }
}
