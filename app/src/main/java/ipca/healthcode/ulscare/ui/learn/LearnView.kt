package ipca.healthcode.ulscare.ui.learn

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.R
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.models.Lesson
import ipca.healthcode.ulscare.ui.components.MenuRow
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun LearnView(
    modifier: Modifier = Modifier,
    navController: NavController = rememberNavController(),
    onScreenText : (String) -> Unit = {}
){
    val viewModel : LearnViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchLessons()
    }

    LaunchedEffect(uiState.lessons) {
        onScreenText(uiState.lessons.joinToString(". ") { it.title ?: "" })
    }

    LearnViewContent(
        modifier = modifier,
        uiState = uiState,
        onOpen = { lesson ->
            navController.navigate(Screen.Lesson.route.replace("{lessonId}", lesson.id ?: ""))
        }
    )
}

@Composable
fun LearnViewContent(
    modifier: Modifier = Modifier,
    uiState : LearnViewState = LearnViewState(),
    onOpen : (Lesson) -> Unit = {}
){
    LazyColumn(modifier = modifier.fillMaxSize()) {
        items(uiState.lessons) { lesson ->
            MenuRow(
                icon = R.drawable.ic_learn,
                title = lesson.title ?: "",
                subtitle = lesson.summary ?: "",
                onClick = { onOpen(lesson) }
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LearnViewPreview() {
    ULSCareTheme {
        LearnViewContent(uiState = LearnViewState(lessons = Lesson.defaults()))
    }
}
