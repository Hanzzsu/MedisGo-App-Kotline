package org.d3ifcool.medisgosh.model

import com.abidzakly.essentials.geolocation.AddressResult
import com.google.firebase.Timestamp
import com.google.firebase.firestore.PropertyName
import org.d3ifcool.medisgosh.util.AccountStatus

data class User(
    val name: String? = null,
    val email: String? = null,
    val photoUrl: String? = null,
    val dateOfBirth: String? = null,
    val address: String? = null,
    val addressResult: AddressResult? = null,
    val gender: String? = null,
    val password: String? = null,
    val phoneNumber: String? = null,
    val role: String? = null,
    val employeeData: Employee? = null,
    val id: String? = null,
    val note: String? = null,
    val reviseNote: String? = null,
    val confirmation: AccountStatus? = null,
    val hasDoneOnboarding: Boolean? = false,
    @get:PropertyName("medicalReports") @set:PropertyName("medicalReports") var medicalReports: List<MedicalReport>? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    constructor() : this(null)

    companion object {
        const val COLLECTION = "users"
        const val EMAIL = "email"
        const val SUBCOL_EMPLOYEE = "employeeData"
        const val SUBCOL_MEDICAL_REPORTS = "medicalReports"
        const val CLIENT_ROLE = "client"
        const val EMPLOYEE_ROLE = "employee"
        const val UPDATED_AT = "updatedAt"
    }
}

data class MedicalReport(
    val id: String? = null,
    val doctorId: String? = null,
    val doctorName: String? = null,
    val patientId: String? = null,
    val orderId: String? = null,
    val medicationNotes: List<MedicationNote>? = null,
    val drugEffects: String? = null,
    val generalNotes: String? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    constructor() : this(null)

    companion object {
        const val COLLECTION = "medical_reports"
        const val DOCTOR_ID = "doctorId"
        const val PATIENT_ID = "patientId"
        const val ORDER_ID = "orderId"
        const val CREATED_AT = "createdAt"
    }
}

data class MedicationNote(
    val medicationName: String? = null,
    val dosage: String? = null,
    val frequency: String? = null,
    val duration: String? = null,
    val instructions: String? = null
) {
    constructor() : this(null)
}