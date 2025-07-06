package org.d3ifcool.medisgo.ui.service

import android.graphics.Bitmap
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.ResponseStatus

class FillOrderViewModel(
    private val userRepository: UserRepository,
    private val orderRepository: OrderRepository,
    private val doctorId: String,
) : ViewModel() {

    var fetchedUserTransactions = mutableStateOf<List<OrderDTO>?>(null)
        private set

    var fetchedDoctorTransactions = mutableStateOf<List<OrderDTO>?>(null)
        private set

    var fetchedDoctor = mutableStateOf<User?>(null)
        private set

    var submitStatus = mutableStateOf(ResponseStatus.IDLE)
        private set

    init {
        getDoctorById()
    }

    private fun getUserTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            orderRepository.getOrdersFlow(
                isEmployee = false,
                status = listOf(OrderStatus.UNPAID, OrderStatus.ONGOING),
                filterColumn = Order.DOCTOR_EMAIL,
                filterKey = fetchedDoctor.value?.email
            )
                .catch { e ->
                    Log.e("FillOrderVM", "Error syncing orders", e)
                }
                .collect {
                    Log.d("FillOrderVM", "Fetched User Orders: $it")
                    fetchedUserTransactions.value = it
                }
        }
    }

    private fun getDoctorTransactions() {
        viewModelScope.launch(Dispatchers.IO) {
            orderRepository.getOrdersFlow(
                isEmployee = true,
                status = listOf(OrderStatus.UNPAID, OrderStatus.ONGOING),
                email = fetchedDoctor.value?.email
            )
                .catch { e ->
                    Log.e("FillOrderVM", "Error syncing orders", e)
                }
                .collect {
                    Log.d("FillOrderVM", "Fetched Doctor Orders: $it")
                    fetchedDoctorTransactions.value = it
                }
        }
    }

    private fun getDoctorById() {
        viewModelScope.launch(Dispatchers.IO) {
            fetchedDoctor.value = userRepository.getUserById(doctorId)
            if (fetchedDoctor.value != null) {
                getUserTransactions()
                getDoctorTransactions()
            }
        }
    }

    fun submitOrder(order: Order, bitmap: Bitmap, homeBitmap: Bitmap,) {
        submitStatus.value = ResponseStatus.LOADING
        viewModelScope.launch(Dispatchers.IO) {
            submitStatus.value = orderRepository.submitOrder(order, bitmap, homeBitmap)
        }
    }

    fun reset() {
        submitStatus.value = ResponseStatus.IDLE
    }
}