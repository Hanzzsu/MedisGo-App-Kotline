    package org.d3ifcool.medisgosh.model

    import com.abidzakly.essentials.geolocation.AddressResult
    import com.google.firebase.Timestamp

    data class User(
        val name: String? = null,
        val email: String? = null,
        val photoUrl: String? = null,
        val dateOfBirth: String? = null,
        val address: String? = null,
        val addressResult: AddressResult? = null,
        val gender: String? = null,
        val phoneNumber: String? = null,
        val role: String? = null,
        val employeeData: Employee? = null,
        val id: String? = null,
        val hasDoneOnboarding: Boolean? = false,
        val createdAt: Timestamp? = null,
        val updatedAt: Timestamp? = null,
    ) {
        constructor() : this(null)

        companion object {
            const val COLLECTION = "users"
            const val EMAIL = "email"
            const val SUBCOL_EMPLOYEE = "employeeData"
            const val CLIENT_ROLE = "client"
            const val EMPLOYEE_ROLE = "employee"
        }
    }