package com.example.paradise.feature.auth.presentation

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.paradise.feature.auth.domain.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AuthUiState(
    val loading: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val success: Boolean = false,
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: AuthRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun login(email: String, password: String) {
        val e = email.trim()
        if (!isValidEmail(e)) return fail("Sahi email likho")
        if (password.isEmpty()) return fail("Password likho")
        launchAuth { repo.login(e, password) }
    }

    fun signUp(name: String, email: String, password: String, confirm: String) {
        val e = email.trim()
        if (name.isBlank()) return fail("Naam likho")
        if (!isValidEmail(e)) return fail("Sahi email likho")
        if (password.length < 6) return fail("Password kam se kam 6 akshar ka rakho")
        if (password != confirm) return fail("Dono password match nahi kar rahe")
        launchAuth { repo.signUp(name.trim(), e, password) }
    }

    fun sendReset(email: String) {
        val e = email.trim()
        if (!isValidEmail(e)) return fail("Sahi email likho")
        launchAuth(
            successInfo = "Agar is email ka account hai to reset link bhej diya hai. Inbox aur spam dono dekho.",
        ) { repo.sendPasswordReset(e) }
    }

    private fun fail(message: String) {
        _state.value = AuthUiState(error = message)
    }

    private fun isValidEmail(email: String) = Patterns.EMAIL_ADDRESS.matcher(email).matches()

    private fun launchAuth(successInfo: String? = null, block: suspend () -> Result<Unit>) {
        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            _state.value = block().fold(
                onSuccess = { AuthUiState(success = successInfo == null, info = successInfo) },
                onFailure = { AuthUiState(error = it.message) },
            )
        }
    }
}