package com.taskmanager.app.presentation.screen.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.taskmanager.app.presentation.navigation.Screen
import com.taskmanager.app.presentation.theme.Primary

@Composable
fun RegisterScreen(navController: NavController, vm: AuthViewModel = hiltViewModel()) {
    var fullName by remember { mutableStateOf("") }
    var email    by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm  by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf("") }
    val state by vm.state.collectAsState()

    LaunchedEffect(state) {
        if (state is AuthState.Success)
            navController.navigate(Screen.Home.route) { popUpTo(Screen.Login.route) { inclusive = true } }
    }

    Scaffold(topBar = {
        TopAppBar(title = { Text("Create Account") },
            navigationIcon = { IconButton({ navController.popBackStack() }) { Icon(Icons.Default.ArrowBack, null) } })
    }) { padding ->
        Column(Modifier.padding(padding).padding(24.dp)) {
            OutlinedTextField(fullName, { fullName = it }, label = { Text("Full name") }, modifier = Modifier.fillMaxWidth())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email))
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(password, { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation())
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(confirm, { confirm = it }, label = { Text("Confirm password") }, modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation())

            val errMsg = localError.ifEmpty { (state as? AuthState.Error)?.msg ?: "" }
            if (errMsg.isNotEmpty()) { Spacer(Modifier.height(8.dp)); Text(errMsg, color = MaterialTheme.colorScheme.error, fontSize = 12.sp) }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = {
                    localError = ""
                    if (password != confirm) { localError = "Passwords do not match"; return@Button }
                    vm.register(fullName.trim(), email.trim(), password)
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = state !is AuthState.Loading,
                colors = ButtonDefaults.buttonColors(containerColor = Primary)
            ) {
                if (state is AuthState.Loading) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                else Text("Register", fontSize = 16.sp)
            }
        }
    }
}
