package org.d3ifcool.medisgosh.repository

import android.content.ContentValues.TAG
import android.content.Context
import android.net.Uri
import android.util.Log
import com.firebase.ui.auth.AuthUI
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.ScheduleDay
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.ResponseStatus
// Correct DataStore imports
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.d3ifcool.medisgosh.model.Employee
import org.d3ifcool.medisgosh.model.ScheduleTemplate
import org.d3ifcool.medisgosh.util.AccountStatus
import org.d3ifcool.medisgosh.util.MedicalSpecialist
import com.google.firebase.firestore.PropertyName
import java.util.UUID

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "settings" // or some other name
)

class UserRepository(
    private val isEmployee: Boolean,
    private val db: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val auth: FirebaseAuth,
    private val dataStore: DataStore<Preferences>? = null,
    private val context: Context? = null,
    private val authUI: AuthUI? = null,
) {
    private var registration: ListenerRegistration? = null

    companion object {
        private val CUSTOM_TEMPLATES_KEY = stringPreferencesKey("custom_templates")
    }


    suspend fun updateProfessionalInfo(
        workPlace: String,
        graduateAt: String,
        experienceYear: String,
        lastDegree: String
    ): ResponseStatus {
        val currentUser = auth.currentUser
            ?: return ResponseStatus.FAILED.apply {
                updateMessage("No authenticated user found")
            }

        return try {
            // Validate input - at least one field should not be empty
            if (workPlace.isBlank() && graduateAt.isBlank() &&
                experienceYear.isBlank() && lastDegree.isBlank()
            ) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("Setidaknya satu field harus diisi")
                }
            }

            // Update the employeeData fields in Firestore
            val updateMap = mutableMapOf<String, Any>(
                "updatedAt" to Timestamp.now()
            )

            // Add fields to update map, using empty string for blank values to allow clearing
            updateMap["employeeData.workPlace"] = workPlace.trim()
            updateMap["employeeData.graduateAt"] = graduateAt.trim()
            updateMap["employeeData.experienceYear"] = experienceYear.trim()
            updateMap["employeeData.lastDegree"] = lastDegree.trim()

            db.collection(User.COLLECTION)
                .document(currentUser.uid)
                .update(updateMap)
                .await()

            Log.d("UserRepo", "Successfully updated professional info for user: ${currentUser.uid}")

            ResponseStatus.SUCCESS.apply {
                updateMessage("Informasi profesional berhasil diperbarui!")
            }
        } catch (e: Exception) {
            Log.e("UserRepo", "Error updating professional info: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal memperbarui informasi profesional: ${e.localizedMessage}")
            }
        }
    }

    // Get custom templates from DataStore
    fun getCustomTemplates(): Flow<List<ScheduleTemplate>> {
        return dataStore!!.data.map { preferences ->
            val templatesJson = preferences[CUSTOM_TEMPLATES_KEY] ?: "[]"
            try {
                Json.decodeFromString<List<ScheduleTemplate>>(templatesJson)
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    // Save custom template to DataStore
    suspend fun saveCustomTemplate(template: ScheduleTemplate): ResponseStatus {
        return try {
            dataStore!!.edit { preferences ->
                val currentTemplatesJson = preferences[CUSTOM_TEMPLATES_KEY] ?: "[]"
                val currentTemplates = try {
                    Json.decodeFromString<List<ScheduleTemplate>>(currentTemplatesJson)
                } catch (e: Exception) {
                    Log.e(TAG, "error: ${e.message}")
                    emptyList()
                }

                // Add new template
                val updatedTemplates = currentTemplates + template
                val updatedJson = Json.encodeToString(updatedTemplates)
                preferences[CUSTOM_TEMPLATES_KEY] = updatedJson
            }
            ResponseStatus.SUCCESS.apply {
                updateMessage("Template berhasil disimpan")
            }
        } catch (e: Exception) {
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal menyimpan template: ${e.localizedMessage}")
            }
        }
    }

    // Delete custom template from DataStore
    suspend fun deleteCustomTemplate(templateId: String): ResponseStatus {
        return try {
            dataStore!!.edit { preferences ->
                val currentTemplatesJson = preferences[CUSTOM_TEMPLATES_KEY] ?: "[]"
                val currentTemplates = try {
                    Json.decodeFromString<List<ScheduleTemplate>>(currentTemplatesJson)
                } catch (e: Exception) {
                    emptyList()
                }

                // Remove template with matching ID
                val updatedTemplates = currentTemplates.filterNot { it.id == templateId }
                val updatedJson = Json.encodeToString(updatedTemplates)
                preferences[CUSTOM_TEMPLATES_KEY] = updatedJson
            }
            ResponseStatus.SUCCESS.apply {
                updateMessage("Template berhasil dihapus")
            }
        } catch (e: Exception) {
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal menghapus template: ${e.localizedMessage}")
            }
        }
    }

    // Update existing custom template
    suspend fun updateCustomTemplate(template: ScheduleTemplate): ResponseStatus {
        return try {
            dataStore!!.edit { preferences ->
                val currentTemplatesJson = preferences[CUSTOM_TEMPLATES_KEY] ?: "[]"
                val currentTemplates = try {
                    Json.decodeFromString<List<ScheduleTemplate>>(currentTemplatesJson)
                } catch (e: Exception) {
                    emptyList()
                }

                // Update template with matching ID
                val updatedTemplates = currentTemplates.map { existingTemplate ->
                    if (existingTemplate.id == template.id) template else existingTemplate
                }
                val updatedJson = Json.encodeToString(updatedTemplates)
                preferences[CUSTOM_TEMPLATES_KEY] = updatedJson
            }
            ResponseStatus.SUCCESS.apply {
                updateMessage("Template berhasil diperbarui")
            }
        } catch (e: Exception) {
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal memperbarui template: ${e.localizedMessage}")
            }
        }
    }

    // Helper function to validate essential user data
    private fun validateEssentialUserData(user: com.google.firebase.auth.FirebaseUser): Boolean {
        return !user.uid.isBlank() &&
                (!user.email.isNullOrBlank() || !user.displayName.isNullOrBlank())
    }

    // Helper function to validate User object
    private fun validateUserObject(user: User): Boolean {
        return !user.id.isNullOrBlank() &&
                (!user.email.isNullOrBlank() || !user.name.isNullOrBlank())
    }

    // Helper function to check if file exists in Firebase Storage
    private suspend fun checkFileExists(filePath: String): Boolean {
        return try {
            val storageRef = storage.reference.child(filePath)
            storageRef.metadata.await()
            true
        } catch (e: StorageException) {
            if (e.errorCode == StorageException.ERROR_OBJECT_NOT_FOUND) {
                false
            } else {
                throw e
            }
        }
    }

    // Helper function to safely delete file if it exists
    private suspend fun deleteFileIfExists(filePath: String): Boolean {
        return try {
            if (checkFileExists(filePath)) {
                val storageRef = storage.reference.child(filePath)
                storageRef.delete().await()
                Log.d("UserRepo", "Existing file deleted: $filePath")
                true
            } else {
                Log.d("UserRepo", "File does not exist: $filePath")
                false
            }
        } catch (e: Exception) {
            Log.e("UserRepo", "Error deleting file: ${e.message}", e)
            false
        }
    }

    // Helper function to safely delete file from URL if it exists
    private suspend fun deleteFileFromUrlIfExists(url: String): Boolean {
        return try {
            // Extract file path from Firebase Storage URL
            val filePath = url.substringAfter("/o/").substringBefore("?").replace("%2F", "/")
            deleteFileIfExists(filePath)
        } catch (e: Exception) {
            Log.e("UserRepo", "Error deleting file from URL: ${e.message}", e)
            false
        }
    }

    /**
     * NEW METHOD: Ensures user exists in Firestore after authentication
     * This should be called when currentUser is detected in ClientApp
     */
    suspend fun ensureUserExistsInFirestore(isSignIn: Boolean = false): ResponseStatus {
        return try {
            val user = auth.currentUser
                ?: return ResponseStatus.FAILED.apply {
                    updateMessage("No authenticated user found.")
                }

            // Reload user to ensure we have the latest data
            user.reload().await()

            // Validate essential user data
            if (!validateEssentialUserData(user)) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("Invalid user data: missing essential information (ID, email, or name)")
                }
            }

            val userDocSnapshot = db.collection(User.COLLECTION)
                .document(user.uid)
                .get()
                .await()

            if (userDocSnapshot.exists()) {
                val existingUser = userDocSnapshot.toObject(User::class.java)?.copy(id = user.uid)
                val expectedRole = if (isEmployee) User.EMPLOYEE_ROLE else User.CLIENT_ROLE

                // Check role mismatch
                if (existingUser?.role != expectedRole) {
                    authUI?.signOut(context!!)?.addOnCompleteListener {
                        // Also sign out from GoogleSignIn to force account picker next time
                        GoogleSignIn.getClient(
                            context,
                            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
                        ).signOut()
                    } ?: auth.signOut()
                    return ResponseStatus.FAILED.apply {
                        updateMessage("Access denied: User role mismatch.")
                    }
                }

                // Update user data if any essential fields are missing
                var needsUpdate = false
                val updatedUserData = existingUser?.copy(
                    id = user.uid, // Always ensure ID is set correctly
                    email = if (existingUser.email.isNullOrBlank()) {
                        needsUpdate = true
                        user.email ?: existingUser.email
                    } else existingUser.email,
                    name = if (existingUser.name.isNullOrBlank()) {
                        needsUpdate = true
                        user.displayName ?: existingUser.name ?: "User"
                    } else existingUser.name,
                    photoUrl = existingUser.photoUrl ?: user.photoUrl?.toString(),
                    updatedAt = if (needsUpdate) Timestamp.now() else existingUser.updatedAt,
                ) ?: User(
                    id = user.uid,
                    name = user.displayName ?: "User",
                    email = user.email ?: "",
                    photoUrl = user.photoUrl?.toString(),
                    role = expectedRole,
                    hasDoneOnboarding = false,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now(),
                )

                // Validate updated user data
                if (!validateUserObject(updatedUserData)) {
                    return ResponseStatus.FAILED.apply {
                        updateMessage("User data validation failed: missing essential information")
                    }
                }

                if (needsUpdate || existingUser == null) {
                    db.collection(User.COLLECTION)
                        .document(user.uid)
                        .set(updatedUserData)
                        .await()

                    Log.d("UserRepo", "Updated existing user with missing data: $updatedUserData")
                }

                Log.d("UserRepo", "User exists in Firestore: ${user.uid}")
            } else {
                // Create new user document
                val userData = User(
                    id = user.uid,
                    name = user.displayName ?: "User",
                    email = user.email ?: "",
                    photoUrl = user.photoUrl?.toString(),
                    role = if (isEmployee) User.EMPLOYEE_ROLE else User.CLIENT_ROLE,
                    hasDoneOnboarding = false,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now(),
                )

                // Validate essential data before saving
                if (!validateUserObject(userData)) {
                    return ResponseStatus.FAILED.apply {
                        updateMessage("User creation failed: missing essential information")
                    }
                }

                db.collection(User.COLLECTION)
                    .document(user.uid)
                    .set(userData)
                    .await()

                Log.d("UserRepo", "New user created in Firestore: $userData")
            }

            if (isSignIn)
                ResponseStatus.SUCCESS.apply {
                    updateMessage("Login Berhasil")
                }
            else
                ResponseStatus.SUCCESS.apply {
                    updateMessage("User successfully synchronized with Firestore")
                }
        } catch (e: Exception) {
            Log.e("UserRepo", "Error ensuring user exists in Firestore: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Firestore sync failed: ${e.localizedMessage}")
            }
        }
    }

    suspend fun changePfp(
        image: ByteArray,
    ): ResponseStatus {
        val currentUser = auth.currentUser
            ?: return ResponseStatus.FAILED.apply {
                updateMessage("No authenticated user found")
            }

        val storageRef =
            storage.reference.child("${User.COLLECTION}/${currentUser.uid}/profile/${AppHelper.getShortUUID()}.jpeg")
        return try {
            // Check and delete existing profile picture before uploading new one
            currentUser.photoUrl?.let { existingUri ->
                val existingUrl = existingUri.toString()
                Log.d("UserRepo", "Checking existing profile picture: $existingUrl")
                deleteFileFromUrlIfExists(existingUrl)
            }

            // Upload new profile picture
            storageRef.putBytes(image).await()
            val downloadUrl = storageRef.downloadUrl.await().toString()

            // Update Firebase Auth profile
            val profileUpdates = userProfileChangeRequest {
                photoUri = Uri.parse(downloadUrl)
            }
            currentUser.updateProfile(profileUpdates).await()

            // Update Firestore document while preserving ID
            db.collection(User.COLLECTION)
                .document(currentUser.uid)
                .update("photoUrl", downloadUrl, "updatedAt", Timestamp.now())
                .await()

            ResponseStatus.SUCCESS.apply {
                updateMessage("Success!")
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error: ${e.message}", e)
            Log.e("UserRepository", "Error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Failed: ${e.message}")
            }
        }
    }

    suspend fun editProfile(
        user: User,
        image: ByteArray? = null
    ): ResponseStatus {
        val currentUser = auth.currentUser
            ?: return ResponseStatus.FAILED.apply {
                updateMessage("No authenticated user found")
            }

        return try {
            var downloadUrl: String? = null

            // Upload image if provided
            if (image != null) {
                // Check and delete existing profile picture before uploading new one
                currentUser.photoUrl?.let { existingUri ->
                    val existingUrl = existingUri.toString()
                    Log.d("UserRepo", "Checking existing profile picture: $existingUrl")
                    deleteFileFromUrlIfExists(existingUrl)
                }

                val storageRef = storage.reference.child(
                    "${User.COLLECTION}/${currentUser.uid}/profile/${AppHelper.getShortUUID()}.jpeg"
                )

                // Upload new image
                storageRef.putBytes(image).await()
                downloadUrl = storageRef.downloadUrl.await().toString()

                // Update Firebase Auth profile
                val profileUpdates = userProfileChangeRequest {
                    displayName = user.name
                    photoUri = Uri.parse(downloadUrl)
                }

                currentUser.updateProfile(profileUpdates).await()
            } else {
                // If no new image, just update display name
                val profileUpdates = userProfileChangeRequest {
                    displayName = user.name
                }
                currentUser.updateProfile(profileUpdates).await()
            }

            // Prepare and store user metadata - ALWAYS preserve the ID
            val userMetadata = user.copy(
                id = currentUser.uid, // Always set the correct ID
                email = currentUser.email,
                photoUrl = downloadUrl ?: user.photoUrl, // Keep existing photo URL if no new image
                hasDoneOnboarding = true,
                updatedAt = Timestamp.now(),
            )

            // Validate user data before saving
            if (!validateUserObject(userMetadata)) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("User data validation failed: missing essential information")
                }
            }

            db.collection(User.COLLECTION)
                .document(currentUser.uid)
                .set(userMetadata)
                .await()

            ResponseStatus.SUCCESS.apply {
                updateMessage("Data baru telah disimpan")
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error: ${e.message}", e)
            Log.e("UserRepository", "Error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Failed: ${e.message}")
            }
        }
    }

    fun getProfileData(
        onDataUpdated: (User) -> Unit,
        onError: (Exception) -> Unit
    ) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            onError(Exception("No authenticated user found"))
            return
        }

        registration = db.collection(User.COLLECTION)
            .document(currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                try {
                    // Always preserve the user ID from auth
                    val userId = currentUser.uid
                    val userData = snapshot?.toObject(User::class.java)?.copy(id = userId)
                        ?: User(
                            id = userId,
                            name = currentUser.displayName ?: "User",
                            email = currentUser.email ?: ""
                        )

                    // Validate user data before processing
                    if (!validateUserObject(userData)) {
                        Log.e("UserRepo", "User data validation failed for user: $userId")
                        onError(Exception("User data validation failed"))
                        return@addSnapshotListener
                    }

                    // If user is an employee (doctor), calculate rating and transaction data
                    if (userData.role == User.EMPLOYEE_ROLE && !userData.email.isNullOrBlank()) {
                        // Launch coroutine to fetch rating data without blocking the listener
                        CoroutineScope(Dispatchers.IO).launch {
                            try {
                                val enhancedUser = calculateDoctorStats(userData)
                                // Switch back to main thread to call the callback
                                withContext(Dispatchers.Main) {
                                    onDataUpdated(enhancedUser)
                                }
                            } catch (e: Exception) {
                                withContext(Dispatchers.Main) {
                                    Log.e("Repo", "Error calculating doctor stats: ${e.message}", e)
                                    // Still return basic user data with preserved ID if rating calculation fails
                                    onDataUpdated(userData)
                                }
                            }
                        }
                    } else {
                        // For non-employee users, return data immediately with preserved ID
                        onDataUpdated(userData)
                    }

                } catch (e: Exception) {
                    Log.e("Repo", "Error processing user data: ${e.message}", e)
                    onError(e)
                }
            }
    }

    private suspend fun calculateDoctorStats(user: User): User {
        // Validate input user
        if (!validateUserObject(user)) {
            Log.e("UserRepo", "Invalid user data passed to calculateDoctorStats")
            return user
        }

        // Calculate average rating from transactions
        val transactions = db.collection(Order.COLLECTION)
            .whereEqualTo(Order.DOCTOR_EMAIL, user.email)
            .get()
            .await()

        var totalRating = 0.0
        var count = 0
        var completedCount = 0

        for (doc in transactions) {
            val rating = doc.getDouble("rating")
            val status = doc.getString("order_status")

            if (rating != null && rating > 0) {
                totalRating += rating
                count++
            }

            if (status == "COMPLETE") {
                completedCount++
            }
        }

        val averageRating = if (count > 0) totalRating / count else 0.0

        // Update employeeData.rating in User object
        val updatedEmployee = user.employeeData?.copy(
            rating = averageRating,
            transactionComplete = completedCount
        )

        // Ensure the user ID is preserved when returning the enhanced user
        return user.copy(
            id = user.id, // Explicitly preserve ID
            employeeData = updatedEmployee
        )
    }

    fun removeListener() {
        registration?.remove()
    }

    // Add this method to your UserRepository class
    suspend fun updateSchedule(schedule: List<ScheduleDay>): ResponseStatus {
        val currentUser = auth.currentUser
            ?: return ResponseStatus.FAILED.apply {
                updateMessage("No authenticated user found")
            }

        return try {
            // Validate input
            if (schedule.isEmpty()) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("Daftar jadwal kerja tidak boleh kosong")
                }
            }

            val normalizedSchedule = schedule.map { day ->
                if (day.availableHours.isEmpty()) {
                    day.copy(workingDay = false, fullDayOff = true)
                } else {
                    day
                }
            }
            // Update the employeeData.hariLibur field in Firestore
            db.collection(User.COLLECTION)
                .document(currentUser.uid)
                .update(
                    Employee.SCHEDULE, normalizedSchedule,
                    "updatedAt", Timestamp.now()
                )
                .await()

            Log.d("UserRepo", "Berhasil memperbarui jadwal kerja!")

            ResponseStatus.SUCCESS.apply {
                updateMessage("Berhasil memperbarui jadwal kerja!")
            }
        } catch (e: Exception) {
            Log.e("UserRepo", "Error updating jadwal kerja: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal memperbarui jadwal kerja: ${e.localizedMessage}")
            }
        }
    }

    suspend fun getUserById(id: String): User? {
        return try {
            val userDoc = db.collection(User.COLLECTION).document(id).get().await()
            val user = userDoc.toObject(User::class.java)?.copy(id = id)

            // Validate user data before returning
            if (user != null && !validateUserObject(user)) {
                Log.e("UserRepo", "User data validation failed for getUserById: $id")
                return null
            }

            user
        } catch (e: Exception) {
            Log.e("Repo", "Error: ${e.message}", e)
            Log.e("UserRepository", "Error: ${e.message}", e)
            null
        }
    }

    suspend fun signUp(username: String, email: String, password: String): ResponseStatus {
        return try {
            // Create user in Firebase Auth
            auth.createUserWithEmailAndPassword(email, password).await()
            val user = auth.currentUser
            user?.let {
                try {
                    // Validate essential user data
                    if (!validateEssentialUserData(user)) {
                        return ResponseStatus.FAILED.apply {
                            updateMessage("User creation failed: missing essential information")
                        }
                    }

                    // Update display name in Auth
                    val profileUpdates = UserProfileChangeRequest.Builder()
                        .setDisplayName(username)
                        .build()
                    user.updateProfile(profileUpdates).await()

                    // Note: We don't save to Firestore here anymore
                    // This will be handled by ensureUserExistsInFirestore() in ClientApp
                    Log.d("UserRepo", "User created in Firebase Auth: ${user.uid}")

                    ResponseStatus.SUCCESS.apply {
                        updateMessage("Success!")
                    }
                } catch (e: Exception) {
                    Log.e("Repo", "Error during profile update: ${e.message}", e)
                    ResponseStatus.FAILED.apply {
                        updateMessage("Failed: ${e.message}")
                    }
                }
            } ?: run {
                ResponseStatus.FAILED.apply {
                    updateMessage("Failed: User is null after creation")
                }
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error during sign up: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Failed: ${e.message}")
            }
        }
    }

    // Updated signUpTenagaMedis method in UserRepository
    suspend fun signUpTenagaMedis(
        username: String,
        email: String,
        strNumber: String,
        bank: String,
        bankRef: String,
        roleType: MedicalSpecialist,
        password: String
    ): ResponseStatus {
        return try {
            // Create a temporary user ID, since we're not using Firebase Auth's ID yet
            val userId = UUID.randomUUID().toString()

            // Check if the email is already in use
            val existingUserQuery = db.collection(User.COLLECTION)
                .whereEqualTo("email", email)
                .get()
                .await()

            if (!existingUserQuery.isEmpty) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("Email sudah terdaftar.")
                }
            }

            // Create employee data
            val employeeData = Employee(
                strNumber = strNumber,
                bankName = bank,
                accountNumber = bankRef,
                type = roleType.displayName,
                rating = 0.0,
                transactionComplete = 0,
                workPlace = "",
                graduateAt = "",
                experienceYear = "",
                lastDegree = "",
                schedule = emptyList()
            )

            // Create a new User object with pending status
            val userData = User(
                id = userId,
                name = username,
                email = email,
                password = password,
                photoUrl = null,
                role = User.EMPLOYEE_ROLE,
                employeeData = employeeData,
                hasDoneOnboarding = false,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now(),
                confirmation = AccountStatus.PENDING,
            )

            // Insert the new user document into Firestore
            db.collection(User.COLLECTION)
                .document(userId)
                .set(userData)
                .await()

            Log.d("UserRepo", "New employee user pending approval in Firestore: $userId")

            ResponseStatus.SUCCESS.apply {
                updateMessage("Pendaftaran berhasil! Akun anda akan segera diverifikasi oleh admin.")
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error during employee sign up: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal mendaftar: ${e.localizedMessage}")
            }
        }
    }

    // Helper method to create new user data
    private fun createNewUserData(
        user: com.google.firebase.auth.FirebaseUser
    ): User {
        val baseUserData = User(
            id = user.uid,
            name = user.displayName ?: "User",
            email = user.email ?: "",
            photoUrl = user.photoUrl?.toString(),
            role = if (isEmployee) User.EMPLOYEE_ROLE else User.CLIENT_ROLE,
            hasDoneOnboarding = false,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now(),
            confirmation = AccountStatus.PENDING,
        )

        // If this is an employee and we have pending signup data, add employee-specific information
        return if (isEmployee && pendingEmployeeData != null) {
            val employeeData = Employee(
                strNumber = pendingEmployeeData!!.strNumber,
                bankName = pendingEmployeeData!!.bank,
                accountNumber = pendingEmployeeData!!.bankRef,
                type = pendingEmployeeData!!.roleType.displayName,
                // Initialize other employee fields with defaults
                rating = 0.0,
                transactionComplete = 0,
                workPlace = "",
                graduateAt = "",
                experienceYear = "",
                lastDegree = "",
                schedule = emptyList() // Will be set up during onboarding
            )

            baseUserData.copy(
                employeeData = employeeData,
                confirmation = AccountStatus.PENDING // Employees need approval
            )
        } else {
            baseUserData
        }
    }

    // Data class to hold employee signup information
    data class EmployeeSignupData(
        val strNumber: String,
        val bank: String,
        val bankRef: String,
        val roleType: MedicalSpecialist
    )

    // Alternative method using the existing flow pattern
    suspend fun signUpTenagaMedisAlternative(
        username: String,
        email: String,
        strNumber: String,
        bank: String,
        bankRef: String,
        roleType: MedicalSpecialist,
        password: String
    ): ResponseStatus {
        // Store employee signup data temporarily in a companion object or pass it through the app state
        pendingEmployeeData = EmployeeSignupData(strNumber, bank, bankRef, roleType)

        // First create the user in Firebase Auth (reuse existing method)
        val signupResult =
            signUpTenagaMedis(username, email, strNumber, bank, bankRef, roleType, password)

        return signupResult
    }

    private val CUSTOM_TEMPLATES_KEY = stringPreferencesKey("custom_templates")

    // Temporary storage for employee signup data
    var pendingEmployeeData: EmployeeSignupData? = null

    suspend fun signIn(username: String, password: String): ResponseStatus {
        return try {
            // Sign in with Firebase Auth
            auth.signInWithEmailAndPassword(username, password).await()

            val user = auth.currentUser
            if (user != null && !validateEssentialUserData(user)) {
                auth.signOut()
                return ResponseStatus.FAILED.apply {
                    updateMessage("Sign in failed: User data validation failed")
                }
            }

            // Note: We don't handle Firestore operations here anymore
            // This will be handled by ensureUserExistsInFirestore() in ClientApp
            Log.d("UserRepo", "User signed in: ${auth.currentUser?.uid}")
            ensureUserExistsInFirestore(true)
//            ResponseStatus.SUCCESS.apply {
//                updateMessage("Login Berhasil")
//            }
        } catch (e: Exception) {
            Log.e("Repo", "Error: ${e.message}", e)
            Log.e("LoginViewModel", "Error: ${e.message}", e)

            val message = when {
                e.message?.contains("incorrect", ignoreCase = true) == true ->
                    "Email atau Kata Sandi salah"

                e.message?.contains("format", ignoreCase = true) == true ->
                    "Format Email tidak benar"

                e.message?.contains("no user record", ignoreCase = true) == true ->
                    "Pengguna tidak ditemukan"

                e.message?.contains("network error", ignoreCase = true) == true ->
                    "Tidak ada koneksi internet"

                else -> e.message ?: "Terjadi Kesalahan."
            }

            ResponseStatus.FAILED.apply {
                updateMessage("Login gagal: $message")
            }
        }
    }

    suspend fun signOut(): ResponseStatus {
        return try {
            authUI?.signOut(context!!)?.addOnCompleteListener {
                // Also sign out from GoogleSignIn to force account picker next time
                GoogleSignIn.getClient(
                    context,
                    GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
                ).signOut()
            } ?: auth.signOut()
            ResponseStatus.SUCCESS.apply {
                updateMessage("Berhasil Keluar")
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error: ${e.message}", e)
            Log.e("LoginViewModel", "Error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage(e.message ?: "Terjadi Kesalahan.")
            }
        }
    }

    suspend fun submitForgotPassword(email: String): ResponseStatus {
        return try {
            auth.sendPasswordResetEmail(email).await()
            ResponseStatus.SUCCESS.apply {
                updateMessage("Link reset kata sandi telah dikirim ke email.")
            }
        } catch (e: FirebaseAuthInvalidUserException) {
            Log.e("ForgotPasswordVM", "Email not found: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Email tidak ditemukan. Pastikan email sudah terdaftar.")
            }
        } catch (e: IllegalArgumentException) {
            Log.e("ForgotPasswordVM", "Invalid email format: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Format email tidak valid.")
            }
        } catch (e: Exception) {
            Log.e("Repo", "Error: ${e.message}", e)
            Log.e("ForgotPasswordVM", "Error: ${e.message}", e)

            val message = when {
                e.message?.contains("network error", ignoreCase = true) == true ->
                    "Tidak ada koneksi internet."

                e.message?.contains("badly formatted", ignoreCase = true) == true ->
                    "Format email tidak valid."

                else -> e.message ?: "Terjadi kesalahan saat mengirim reset password."
            }

            ResponseStatus.FAILED.apply {
                updateMessage("Gagal mengirim email reset: $message")
            }
        }
    }

    // Modified handleSignInResult for Google Sign-In
    suspend fun handleSignInResult(): ResponseStatus {
        return try {
            val user = auth.currentUser
                ?: return ResponseStatus.FAILED.apply {
                    updateMessage("No authenticated user found.")
                }

            // Reload user to ensure we have the latest data
            user.reload().await()

            // Validate essential user data
            if (!validateEssentialUserData(user)) {
                auth.signOut()
                return ResponseStatus.FAILED.apply {
                    updateMessage("Google Sign-In failed: User data validation failed")
                }
            }

            // Note: We don't save to Firestore here anymore
            // This will be handled by ensureUserExistsInFirestore() in ClientApp
            Log.d("UserRepo", "Google Sign-In successful for user: ${user.uid}")

            ResponseStatus.SUCCESS.apply {
                updateMessage("Google Sign-In successful!")
            }
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Google Sign-In failed: ${e.localizedMessage}")
            }
        }
    }

    // Add this method to your UserRepository class
    suspend fun getUserByEmail(email: String): User? {
        return try {
            val querySnapshot = db.collection(User.COLLECTION)
                .whereEqualTo(User.EMAIL, email)
                .get()
                .await()

            if (querySnapshot.isEmpty) {
                Log.d("UserRepo", "No user found with email: $email")
                return null
            }

            val userDoc = querySnapshot.documents.first()
            val user = userDoc.toObject(User::class.java)?.copy(id = userDoc.id)

            // Validate user data before returning
            if (user != null && !validateUserObject(user)) {
                Log.e("UserRepo", "User data validation failed for getUserByEmail: $email")
                return null
            }

            Log.d("UserRepo", "User found with email: $email, status: ${user?.confirmation}")
            user
        } catch (e: Exception) {
            Log.e("UserRepository", "Error getting user by email: ${e.message}", e)
            null
        }
    }

    // Add this method to your UserRepository class
    suspend fun updateUserRegistrationData(
        userId: String,
        username: String,
        email: String,
        strNumber: String,
        bank: String,
        bankRef: String,
        roleType: MedicalSpecialist,
        password: String? = null
    ): ResponseStatus {
        return try {
            // Validate input
            if (userId.isBlank()) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("User ID tidak valid")
                }
            }

            // Check if user exists
            val userDoc = db.collection(User.COLLECTION).document(userId).get().await()
            if (!userDoc.exists()) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("User tidak ditemukan")
                }
            }

            // Prepare update data
            val updateMap = mutableMapOf<String, Any>(
                "name" to username.trim(),
                "employeeData.strNumber" to strNumber.trim(),
                "employeeData.bankName" to bank.trim(),
                "employeeData.accountNumber" to bankRef.trim(),
                "employeeData.type" to roleType.displayName,
                "updatedAt" to Timestamp.now(),
                "confirmation" to AccountStatus.PENDING.value,
            )

            // Add password to update map if provided
            if (!password.isNullOrBlank()) {
                updateMap["password"] = password
            }

            // Update the user document in Firestore
            db.collection(User.COLLECTION)
                .document(userId)
                .update(updateMap)
                .await()

            Log.d("UserRepo", "Successfully updated user registration data for user: $userId")

            ResponseStatus.SUCCESS.apply {
                updateMessage("Data berhasil diperbarui!")
            }
        } catch (e: Exception) {
            Log.e("UserRepo", "Error updating user registration data: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal memperbarui data: ${e.localizedMessage}")
            }
        }
    }

    suspend fun registerAcceptedEmployeeToAuth(userId: String): ResponseStatus {
        return try {
            // Get the user document from Firestore
            val userDoc = db.collection(User.COLLECTION).document(userId).get().await()
            if (!userDoc.exists()) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("User tidak ditemukan")
                }
            }

            val user = userDoc.toObject(User::class.java)?.copy(id = userId)
            if (user == null) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("Data user tidak valid")
                }
            }

            // Validate user data
            if (!validateUserObject(user)) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("User data validation failed")
                }
            }

            // Check if user is accepted and not yet registered to Firebase Auth
            if (user.confirmation != AccountStatus.ACCEPTED) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("User belum diterima atau sudah terdaftar")
                }
            }

            if (user.email.isNullOrBlank() || user.password.isNullOrBlank()) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("Email atau password tidak ditemukan")
                }
            }

            // Create user in Firebase Auth
            val authResult = auth.createUserWithEmailAndPassword(user.email, user.password).await()
            val firebaseUser = authResult.user
                ?: return ResponseStatus.FAILED.apply {
                    updateMessage("Gagal membuat akun Firebase Auth")
                }

            val newUserId = firebaseUser.uid

            // Update Firebase Auth profile
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(user.name)
                .apply {
                    user.photoUrl?.let { photoUrl ->
                        setPhotoUri(Uri.parse(photoUrl))
                    }
                }
                .build()

            firebaseUser.updateProfile(profileUpdates).await()

            // Prepare updated user data with new Firebase Auth UID
            val updatedUserData = user.copy(
                id = newUserId,
                password = null, // Remove password from Firestore for security
                hasDoneOnboarding = false, // Reset onboarding status
                updatedAt = Timestamp.now()
            )

            // Validate updated user data
            if (!validateUserObject(updatedUserData)) {
                // Rollback: delete the created Firebase Auth user
                firebaseUser.delete().await()
                return ResponseStatus.FAILED.apply {
                    updateMessage("Updated user data validation failed")
                }
            }

            try {
                // Create new document with Firebase Auth UID
                db.collection(User.COLLECTION)
                    .document(newUserId)
                    .set(updatedUserData)
                    .await()

                // Delete the old document with temporary UUID
                db.collection(User.COLLECTION)
                    .document(userId)
                    .delete()
                    .await()

                Log.d("UserRepo", "Successfully registered employee to Firebase Auth. Old ID: $userId, New ID: $newUserId")

                ResponseStatus.SUCCESS.apply {
                    updateMessage("Employee berhasil didaftarkan ke Firebase Auth!")
                }

            } catch (e: Exception) {
                // Rollback: delete the created Firebase Auth user if Firestore operations fail
                try {
                    firebaseUser.delete().await()
                } catch (deleteException: Exception) {
                    Log.e("UserRepo", "Failed to rollback Firebase Auth user creation: ${deleteException.message}", deleteException)
                }
                throw e
            }

        } catch (e: Exception) {
            Log.e("UserRepo", "Error registering employee to Firebase Auth: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal mendaftarkan employee: ${e.localizedMessage}")
            }
        }
    }

    // Helper method to batch process multiple accepted employees
    suspend fun registerAllAcceptedEmployeesToAuth(): ResponseStatus {
        return try {
            // Get all accepted users who are employees but not yet registered to Firebase Auth
            val acceptedEmployees = db.collection(User.COLLECTION)
                .whereEqualTo("role", User.EMPLOYEE_ROLE)
                .whereEqualTo("confirmation", AccountStatus.ACCEPTED.value)
                .get()
                .await()

            if (acceptedEmployees.isEmpty) {
                return ResponseStatus.SUCCESS.apply {
                    updateMessage("Tidak ada employee yang perlu didaftarkan")
                }
            }

            var successCount = 0
            var failCount = 0
            val errors = mutableListOf<String>()

            for (document in acceptedEmployees.documents) {
                val userId = document.id
                val user = document.toObject(User::class.java)?.copy(id = userId)

                // Skip if user data is invalid or password is missing (already processed)
                if (user?.password.isNullOrBlank()) {
                    Log.d("UserRepo", "Skipping user $userId - already processed or missing password")
                    continue
                }

                try {
                    val result = registerAcceptedEmployeeToAuth(userId)
                    if (result == ResponseStatus.SUCCESS) {
                        successCount++
                        Log.d("UserRepo", "Successfully processed employee: ${user?.email}")
                    } else {
                        failCount++
                        errors.add("${user?.email}: ${result.message}")
                    }
                } catch (e: Exception) {
                    failCount++
                    errors.add("${user?.email}: ${e.localizedMessage}")
                    Log.e("UserRepo", "Error processing employee ${user?.email}: ${e.message}", e)
                }
            }

            ResponseStatus.SUCCESS.apply {
                updateMessage("Batch registration completed. Success: $successCount, Failed: $failCount")
            }

        } catch (e: Exception) {
            Log.e("UserRepo", "Error in batch employee registration: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal melakukan batch registration: ${e.localizedMessage}")
            }
        }
    }

    // Method to check if an employee user needs Firebase Auth registration
    suspend fun checkEmployeeAuthStatus(userId: String): ResponseStatus {
        return try {
            val userDoc = db.collection(User.COLLECTION).document(userId).get().await()
            if (!userDoc.exists()) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("User tidak ditemukan")
                }
            }

            val user = userDoc.toObject(User::class.java)?.copy(id = userId)
            if (user == null) {
                return ResponseStatus.FAILED.apply {
                    updateMessage("Data user tidak valid")
                }
            }

            when {
                user.role != User.EMPLOYEE_ROLE -> {
                    ResponseStatus.FAILED.apply {
                        updateMessage("User bukan employee")
                    }
                }
                user.confirmation != AccountStatus.ACCEPTED -> {
                    ResponseStatus.FAILED.apply {
                        updateMessage("Employee belum diterima")
                    }
                }
                user.password.isNullOrBlank() -> {
                    ResponseStatus.SUCCESS.apply {
                        updateMessage("Employee sudah terdaftar di Firebase Auth")
                    }
                }
                else -> {
                    ResponseStatus.SUCCESS.apply {
                        updateMessage("Employee siap didaftarkan ke Firebase Auth")
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("UserRepo", "Error checking employee auth status: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Error: ${e.localizedMessage}")
            }
        }
    }
}
