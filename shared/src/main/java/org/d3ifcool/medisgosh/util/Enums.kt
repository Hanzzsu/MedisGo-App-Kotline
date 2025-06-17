package org.d3ifcool.medisgosh.util

import com.google.firebase.firestore.PropertyName
import org.d3ifcool.medisgosh.util.PaymentStatus.PLACEHOLDER

enum class OrderStatus(val value: String) {
    @PropertyName("UNPAID")
    UNPAID(
        "UNPAID"
    ),

    @PropertyName("CANCELLED")
    CANCELLED(
        "CANCELLED"
    ),

    @PropertyName("ONGOING")
    ONGOING(
        "ONGOING"
    ),

    @PropertyName("DOCTOR_COMPLETE")
    DOCTOR_COMPLETE(
        "DOCTOR_COMPLETE"
    ),

    @PropertyName("COMPLETE")
    COMPLETE(
        "COMPLETE"
    );

    companion object {
        fun fromValue(value: String?): OrderStatus {
            return OrderStatus.entries.find { it.value == value } ?: UNPAID
        }
    }
}


enum class PaymentStatus(val label: String, val value: String) {
    @PropertyName("")
    PLACEHOLDER(
        "",
        ""
    ),

    @PropertyName("pending")
    PENDING(
        "Menunggu Pembayaran",
        "pending"
    ),

    @PropertyName("settlement")
    SUCCESS(
        "Pembayaran Berhasil.",
        "settlement"
    ),

    @PropertyName("expire")
    EXPIRED(
        "Pembayaran Kedaluwarsa.",
        "expire"
    ),

    @PropertyName("failure")
    FAILURE(
        "Pembayaran Gagal.",
        "failure"
    ),

    @PropertyName("cancel")
    CANCELLED(
        "Pembayaran Dibatalkan",
        "cancel"
    );

    companion object {
        fun fromValue(value: String?): PaymentStatus {
            return entries.find { it.value == value } ?: PLACEHOLDER
        }
    }
}