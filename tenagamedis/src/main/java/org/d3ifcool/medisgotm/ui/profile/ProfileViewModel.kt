package org.d3ifcool.medisgotm.ui.profile

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.model.CompletedOrderDTO
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.model.ScheduleTemplate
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

    var updateScheduleStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    // Custom templates state
    var customTemplates = mutableStateOf<List<ScheduleTemplate>>(emptyList())
        private set

    var saveTemplateStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var deleteTemplateStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var changePfpStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    init {
        observeProfileData()
        getReviews()
        observeCustomTemplates()
    }

    fun changePfp(imageBytes: ByteArray) {
        changePfpStatus.value = ResponseStatus.LOADING
        viewModelScope.launch {
            try {
                changePfpStatus.value = userRepository.changePfp(imageBytes)
                if (changePfpStatus.value == ResponseStatus.SUCCESS) {
                    // Refresh profile data to show updated picture
                    observeProfileData()
                }
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error changing profile picture: ${e.message}", e)
                changePfpStatus.value = ResponseStatus.FAILED.apply {
                    updateMessage("Gagal mengubah foto profil: ${e.localizedMessage}")
                }
            }
        }
    }

    fun resetChangePfpStatus() {
        changePfpStatus.value = ResponseStatus.IDLE
    }

    // Observe custom templates from DataStore
    private fun observeCustomTemplates() {
        viewModelScope.launch {
            userRepository.getCustomTemplates().collect { templates ->
                customTemplates.value = templates
            }
        }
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

    fun updateSchedule(schedule: List<ScheduleDay>) {
        updateScheduleStatus.value = ResponseStatus.LOADING
        viewModelScope.launch {
            try {
                updateScheduleStatus.value = userRepository.updateSchedule(schedule)

            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error updating schedule: ${e.message}", e)
                updateScheduleStatus.value = ResponseStatus.FAILED.apply {
                    updateMessage("Gagal memperbarui jadwal: ${e.localizedMessage}")
                }
            }
        }
    }

    fun resetUpdateScheduleStatus() {
        updateScheduleStatus.value = ResponseStatus.IDLE
    }

    fun updateProfessionalInfo(
        workPlace: String,
        graduateAt: String,
        experienceYear: String,
        lastDegree: String
    ) {
        viewModelScope.launch {
            try {
                val result = userRepository.updateProfessionalInfo(workPlace, graduateAt, experienceYear, lastDegree)
                if (result == ResponseStatus.SUCCESS) {
                    observeProfileData()
                }
                Log.d("ProfileVM", "success update professional data: ${result.message}")
            } catch (e: Exception) {
                Log.e("ProfileVM", "Error updating professional info: ${e.message}")
            }
        }
    }

    // Save custom template
    fun saveCustomTemplate(template: ScheduleTemplate) {
        saveTemplateStatus.value = ResponseStatus.LOADING
        viewModelScope.launch {
            try {
                saveTemplateStatus.value = userRepository.saveCustomTemplate(template)
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error saving template: ${e.message}", e)
                saveTemplateStatus.value = ResponseStatus.FAILED.apply {
                    updateMessage("Gagal menyimpan template: ${e.localizedMessage}")
                }
            }
        }
    }

    // Delete custom template
    fun deleteCustomTemplate(templateId: String) {
        deleteTemplateStatus.value = ResponseStatus.LOADING
        viewModelScope.launch {
            try {
                deleteTemplateStatus.value = userRepository.deleteCustomTemplate(templateId)
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error deleting template: ${e.message}", e)
                deleteTemplateStatus.value = ResponseStatus.FAILED.apply {
                    updateMessage("Gagal menghapus template: ${e.localizedMessage}")
                }
            }
        }
    }

    // Update custom template
    fun updateCustomTemplate(template: ScheduleTemplate) {
        viewModelScope.launch {
            try {
                userRepository.updateCustomTemplate(template)
            } catch (e: Exception) {
                Log.e("ProfileViewModel", "Error updating template: ${e.message}", e)
            }
        }
    }

    // Reset template status
    fun resetSaveTemplateStatus() {
        saveTemplateStatus.value = ResponseStatus.IDLE
    }

    fun resetDeleteTemplateStatus() {
        deleteTemplateStatus.value = ResponseStatus.IDLE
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