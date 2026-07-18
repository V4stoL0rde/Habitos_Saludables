package com.example.habitos_saludables

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.habitos_saludables.network.*
import com.example.habitos_saludables.presentation.habits_list.HabitListScreen
import com.example.habitos_saludables.presentation.habits_list.HabitViewModel
import com.example.habitos_saludables.ui.theme.Habitos_SaludablesTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

// Estados de navegación
enum class Screen { REGISTER, LOGIN, HOME }

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Habitos_SaludablesTheme {
                var currentScreen by remember { mutableStateOf(Screen.REGISTER) }

                // Flujo de navegación
                when (currentScreen) {
                    Screen.REGISTER -> RegisterScreen(onNavigateToLogin = { currentScreen = Screen.LOGIN })
                    Screen.LOGIN -> LoginScreen(onNavigateToHome = { currentScreen = Screen.HOME })
                    Screen.HOME -> {
                        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                            Box(modifier = Modifier.padding(innerPadding)) {
                                val viewModel: HabitViewModel = hiltViewModel()
                                HabitListScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun RegisterScreen(onNavigateToLogin: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(16.dp), Arrangement.Center) {
        Text("Registro", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button(onClick = { scope.launch { RetrofitClient.apiService.registerUser(RegisterRequest(name, email, password)) } }, modifier = Modifier.fillMaxWidth()) { Text("Registrarse") }
        TextButton(onClick = onNavigateToLogin) { Text("¿Ya tienes cuenta? Inicia sesión") }
    }
}

@Composable
fun LoginScreen(onNavigateToHome: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().padding(16.dp), Arrangement.Center) {
        Text("Login", style = MaterialTheme.typography.headlineMedium)
        OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(password, { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth())
        Button(onClick = {
            scope.launch {
                val response = RetrofitClient.apiService.loginUser(LoginRequest(email, password))
                if (response.isSuccessful) onNavigateToHome()
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("Ingresar") }
    }
}