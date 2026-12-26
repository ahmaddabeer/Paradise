package com.example.paradise.feature.auth.presentation

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.hilt.navigation.compose.hiltViewModel
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Mail

@Composable
fun ForgotPasswordScreen(
    onBackToLogin: () -> Unit,
    vm: AuthViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    var email by remember { mutableStateOf("") }

    AuthLayout(title = "Password reset", subtitle = "Email likho, hum reset link bhejenge") {
        AuthTextField(
            email, { email = it }, "Email", TablerIcons.Outlined.Mail,
            keyboardType = KeyboardType.Email, imeAction = ImeAction.Done,
            onImeAction = { vm.sendReset(email) },
        )
        AuthMessage(state)
        AuthButton("Reset link bhejo", state.loading) { vm.sendReset(email) }
        TextButton(onClick = onBackToLogin) { Text("Login par wapas jao") }
    }
}