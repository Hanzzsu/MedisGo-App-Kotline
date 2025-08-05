package org.d3ifcool.medisgo.ui.service

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.model.CompletedOrder
import org.d3ifcool.medisgosh.model.CompletedOrderDTO
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.repository.ServiceRepository
import org.d3ifcool.medisgosh.repository.UserRepository

class ServiceDetailViewModel(
    private val serviceRepository: ServiceRepository,
    private val userRepository: UserRepository,
    private val doctorId: String,
    private val uid: String,
) : ViewModel() {

    var fetchedData = mutableStateOf<User?>(null)
        private set

    var reviews = mutableStateOf<List<CompletedOrderDTO>?>(null)
        private set

    var userProfileData = mutableStateOf<User?>(null)
        private set

    init {
        getDoctorById()
        getReviews()
        validateUserProfile()
    }

    fun getDoctorById() {
        viewModelScope.launch(Dispatchers.IO) {
            fetchedData.value = serviceRepository.getDoctorById(doctorId)
        }
    }

    fun getReviews() {
        viewModelScope.launch(Dispatchers.IO) {
            reviews.value = serviceRepository.getReviews(doctorId)
        }
    }

    private fun validateUserProfile() {
        viewModelScope.launch(Dispatchers.IO) {
            userProfileData.value = userRepository.getUserById(uid)
            Log.d("ServiceListVM", "fetchedUser: ${userProfileData.value}")
        }
    }
}