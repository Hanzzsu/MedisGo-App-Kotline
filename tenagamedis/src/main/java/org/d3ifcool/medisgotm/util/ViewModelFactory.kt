package org.d3ifcool.medisgotm.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.ServiceRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.ui.auth.ForgotPasswordViewModel
import org.d3ifcool.medisgosh.ui.auth.LoginViewModel
import org.d3ifcool.medisgosh.ui.auth.VerifyAccountViewModel
import org.d3ifcool.medisgotm.ui.history.HistoryOrderViewModel
import org.d3ifcool.medisgotm.ui.order.OrderViewModel
import org.d3ifcool.medisgotm.ui.profile.ProfileViewModel
import org.d3ifcool.medisgotm.ui.register.DoctorRegisterScreen
import org.d3ifcool.medisgotm.ui.register.DoctorRegisterViewModel
import org.d3ifcool.medisgotm.ui.waiting_order.WaitingOrderViewModel

class ViewModelFactory(
    private val uid: String? = null,
    private val orderId: String? = null,
    private val userRepository: UserRepository? = null,
    private val orderRepository: OrderRepository? = null,
    private val serviceRepository: ServiceRepository? = null,
) : ViewModelProvider.Factory {
    @Suppress("unchecked_cast")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(userRepository!!, serviceRepository!!) as T
        } else if (modelClass.isAssignableFrom(OrderViewModel::class.java)) {
            return OrderViewModel(userRepository!!, orderRepository!!) as T
        }  else if (modelClass.isAssignableFrom(HistoryOrderViewModel::class.java)) {
            return HistoryOrderViewModel(userRepository!!, orderRepository!!) as T
        }  else if (modelClass.isAssignableFrom(WaitingOrderViewModel::class.java)) {
            return WaitingOrderViewModel(userRepository!!, orderRepository!!) as T
        } else if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(userRepository!!) as T
        } else if (modelClass.isAssignableFrom(ForgotPasswordViewModel::class.java)) {
            return ForgotPasswordViewModel(userRepository!!) as T
        } else if (modelClass.isAssignableFrom(DoctorRegisterViewModel::class.java)) {
            return DoctorRegisterViewModel(userRepository!!) as T
        } else if (modelClass.isAssignableFrom(VerifyAccountViewModel::class.java)) {
            return VerifyAccountViewModel(userRepository!!) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}