package org.d3ifcool.medisgosh.model

import com.google.firebase.Timestamp

data class CompletedOrder(
    val id: String? = null,
    val doctorId: String? = null,
    val clientId: String? = null,
    val orderId: String? = null,
    val feedback: String? = null,
    val rating: Double? = null,
    val supportingImageUrl: String? = null,
    val createdAt: Timestamp? = null,
) {
    companion object {
        const val COLLECTION = "completed_orders"
        const val DOCTOR_ID = "doctorId"
        const val CREATED_AT = "created_at"
    }
}
