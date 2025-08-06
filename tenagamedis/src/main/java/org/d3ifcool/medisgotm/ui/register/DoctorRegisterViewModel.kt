package org.d3ifcool.medisgotm.ui.register

import android.content.Intent
import android.util.Log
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
import org.d3ifcool.medisgosh.util.MedicalSpecialist
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.model.User

data class RegisterUiState(
    val email: String = "",
    val emailError: Boolean = false,
    val username: String = "",
    val usernameError: Boolean = false,
    val strNumber: String = "",
    val strNumberError: Boolean = false,
    val bank: String = "",
    val bankError: Boolean = false,
    val bankRef: String = "",
    val bankRefError: Boolean = false,
    val roleType: MedicalSpecialist? = null,
    val roleTypeError: Boolean = false,
    val password: String = "",
    val passwordError: Boolean = false,
    val isChecked: Boolean = false,
    val status: ResponseStatus = ResponseStatus.IDLE,
    val isEditMode: Boolean = false,
    val userId: String? = null,
    val userData: User? = null
)

class DoctorRegisterViewModel(
    private val userRepository: UserRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun setState(state: RegisterUiState) {
        _uiState.value = state
    }

    // Initialize for edit mode
    fun initializeForEdit(userId: String) {
        _uiState.value = _uiState.value.copy(
            isEditMode = true,
            userId = userId,
            status = ResponseStatus.LOADING
        )

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val user = userRepository.getUserById(userId)
                if (user != null) {
                    val roleType = user.employeeData?.type?.let { typeString ->
                        MedicalSpecialist.entries.find { it.displayName == typeString }
                    }

                    _uiState.value = _uiState.value.copy(
                        userData = user,
                        username = user.name ?: "",
                        email = user.email ?: "",
                        strNumber = user.employeeData?.strNumber ?: "",
                        bank = user.employeeData?.bankName ?: "",
                        bankRef = user.employeeData?.accountNumber ?: "",
                        roleType = roleType,
                        password = "", // Don't populate password for security
                        isChecked = true, // Assume terms were already accepted
                        status = ResponseStatus.IDLE
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        status = ResponseStatus.FAILED.apply {
                            updateMessage("User data not found")
                        }
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    status = ResponseStatus.FAILED.apply {
                        updateMessage("Failed to load user data: ${e.localizedMessage}")
                    }
                )
            }
        }
    }

    fun signUp() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(status = ResponseStatus.LOADING)

        viewModelScope.launch(Dispatchers.IO) {
            val result = if (currentState.isEditMode && currentState.userId != null) {
                // Update existing user
                updateUserData()
            } else {
                // Create new user
                userRepository.signUpTenagaMedis(
                    currentState.username,
                    currentState.email,
                    currentState.strNumber,
                    currentState.bank,
                    currentState.bankRef,
                    currentState.roleType ?: MedicalSpecialist.DOKTER_KULIT,
                    currentState.password
                )
            }
            _uiState.value = _uiState.value.copy(status = result)
        }
    }

    private suspend fun updateUserData(): ResponseStatus {
        val currentState = _uiState.value
        return try {
            val result = userRepository.updateUserRegistrationData(
                userId = currentState.userId!!,
                username = currentState.username,
                email = currentState.email,
                strNumber = currentState.strNumber,
                bank = currentState.bank,
                bankRef = currentState.bankRef,
                roleType = currentState.roleType ?: MedicalSpecialist.DOKTER_KULIT,
                password = if (currentState.password.isNotEmpty()) currentState.password else null
            )
            result
        } catch (e: Exception) {
            ResponseStatus.FAILED.apply {
                updateMessage("Failed to update user data: ${e.localizedMessage}")
            }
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

    fun isFormValid(): Boolean {
        val state = _uiState.value
        var isValid = true

        if (state.email.isEmpty()) {
            Log.d("FormValidation", "Email is empty")
            isValid = false
        }
        if (state.username.isEmpty()) {
            Log.d("FormValidation", "Username is empty")
            isValid = false
        }
        if (state.strNumber.isEmpty()) {
            Log.d("FormValidation", "StrNumber is empty")
            isValid = false
        }
        if (state.bank.isEmpty()) {
            Log.d("FormValidation", "Bank is empty")
            isValid = false
        }
        if (state.bankRef.isEmpty()) {
            Log.d("FormValidation", "BankRef is empty")
            isValid = false
        }
        if (!state.isEditMode && state.password.isEmpty()) {
            Log.d("FormValidation", "Password is empty")
            isValid = false
        }
        if (state.roleType == null) {
            Log.d("FormValidation", "RoleType is null")
            isValid = false
        }

        return isValid
    }
}