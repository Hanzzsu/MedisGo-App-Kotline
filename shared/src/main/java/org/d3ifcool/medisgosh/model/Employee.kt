package org.d3ifcool.medisgosh.model

data class Employee(
    val type: String? = null,
    val accountName: String? = null,
    val bankName: String? = null,
    val accountNumber: String? = null,
    val strNumber: String? = null,
    val rating: Double? = 0.0,
    val transactionComplete: Int? = 0,
    val hariLibur: List<WaktuLibur>? = emptyList(),
) {
    constructor() : this("", "", "", "", "", 0.0, 0, emptyList())

    companion object {
        const val SUBCOLLECTION = "employee_data"
        const val ROLE = "employee"

        // Default available days
        val DEFAULT_DAYS = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        val DEFAULT_TIME = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    }
}

data class WaktuLibur(
    val hari: String,
    val waktu: String,
)