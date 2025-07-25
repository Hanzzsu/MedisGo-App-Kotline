package org.d3ifcool.medisgosh.model

import com.abidzakly.essentials.geolocation.AddressResult
import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.PaymentStatus

data class Order(
    @get:PropertyName("order_id") @set:PropertyName("order_id") var orderId: String? = null,
    @get:PropertyName("transaction_id") @set:PropertyName("transaction_id") var transactionId: String? = "",
    @get:PropertyName("email_pasien") @set:PropertyName("email_pasien") var emailPasien: String? = null,
    @get:PropertyName("email_tenaga_medis") @set:PropertyName("email_tenaga_medis") var emailTenagaMedis: String? = null,
    val amount: Int? = null,
    val appointmentTime: Timestamp? = null,
    val description: String? = null,
    @get:PropertyName("order_status") @set:PropertyName("order_status") var orderStatus: OrderStatus? = null,
    @get:PropertyName("payment_status") @set:PropertyName("payment_status") var paymentStatus: PaymentStatus? = null,
    @get:PropertyName("payment_method") @set:PropertyName("payment_method") var paymentMethod: String? = "",
    val rating: Int? = null,
    val supportingImageUrl: String? = null,
    val homeImageUrl: String? = null,
    val feedback: String? = null,
    val feedbackImageUrl: String? = null,
    val token: String? = null,
    @get:PropertyName("patient_location") @set:PropertyName("patient_location") var patientLocation: AddressResult? = null,
    @get:PropertyName("doctor_location") @set:PropertyName("doctor_location") var doctorLocation: AddressResult? = null,
    @get:PropertyName("is_transferred") @set:PropertyName("is_transferred") var isTransferred: Boolean? = false,
    @get:PropertyName("created_at") @set:PropertyName("created_at") var createdAt: Timestamp? = null,
    @get:PropertyName("status_updated_at") @set:PropertyName("status_updated_at") var statusUpdatedAt: Timestamp? = null,
    @get:PropertyName("updated_at") @set:PropertyName("updated_at") var updatedAt: Timestamp? = null,
    @get:PropertyName("reject_note") @set:PropertyName("reject_note") var rejectNote: String? = null,
) {
    companion object {
        const val COLLECTION = "transactions"
        const val CREATED_AT = "created_at"
        const val UPDATED_AT = "updated_at"
        const val PATIENT_EMAIL = "email_pasien"
        const val PATIENT_LOCATION_DATA = "patient_location"
        const val DOCTOR_EMAIL = "email_tenaga_medis"
        const val DOCTOR_LOCATION_DATA = "doctor_location"
        const val ORDER_STATUS = "order_status"
        const val APPOINTMENT_TIME = "appointmentTime"
        const val FEEDBACK = "feedback"
        const val RATING = "rating"
        const val STORAGE_KELUHAN = "foto_keluhan"
        const val STORAGE_HOME = "foto_rumah"
        const val STORAGE_FEEDBACK = "foto_feedbaack"
    }
}
