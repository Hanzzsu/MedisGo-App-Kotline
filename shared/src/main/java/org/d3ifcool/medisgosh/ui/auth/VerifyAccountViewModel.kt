package org.d3ifcool.medisgosh.ui.auth

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.util.ResponseStatus

class VerifyAccountViewModel(
    private val userRepository: UserRepository
) : ViewModel() {

    var status = mutableStateOf(ResponseStatus.IDLE)
        private set

    var accountCheckStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var userAccountStatus = mutableStateOf<User?>(null)
        private set

    fun submitEmail(email: String) {
        status.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            status.value = userRepository.submitForgotPassword(email)
        }
    }

    fun checkAccountStatus(email: String) {
        accountCheckStatus.value = ResponseStatus.LOADING
        userAccountStatus.value = null

        viewModelScope.launch(Dispatchers.IO) {
            try {
                val user = userRepository.getUserByEmail(email)
                if (user != null) {
                    userAccountStatus.value = user
                    user.id?.let { userRepository.registerAcceptedEmployeeToAuth(it) }
                    accountCheckStatus.value = ResponseStatus.SUCCESS.apply {
                        updateMessage("Account found")
                    }
                } else {
                    accountCheckStatus.value = ResponseStatus.FAILED.apply {
                        updateMessage("Account not found")
                    }
                }
            } catch (e: Exception) {
                accountCheckStatus.value = ResponseStatus.FAILED.apply {
                    updateMessage("Error checking account: ${e.localizedMessage}")
                }
            }
        }
    }

    fun resetStatus() {
        status.value = ResponseStatus.IDLE
    }

    fun resetAccountCheckStatus() {
        accountCheckStatus.value = ResponseStatus.IDLE
        userAccountStatus.value = null
    }

    override fun onCleared() {
        super.onCleared()
        status.value = ResponseStatus.IDLE
        accountCheckStatus.value = ResponseStatus.IDLE
        userAccountStatus.value = null
    }
}