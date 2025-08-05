package org.d3ifcool.medisgo.util

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import org.d3ifcool.medisgo.repository.LocationRepository
import org.d3ifcool.medisgo.repository.PaymentRepository
import org.d3ifcool.medisgo.ui.order.OrderPaymentViewModel
import org.d3ifcool.medisgo.ui.order.OrderViewModel
import org.d3ifcool.medisgo.ui.profile.ProfileViewModel
import org.d3ifcool.medisgo.ui.register.RegisterViewModel
import org.d3ifcool.medisgo.ui.service.FillOrderViewModel
import org.d3ifcool.medisgo.ui.service.LocationViewModel
import org.d3ifcool.medisgo.ui.service.ServiceDetailViewModel
import org.d3ifcool.medisgo.ui.service.ServiceListViewModel
import org.d3ifcool.medisgosh.repository.OrderRepository
import org.d3ifcool.medisgosh.repository.ServiceRepository
import org.d3ifcool.medisgosh.repository.UserRepository
import org.d3ifcool.medisgosh.ui.auth.ForgotPasswordViewModel
import org.d3ifcool.medisgosh.ui.auth.LoginViewModel
import com.firebase.ui.auth.AuthUI
import org.d3ifcool.medisgo.ui.view_doctor.ReadOnlyMapViewModel

class ViewModelFactory(
    private val uid: String? = null,
    private val orderId: String? = null,
    private val doctorId: String? = null,
    private val userRepository: UserRepository? = null,
    private val orderRepository: OrderRepository? = null,
    private val serviceRepository: ServiceRepository? = null,
    private val locationRepository: LocationRepository? = null,
    private val paymentRepository: PaymentRepository? = null,
    private val app: Application? = null,
    private val authUi: AuthUI? = null,
) : ViewModelProvider.Factory {
    @Suppress("unchecked_cast")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            return ProfileViewModel(userRepository!!) as T
        } else if (modelClass.isAssignableFrom(OrderViewModel::class.java)) {
            return OrderViewModel(orderRepository!!) as T
        } else if (modelClass.isAssignableFrom(ForgotPasswordViewModel::class.java)) {
            return ForgotPasswordViewModel(userRepository!!) as T
        } else if (modelClass.isAssignableFrom(LoginViewModel::class.java)) {
            return LoginViewModel(userRepository!!, authUi!!) as T
        } else if (modelClass.isAssignableFrom(RegisterViewModel::class.java)) {
            return RegisterViewModel(userRepository!!) as T
        } else if (modelClass.isAssignableFrom(ServiceListViewModel::class.java)) {
            return ServiceListViewModel(serviceRepository!!, userRepository!!, uid!!) as T
        } else if (modelClass.isAssignableFrom(ServiceDetailViewModel::class.java)) {
            return ServiceDetailViewModel(
                serviceRepository = serviceRepository!!,
                doctorId = doctorId!!,
                userRepository = userRepository!!,
                uid = uid!!,
            ) as T
        } else if (modelClass.isAssignableFrom(FillOrderViewModel::class.java)) {
            return FillOrderViewModel(
                userRepository = userRepository!!,
                orderRepository = orderRepository!!,
                doctorId!!
            ) as T
        } else if (modelClass.isAssignableFrom(LocationViewModel::class.java)) {
            return LocationViewModel(app = app!!, locationRepository = locationRepository!!) as T
        } else if (modelClass.isAssignableFrom(OrderPaymentViewModel::class.java)) {
            return OrderPaymentViewModel(
                orderId = orderId!!,
                orderRepository = orderRepository!!,
                paymentRepository = paymentRepository!!
            ) as T
        } else if (modelClass.isAssignableFrom(ReadOnlyMapViewModel::class.java)) {
            return ReadOnlyMapViewModel(
                orderId = orderId!!,
                orderRepository = orderRepository!!,
            ) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}