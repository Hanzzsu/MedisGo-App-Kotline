package org.d3ifcool.medisgo.ui.view_doctor

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.util.ResponseStatus

class ReadOnlyMapViewModel(
    private val orderId: String,
    private val orderRepository: OrderRepository,
) : ViewModel() {
    var order = mutableStateOf<OrderDTO?>(null)
        private set

    var isModified = mutableStateOf(false)
        private set

    var submitStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    var fetchStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    private var listenerJob: Job? = null

    init {
        startOrderSync()
    }

    private fun startOrderSync() {
        listenerJob?.cancel()
        fetchStatus.value = ResponseStatus.LOADING
        listenerJob = viewModelScope.launch {
            orderRepository.getOrderDocFlow(orderId)
                .catch { e ->
                    Log.e("OrderPaymentViewModel", "Error syncing order", e)
                    fetchStatus.value = ResponseStatus.FAILED
                }
                .collect { latestOrder ->
                    latestOrder?.let { new ->
                        order.value = new
                    }
                    fetchStatus.value = ResponseStatus.SUCCESS
                }
        }
    }

}