package org.d3ifcool.medisgotm.ui.profile

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.model.CompletedOrderDTO
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.repository.ServiceRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.util.ResponseStatus

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val serviceRepository: ServiceRepository,
) : ViewModel() {

    var fetchStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var submissionStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var profileData = mutableStateOf<User?>(null)
        private set

    var reviews = mutableStateOf<List<CompletedOrderDTO>?>(null)
        private set

    var updateHariLiburStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    init {
        observeProfileData()
        getReviews()
    }

    fun observeProfileData() {
        fetchStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getProfileData(
                onDataUpdated = {
                    fetchStatus.value = ResponseStatus.SUCCESS
                    profileData.value = it
                },
                onError = {
                    fetchStatus.value = ResponseStatus.FAILED.apply {
                        updateMessage("Failed: ${it.message}")
                    }
                }
            )
        }
    }

    fun getReviews() {
        viewModelScope.launch(Dispatchers.IO) {
            reviews.value = serviceRepository.getReviews()
        }
    }

    fun updateHariLibur(newHariLibur: List<String>) {
        updateHariLiburStatus.value = ResponseStatus.LOADING
        viewModelScope.launch {
            try {
                updateHariLiburStatus.value = userRepository.updateHariLibur(newHariLibur)

            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error updating hari libur: ${e.message}", e)
                updateHariLiburStatus.value = ResponseStatus.FAILED.apply {
                    updateMessage("Gagal memperbarui hari libur: ${e.localizedMessage}")
                }
            }
        }
    }

    fun resetUpdateHariLiburStatus() {
        updateHariLiburStatus.value = ResponseStatus.IDLE
    }

    fun logout() {
        submissionStatus.value = ResponseStatus.LOADING
        viewModelScope.launch {
            submissionStatus.value = userRepository.signOut()
        }
    }

    override fun onCleared() {
        userRepository.removeListener()
        super.onCleared()
    }
}