package org.d3ifcool.medisgosh.model

import com.google.firebase.Timestamp

data class CompletedOrderDTO(
    val id: String? = null,
    val client: User? = null,
    val feedback: String? = null,
    val rating: Double? = null,
    val supportingImageUrl: String? = null,
    val createdAt: Timestamp? = null,
) {
    companion object {
        const val COLLECTION = "completed_orders"
        const val CREATED_AT = "created_at"
    }
}
