package ipca.healthcode.ulscare.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import ipca.healthcode.ulscare.Screen
import ipca.healthcode.ulscare.ui.theme.ULSCareTheme

@Composable
fun LoginView (
    modifier: Modifier = Modifier,
    navController : NavController = rememberNavController()
){
    val viewModel : LoginViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()

    LoginViewContent(
        modifier = modifier,
        uiState = uiState,
        onName = viewModel::updateName,
        onEmail = viewModel::updateEmail,
        onPassword = viewModel::updatePassword,
        onToggleRegister = viewModel::toggleRegister,
        onSubmit = {
            viewModel.submit {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Login.route) { inclusive = true }
                }
            }
        }
    )
}

@Composable
fun LoginViewContent(
    modifier: Modifier = Modifier,
    uiState : LoginViewState = LoginViewState(),
    onName : (String) -> Unit = {},
    onEmail : (String) -> Unit = {},
    onPassword : (String) -> Unit = {},
    onToggleRegister : () -> Unit = {},
    onSubmit : () -> Unit = {}
){
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        Text(
            "ULS Care",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Cuidar com clareza. Informação e apoio, ao seu ritmo.",
            modifier = Modifier.padding(bottom = 24.dp),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        if (uiState.isRegister) {
            OutlinedTextField(
                value = uiState.name,
                label = { Text("Nome") },
                onValueChange = onName,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
        OutlinedTextField(
            value = uiState.email,
            label = { Text("Email") },
            onValueChange = onEmail,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
        OutlinedTextField(
            value = uiState.password,
            label = { Text("Palavra-passe") },
            onValueChange = onPassword,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
        uiState.error?.let {
            Text(
                it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(8.dp)
            )
        }
        Button(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            onClick = onSubmit,
            enabled = !uiState.isLoading
        ) {
            Text(if (uiState.isRegister) "Criar conta" else "Entrar")
            if (uiState.isLoading){
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
        TextButton(onClick = onToggleRegister) {
            Text(if (uiState.isRegister) "Já tenho conta" else "Ainda não tenho conta")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun LoginViewPreview(){
    ULSCareTheme {
        LoginViewContent()
    }
}
