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
import dev.seyfarth.tablericons.outlined.User

@Composable
fun SignUpScreen(
    onSignedUp: () -> Unit,
    onBackToLogin: () -> Unit,
    vm: AuthViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    LaunchedEffect(state.success) { if (state.success) onSignedUp() }

    AuthLayout(title = "Naya account", subtitle = "Kuch hi second me account banao") {
        AuthTextField(name, { name = it }, "Naam", TablerIcons.Outlined.User)
        AuthTextField(email, { email = it }, "Email", TablerIcons.Outlined.Mail, keyboardType = KeyboardType.Email)
        AuthTextField(password, { password = it }, "Password (6+ akshar)", TablerIcons.Outlined.Lock, isPassword = true)
        AuthTextField(
            confirm, { confirm = it }, "Password dobara likho", TablerIcons.Outlined.Lock,
            isPassword = true, imeAction = ImeAction.Done,
            onImeAction = { vm.signUp(name, email, password, confirm) },
        )
        AuthMessage(state)
        AuthButton("Account banao", state.loading) { vm.signUp(name, email, password, confirm) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Text("Pehle se account hai?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onBackToLogin) { Text("Login karo") }
        }
    }
}