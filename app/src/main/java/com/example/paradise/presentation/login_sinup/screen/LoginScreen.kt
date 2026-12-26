package com.example.paradise.feature.auth.presentation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Lock
import dev.seyfarth.tablericons.outlined.Mail

@Composable
fun LoginScreen(
    onLoggedIn: () -> Unit,
    onSignUp: () -> Unit,
    onForgot: () -> Unit,
    vm: AuthViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(state.success) { if (state.success) onLoggedIn() }

    AuthLayout(title = "Paradise Coffee", subtitle = "Apne account me login karo") {
        AuthTextField(email, { email = it }, "Email", TablerIcons.Outlined.Mail, keyboardType = KeyboardType.Email)
        AuthTextField(
            password, { password = it }, "Password", TablerIcons.Outlined.Lock,
            isPassword = true, imeAction = ImeAction.Done,
            onImeAction = { vm.login(email, password) },
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onForgot) { Text("Password bhool gaye?") }
        }
        AuthMessage(state)
        AuthButton("Login", state.loading) { vm.login(email, password) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("Account nahi hai?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onSignUp) { Text("Sign up karo") }
        }
    }
}