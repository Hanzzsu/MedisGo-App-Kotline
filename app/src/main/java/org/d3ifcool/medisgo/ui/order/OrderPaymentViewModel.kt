package org.d3ifcool.medisgo.ui.order

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.d3ifcool.medisgo.repository.PaymentRepository
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.util.ResponseStatus

class OrderPaymentViewModel(
    private val orderId: String,
    private val orderRepository: OrderRepository,
    private val paymentRepository: PaymentRepository,
) : ViewModel() {

    var oldOrder = mutableStateOf<OrderDTO?>(null)
        private set

    var newOrder = mutableStateOf<OrderDTO?>(null)
        private set

    var token = mutableStateOf<String?>(null)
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
        listenerJob = viewModelScope.launch {
            orderRepository.getOrderDocFlow(orderId)
                .catch { e ->
                    Log.e("OrderPaymentViewModel", "Error syncing order", e)
                }
                .collect { latestOrder ->
                    latestOrder?.let { new ->
                        val old = oldOrder.value
                        if (old != null && old != new) {
                            isModified.value = true
                            newOrder.value = new
                        } else if (old == null) {
                            // Initial set only
                            oldOrder.value = new
                        }
                    }
                }
        }
    }

    fun confirmChanges() {
        oldOrder.value = newOrder.value
        isModified.value = false
    }

    fun onCheckout(orderId: String, price: Int, customerEmail: String) {
        submitStatus.value = ResponseStatus.LOADING
        viewModelScope.launch {
            val response = paymentRepository.createTransaction(
                orderId = orderId,
                price = price,
                customerEmail = customerEmail,
            )
            if (response.status == ResponseStatus.SUCCESS && response.data != null) {
                registerAvailableToken(response.data?.token ?: "")
                orderRepository.saveToken(orderId, token.value ?: "")
            }
            submitStatus.value = response.status
        }
    }

    fun registerAvailableToken(token: String) {
        this.token.value = token
    }

    override fun onCleared() {
        listenerJob?.cancel()
        super.onCleared()
    }
}