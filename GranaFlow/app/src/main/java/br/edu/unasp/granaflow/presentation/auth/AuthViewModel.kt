package br.edu.unasp.granaflow.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.edu.unasp.granaflow.core.Validators
import br.edu.unasp.granaflow.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val isRegister: Boolean = false,
    val loading: Boolean = false,
    val error: String? = null,
    val message: String? = null
)

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    fun onName(value: String) = _state.update { it.copy(name = value, error = null) }
    fun onEmail(value: String) = _state.update { it.copy(email = value, error = null) }
    fun onPassword(value: String) = _state.update { it.copy(password = value, error = null) }
    fun toggleMode() = _state.update { it.copy(isRegister = !it.isRegister, error = null) }
    fun clearMessage() = _state.update { it.copy(message = null) }

    fun googleUnavailable() = _state.update {
        it.copy(message = "O login com Google ainda não está disponível. Use e-mail e senha.")
    }

    fun submit() {
        val s = _state.value
        val error = when {
            s.isRegister && s.name.isBlank() -> "Informe seu nome."
            !Validators.isEmail(s.email) -> "Informe um e-mail válido."
            !Validators.isPassword(s.password) -> "A senha precisa ter pelo menos 6 caracteres."
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(error = error) }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val result = if (s.isRegister) {
                repository.register(s.name, s.email, s.password)
            } else {
                repository.login(s.email, s.password)
            }
            _state.update {
                it.copy(
                    loading = false,
                    error = result.exceptionOrNull()?.message,
                    password = if (result.isSuccess) "" else it.password
                )
            }
        }
    }

    fun resetPassword(name: String, email: String, newPassword: String, onDone: () -> Unit) {
        val error = when {
            name.isBlank() -> "Informe o nome cadastrado."
            !Validators.isEmail(email) -> "Informe um e-mail válido."
            !Validators.isPassword(newPassword) -> "A nova senha precisa ter pelo menos 6 caracteres."
            else -> null
        }
        if (error != null) {
            _state.update { it.copy(message = error) }
            return
        }
        viewModelScope.launch {
            val result = repository.resetPassword(name, email, newPassword)
            if (result.isSuccess) {
                _state.update { it.copy(message = "Senha redefinida. Entre com a nova senha.", email = email.trim()) }
                onDone()
            } else {
                _state.update { it.copy(message = result.exceptionOrNull()?.message) }
            }
        }
    }
}
