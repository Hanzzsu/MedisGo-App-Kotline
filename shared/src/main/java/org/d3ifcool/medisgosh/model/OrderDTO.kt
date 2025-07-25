package org.d3ifcool.medisgosh.model

import com.abidzakly.essentials.geolocation.AddressResult
import com.google.firebase.Timestamp
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.PaymentStatus

data class OrderDTO(
    val id: String? = null,
    val client: User? = null,
    val doctor: User? = null,
    val patientLocation: AddressResult? = null,
    val doctorLocation: AddressResult? = null,
    val amount: Int? = null,
    val appointmentTime: Timestamp? = null,
    val description: String? = null,
    val orderStatus: OrderStatus? = null,
    val paymentStatus: PaymentStatus? = null,
    val paymentMethod: String? = null,
    val rating: Int? = null,
    val feedback: String? = null,
    val token: String? = null,
    val supportingImageUrl: String? = null,
    val homeImageUrl: String? = null,
    val feedbackImageUrl: String? = null,
    val rejectNote: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
    val statusUpdatedAt: Timestamp? = null,
)