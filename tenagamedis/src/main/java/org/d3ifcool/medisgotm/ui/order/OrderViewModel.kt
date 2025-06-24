package org.d3ifcool.medisgotm.ui.order

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus

class OrderViewModel(
    private val userRepository: UserRepository,
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _fetchedOrders = MutableStateFlow<List<OrderDTO>?>(null)
    val fetchedOrders: StateFlow<List<OrderDTO>?> = _fetchedOrders

    var fetchStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var submissionStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var profileData = mutableStateOf<User?>(null)
        private set

    private var listenerJob: Job? = null

    init {
        observeOrders()
        observeProfileData()
    }

    fun observeProfileData() {
        fetchStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            userRepository.getProfileData(
                onDataUpdated = {
                    fetchStatus.value = ResponseStatus.SUCCESS
                    profileData.value = it
                    Log.d("ProfileVM", "fetchedInitData $it")
                },
                onError = {
                    fetchStatus.value = ResponseStatus.FAILED.apply {
                        updateMessage("Failed: ${it.message}")
                    }
                }
            )
        }
    }

    fun observeOrders() {
        fetchStatus.value = ResponseStatus.LOADING
        listenerJob?.cancel()
        listenerJob = viewModelScope.launch {
            orderRepository.getOrdersFlow(isEmployee = true, status = listOf(OrderStatus.ONGOING))
                .catch { e ->
                    Log.e("OrderViewModel", "Error syncing orders", e)
                    fetchStatus.value = ResponseStatus.FAILED
                }
                .collect {
                    Log.d("OrderViewModel", "FetchedOrders: $it")
                    _fetchedOrders.value = it
                    fetchStatus.value = ResponseStatus.SUCCESS
                }
        }
    }

    fun markAsDone(orderId: String) {
        submissionStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            submissionStatus.value = orderRepository.markAsDoneDoctor(orderId)
        }
    }

    fun reset() {
        submissionStatus.value = ResponseStatus.IDLE
    }

    override fun onCleared() {
        listenerJob?.cancel()
        super.onCleared()
    }
}