package org.d3ifcool.medisgosh.util

import com.google.firebase.firestore.PropertyName

enum class OrderStatus(val value: String, val label: String) {
    @PropertyName("UNPAID")
    UNPAID(
        "UNPAID",
        "Belum Dibayar",
    ),

    @PropertyName("ACCEPTED")
    ACCEPTED(
        "ACCEPTED",
        "Diterima",
    ),

    @PropertyName("CANCELLED")
    CANCELLED(
        "CANCELLED",
        "Dibatalkan",
    ),

    @PropertyName("ONGOING")
    ONGOING(
        "ONGOING",
        "Sedang Berjalan",
    ),

    @PropertyName("ON_THE_WAY")
    ON_THE_WAY(
        "ON_THE_WAY",
        "Menuju tempat tujuan",
    ),

    @PropertyName("ARRIVED")
    ARRIVED(
        "ARRIVED",
        "Sudah sampai tujuan",
    ),

    @PropertyName("DOCTOR_COMPLETE")
    DOCTOR_COMPLETE(
        "DOCTOR_COMPLETE",
        "Diselesaikan Dokter",
    ),

    @PropertyName("COMPLETE")
    COMPLETE(
        "COMPLETE",
        "Selesai",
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

enum class FilterOption {
    ALL,
    THIS_WEEK,
    THIS_MONTH,
    CUSTOM
}