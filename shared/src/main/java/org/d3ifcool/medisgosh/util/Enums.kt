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

enum class MedicalSpecialist(val displayName: String) {
    BIDAN("Bidan"),
    DOKTER_KULIT("Dokter Kulit"),
    DOKTER_PSIKIATRI("Dokter Psikiatri"),
    DOKTER_SPESIALIS_ANAK("Dokter Spesialis Anak"),
    DOKTER_SPESIALIS_BEDAH("Dokter Spesialis Bedah"),
    DOKTER_SPESIALIS_GERIATRI("Dokter Spesialis Geriatri"),
    DOKTER_SPESIALIS_KEBIDANAN_DAN_KANDUNGAN_OBGYN("Dokter Spesialis Kebidanan Dan Kandungan (Obgyn)"),
    DOKTER_SPESIALIS_MATA_OFTALMOLOGIS("Dokter Spesialis Mata (Oftalmologis)"),
    DOKTER_SPESIALIS_PENYAKIT_DALAM("Dokter Spesialis Penyakit Dalam"),
    DOKTER_SYARAF("Dokter Syaraf"),
    FISIOTERAPI("Fisioterapi"),
    PERAWAT("Perawat");
}


enum class AccountStatus(val value: String) {
    @PropertyName("pending")
    PENDING("pending"),
    @PropertyName("accepted")
    ACCEPTED("accepted"),
    @PropertyName("rejected")
    REJECTED("rejected"),
    @PropertyName("revise")
    REVISE("revise"),
}