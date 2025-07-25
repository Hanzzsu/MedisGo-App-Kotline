package org.d3ifcool.medisgo.ui.order

import android.graphics.Bitmap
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
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus

class OrderViewModel(
    private val orderRepository: OrderRepository,
) : ViewModel() {

    private val _originalFetchedOrders = MutableStateFlow<List<OrderDTO>?>(null)
    val originalFetchedOrders: StateFlow<List<OrderDTO>?> = _originalFetchedOrders

    private val _fetchedOrders = MutableStateFlow<List<OrderDTO>?>(null)
    val fetchedOrders: StateFlow<List<OrderDTO>?> = _fetchedOrders

    var fetchStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var submissionStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var submitFeedback = mutableStateOf(ResponseStatus.IDLE)
        private set

    private var listenerJob: Job? = null

    init {
        observeOrders()
    }

    fun observeOrders() {
        fetchStatus.value = ResponseStatus.LOADING
        listenerJob?.cancel()
        listenerJob = viewModelScope.launch {
            orderRepository.getOrdersFlow(isEmployee = false)
                .catch { e ->
                    Log.e("OrderViewModel", "Error syncing orders", e)
                    fetchStatus.value = ResponseStatus.FAILED
                }
                .collect {
                    Log.d("OrderViewModel", "FetchedOrders: $it")
                    _originalFetchedOrders.value = it
                    fetchStatus.value = ResponseStatus.SUCCESS
                }
        }
    }

    fun cancelOrder(orderId: String, rejectionReason: String) {
        submissionStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            submissionStatus.value = orderRepository.cancelOrder(orderId, rejectionReason)
        }
    }

    fun filterData(selectedTabIndex: Int) {
        when (selectedTabIndex) {
            0 -> {
                _fetchedOrders.value =
                    _originalFetchedOrders.value?.filter { it.orderStatus == OrderStatus.UNPAID || it.orderStatus == OrderStatus.ACCEPTED }
            }

            1 -> {
                _fetchedOrders.value =
                    _originalFetchedOrders.value?.filter { it.orderStatus == OrderStatus.ONGOING
                            || it.orderStatus == OrderStatus.DOCTOR_COMPLETE
                            || it.orderStatus == OrderStatus.ON_THE_WAY
                            || it.orderStatus == OrderStatus.ARRIVED }
            }

            2 -> {
                _fetchedOrders.value =
                    _originalFetchedOrders.value?.filter { it.orderStatus == OrderStatus.COMPLETE || it.orderStatus == OrderStatus.CANCELLED }
            }
        }
    }

    fun submitFeedback(order: Order, bitmap: Bitmap?) {
        submitFeedback.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            submitFeedback.value = orderRepository.submitFeedback(order, bitmap)
        }
    }

    fun markAsDone(orderId: String) {
        submissionStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            submissionStatus.value = orderRepository.markAsDone(orderId)
        }
    }

    fun markAsArrived(orderId: String) {
        submissionStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            submissionStatus.value = orderRepository.markAsArrived(orderId)
        }
    }

    fun reset() {
        submissionStatus.value = ResponseStatus.IDLE
        submitFeedback.value = ResponseStatus.IDLE
    }

    override fun onCleared() {
        listenerJob?.cancel()
        super.onCleared()
    }
}