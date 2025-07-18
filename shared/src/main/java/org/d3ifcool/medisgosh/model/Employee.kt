package org.d3ifcool.medisgosh.model

data class Employee(
    val type: String,
    val accountName: String,
    val bankName: String,
    val accountNumber: String,
    val strNumber: String,
    val rating: Double? = 0.0,
    val transactionComplete: Int? = 0,
    val hariLibur: List<String>? = emptyList(),
) {
    constructor() : this("", "", "", "", "", 0.0, 0, emptyList())

    companion object {
        const val SUBCOLLECTION = "employee_data"
        const val ROLE = "employee"

        // Default available days
        val DEFAULT_DAYS = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    }
}