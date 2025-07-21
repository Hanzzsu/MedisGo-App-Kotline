package org.d3ifcool.medisgo.ui.register

import android.content.Intent
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firebase.ui.auth.AuthUI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.util.ResponseStatus

data class RegisterUiState(
    val email: String = "",
    val emailError: Boolean = false,
    val username: String = "",
    val usernameError: Boolean = false,
    val password: String = "",
    val passwordError: Boolean = false,
    val isChecked: Boolean = false,
    val status: ResponseStatus = ResponseStatus.IDLE
)

class RegisterViewModel(
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun setState(state: RegisterUiState) {
        _uiState.value = state
    }

    fun signUp() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(status = ResponseStatus.LOADING)

        viewModelScope.launch(Dispatchers.IO) {
            val result = userRepository.signUp(
                currentState.username,
                currentState.email,
                currentState.password
            )
            _uiState.value = _uiState.value.copy(status = result)
        }
    }

    fun getSignInIntent(): Intent {
        return AuthUI.getInstance().createSignInIntentBuilder()
            .setIsSmartLockEnabled(false) // Disable Smart Lock
            .setAvailableProviders(arrayListOf(AuthUI.IdpConfig.GoogleBuilder().build())).build()
    }

    fun handleSignInResult() {
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.handleSignInResult()
        }
    }

    fun resetStatus() {
        _uiState.value = _uiState.value.copy(status = ResponseStatus.IDLE)
    }

    fun resetForm() {
        _uiState.value = RegisterUiState()
    }
}