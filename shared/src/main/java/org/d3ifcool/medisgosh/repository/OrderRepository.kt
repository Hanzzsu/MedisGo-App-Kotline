package org.d3ifcool.medisgosh.repository

import android.graphics.Bitmap
import android.util.Log
import com.abidzakly.essentials.geolocation.AddressResult
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.d3ifcool.medisgosh.model.MedicalReport
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.PaymentStatus
import java.util.Calendar
import java.util.Locale

class OrderRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val uid: String,
    private val storage: FirebaseStorage,
) {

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
                Log.d("OrderRepo", "Existing file deleted: $filePath")
                true
            } else {
                Log.d("OrderRepo", "File does not exist: $filePath")
                false
            }
        } catch (e: Exception) {
            Log.e("OrderRepo", "Error deleting file: ${e.message}", e)
            false
        }
    }

    // Helper function to safely delete file from URL if it exists
    private suspend fun deleteFileFromUrlIfExists(url: String): Boolean {
        return try {
            val filePath = MediaUtils.getFilePathFromUrl(url) ?: return false
            deleteFileIfExists(filePath)
        } catch (e: Exception) {
            Log.e("OrderRepo", "Error deleting file from URL: ${e.message}", e)
            false
        }
    }

    fun getOrdersFlow(
        isEmployee: Boolean,
        email: String? = null,
        status: List<OrderStatus> = OrderStatus.entries,
        filterColumn: String? = null,
        filterKey: String? = null,
    ): Flow<List<OrderDTO>> = callbackFlow {
        val emailField = if (isEmployee) Order.DOCTOR_EMAIL else Order.PATIENT_EMAIL
        val userEmail = email ?: auth.currentUser?.email

        if (userEmail.isNullOrEmpty()) {
            trySend(emptyList())
            close(IllegalStateException("User email is null or empty"))
            return@callbackFlow
        }

        // Build the query conditionally
        var query = db.collection(Order.COLLECTION)
            .whereEqualTo(emailField, userEmail)

        // Apply filter only if both filterColumn and filterKey are not null/empty
        if (!filterColumn.isNullOrEmpty() && !filterKey.isNullOrEmpty()) {
            query = query.whereEqualTo(filterColumn, filterKey)
        }

        query = query.whereIn(Order.ORDER_STATUS, status)
            .orderBy(Order.CREATED_AT, Query.Direction.DESCENDING)

        val listenerRegistration = query.addSnapshotListener { snapshots, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            if (snapshots == null || snapshots.isEmpty) {
                trySend(emptyList())
                return@addSnapshotListener
            }

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val orderDTOs = snapshots.documents.mapNotNull { doc ->
                        val data = doc.data ?: return@mapNotNull null

                        val id = data["order_id"] as? String
                        val amount = (data["amount"] as? Long)?.toInt()
                        val appointmentTime = data["appointmentTime"] as? Timestamp
                        val description = data["description"] as? String
                        val orderStatus =
                            OrderStatus.fromValue(data["order_status"] as? String?)
                        val paymentStatus =
                            PaymentStatus.fromValue(data["payment_status"] as? String?)
                        val paymentMethod = data["payment_method"] as? String
                        val supportingImageUrl = data["supportingImageUrl"] as? String
                        val homeImageUrl = data["homeImageUrl"] as? String

                        val clientEmail = data["email_pasien"] as? String
                        val doctorEmail = data["email_tenaga_medis"] as? String

                        val token = data["token"] as? String
                        val rating = (data["rating"] as? Long)?.toInt()
                        val feedback = data["feedback"] as? String
                        val feedbackImageUrl = data["feedbackImageUrl"] as? String
                        val rejectNote = data["reject_note"] as? String
                        val createdAt = data["created_at"] as? Timestamp
                        val updatedAt = data["updated_at"] as? Timestamp
                        val statusUpdatedAt = data["status_updated_at"] as? Timestamp

                        // Fetch location data
                        val patientLocation = parseAddressResult(data["patient_location"])
                        val doctorLocation = parseAddressResult(data["doctor_location"])

                        suspend fun fetchUser(email: String?): User? {
                            if (email.isNullOrEmpty()) return null
                            val result = db.collection(User.COLLECTION)
                                .whereEqualTo("email", email)
                                .get()
                                .await()
                            return result.documents.firstOrNull()?.toObject(User::class.java)
                                ?.copy(id = result.first().id)
                        }

                        val client = fetchUserWithMedicalReports(clientEmail)
                        val doctor = fetchUser(doctorEmail)

                        OrderDTO(
                            id = id,
                            client = client,
                            doctor = doctor,
                            patientLocation = patientLocation,
                            doctorLocation = doctorLocation,
                            amount = amount,
                            appointmentTime = appointmentTime,
                            description = description,
                            orderStatus = orderStatus,
                            paymentStatus = paymentStatus,
                            paymentMethod = paymentMethod,
                            rating = rating,
                            token = token,
                            feedback = feedback,
                            feedbackImageUrl = feedbackImageUrl,
                            supportingImageUrl = supportingImageUrl,
                            homeImageUrl = homeImageUrl,
                            rejectNote = rejectNote,
                            createdAt = createdAt,
                            updatedAt = updatedAt,
                            statusUpdatedAt = statusUpdatedAt,
                        )
                    }

                    trySend(orderDTOs)
                } catch (e: Exception) {
                    close(e)
                }
            }
        }

        awaitClose { listenerRegistration.remove() }
    }

    fun getOrderDocFlow(orderId: String): Flow<OrderDTO?> = callbackFlow {
        val orderDocRef = db.collection(Order.COLLECTION).document(orderId)

        val listener = orderDocRef.addSnapshotListener { snapshot, error ->
            if (error != null) {
                close(error)
                return@addSnapshotListener
            }

            val orderData = snapshot?.data
            if (orderData == null) {
                trySend(null)
                return@addSnapshotListener
            }

            val id = orderData["order_id"] as? String
            val amount = (orderData["amount"] as? Long)?.toInt()
            val appointmentTime = orderData["appointmentTime"] as? Timestamp
            val description = orderData["description"] as? String
            val orderStatus =
                (orderData["order_status"] as? String)?.let { OrderStatus.valueOf(it) }
            val paymentStatus = PaymentStatus.fromValue(orderData["payment_status"] as? String?)
            val paymentMethod = orderData["payment_method"] as? String
            val supportingImageUrl = orderData["supportingImageUrl"] as? String
            val rejectNote = orderData["reject_note"] as? String
            val homeImageUrl = orderData["homeImageUrl"] as? String
            val clientEmail = orderData["email_pasien"] as? String
            val doctorEmail = orderData["email_tenaga_medis"] as? String

            val token = orderData["token"] as? String
            val rating = (orderData["rating"] as? Long)?.toInt()
            val feedback = orderData["feedback"] as? String
            val feedbackImageUrl = orderData["feedbackImageUrl"] as? String
            val createdAt = orderData["created_at"] as? Timestamp
            val updatedAt = orderData["updated_at"] as? Timestamp
            val statusUpdatedAt = orderData["status_updated_at"] as? Timestamp

            // Fetch location data
            val patientLocation = parseAddressResult(orderData["patient_location"])
            val doctorLocation = parseAddressResult(orderData["doctor_location"])

            suspend fun fetchUserByEmail(email: String?): User? {
                if (email.isNullOrEmpty()) return null
                val querySnapshot = db.collection(User.COLLECTION)
                    .whereEqualTo(User.EMAIL, email)
                    .get()
                    .await()
                return querySnapshot.documents.firstOrNull()?.toObject(User::class.java)
            }

            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val client = fetchUserWithMedicalReports(clientEmail)
                    val doctor = fetchUserByEmail(doctorEmail)
                    val orderDTO = OrderDTO(
                        id = id,
                        client = client,
                        doctor = doctor,
                        patientLocation = patientLocation,
                        doctorLocation = doctorLocation,
                        amount = amount,
                        appointmentTime = appointmentTime,
                        description = description,
                        orderStatus = orderStatus,
                        paymentStatus = paymentStatus,
                        paymentMethod = paymentMethod,
                        rating = rating,
                        token = token,
                        feedback = feedback,
                        supportingImageUrl = supportingImageUrl,
                        homeImageUrl = homeImageUrl,
                        feedbackImageUrl = feedbackImageUrl,
                        rejectNote = rejectNote,
                        createdAt = createdAt,
                        updatedAt = updatedAt,
                        statusUpdatedAt = statusUpdatedAt,
                    )
                    trySend(orderDTO)
                } catch (e: Exception) {
                    close(e)
                }
            }
        }

        awaitClose { listener.remove() }
    }

    // Helper function to parse AddressResult from Firestore data
    private fun parseAddressResult(locationData: Any?): AddressResult? {
        return when (locationData) {
            is Map<*, *> -> {
                try {
                    val name = locationData["name"] as? String ?: return null
                    val displayName = locationData["displayName"] as? String ?: return null
                    val latitude = (locationData["latitude"] as? Number)?.toDouble() ?: return null
                    val longitude =
                        (locationData["longitude"] as? Number)?.toDouble() ?: return null

                    AddressResult(
                        name = name,
                        displayName = displayName,
                        latitude = latitude,
                        longitude = longitude
                    )
                } catch (e: Exception) {
                    null
                }
            }

            else -> null
        }
    }

    suspend fun submitOrder(order: Order, bitmap: Bitmap, homeBitmap: Bitmap): ResponseStatus {
        // Check if the selected time slot is already taken
        try {
            val existingOrders = db.collection(Order.COLLECTION)
                .whereEqualTo(Order.DOCTOR_EMAIL, order.emailTenagaMedis)
                .whereEqualTo(Order.APPOINTMENT_TIME, order.appointmentTime)
                .get()
                .await()

            if (!existingOrders.isEmpty) {
                // Format the date and time for error message
                val appointmentCal = Calendar.getInstance().apply {
                    timeInMillis = order.appointmentTime?.toDate()?.time ?: 0
                }
                val dateFormat = java.text.SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                val timeFormat = java.text.SimpleDateFormat("HH:mm", Locale("id", "ID"))
                val formattedDate = dateFormat.format(appointmentCal.time)
                val formattedTime = timeFormat.format(appointmentCal.time)

                return ResponseStatus.FAILED.apply {
                    updateMessage("Jadwal yang anda pilih telah terisi ($formattedDate - $formattedTime)")
                }
            }
        } catch (e: Exception) {
            Log.d("OrderRepo", "Error checking existing orders: ${e.message}")
        }

        val byteArr = MediaUtils.bitmapToByteArray(bitmap)
        val byteArrHome = MediaUtils.bitmapToByteArray(homeBitmap)

        return try {
            val orderId = db.collection(Order.COLLECTION).document().id

            // Upload complaint image
            val storageRefKeluhan = storage.reference.child(
                "${Order.COLLECTION}/$orderId/${Order.STORAGE_KELUHAN}/${AppHelper.getShortUUID()}.jpeg"
            )
            storageRefKeluhan.putBytes(byteArr).await()
            val keluhanUrl = storageRefKeluhan.downloadUrl.await().toString()

            // Upload home image
            val storageRefHome = storage.reference.child(
                "${Order.COLLECTION}/$orderId/${Order.STORAGE_HOME}/${AppHelper.getShortUUID()}.jpeg"
            )
            storageRefHome.putBytes(byteArrHome).await()
            val homeUrl = storageRefHome.downloadUrl.await().toString()

            // Save order with both image URLs
            db.collection(Order.COLLECTION).document(orderId)
                .set(
                    order.copy(
                        orderId = orderId,
                        supportingImageUrl = keluhanUrl,
                        homeImageUrl = homeUrl, // Add this property in your Order data class
                        orderStatus = OrderStatus.UNPAID,
                        paymentStatus = PaymentStatus.PLACEHOLDER,
                        createdAt = Timestamp.now(),
                        updatedAt = Timestamp.now(),
                        statusUpdatedAt = Timestamp.now(),
                        rating = 0,
                        amount = 95000,
                    )
                ).await()

            ResponseStatus.SUCCESS.apply {
                updateMessage("Janji telah dibuat!")
            }
        } catch (e: Exception) {
            Log.d("OrderRepo", "${e.message}")
            ResponseStatus.FAILED.apply {
                updateMessage("Unknown Error Occurred")
            }
        }
    }


    suspend fun submitFeedback(order: Order, bitmap: Bitmap?): ResponseStatus {
        val byteArr = bitmap?.let { MediaUtils.bitmapToByteArray(it) }
        Log.d("OrderRepo", "orderId: ${order.orderId}")
        return try {
            val existingOrder =
                db.collection(Order.COLLECTION).document(order.orderId!!).get().await()
                    .toObject(Order::class.java)
            existingOrder?.let { data ->
                var downloadUrl: String? = null

                // Handle image upload if bitmap is provided
                if (byteArr != null) {
                    // Check if there's an existing feedback image and delete it
                    data.feedbackImageUrl?.let { existingUrl ->
                        Log.d("OrderRepo", "Checking existing feedback image: $existingUrl")
                        deleteFileFromUrlIfExists(existingUrl)
                    }

                    // Generate new storage path for feedback image
                    val storageRef = storage.reference.child(
                        "${Order.COLLECTION}/${order.orderId}/${Order.STORAGE_FEEDBACK}/${AppHelper.getShortUUID()}.jpeg"
                    )

                    // Upload new image
                    storageRef.putBytes(byteArr).await()
                    downloadUrl = storageRef.downloadUrl.await().toString()
                }

                // Update order with new feedback data
                db.collection(Order.COLLECTION).document(order.orderId!!)
                    .set(
                        data.copy(
                            rating = order.rating,
                            feedback = order.feedback,
                            feedbackImageUrl = downloadUrl ?: data.feedbackImageUrl,
                            updatedAt = Timestamp.now(),
                        )
                    ).await()

                return ResponseStatus.SUCCESS.apply {
                    updateMessage("Berhasil Simpan Feedback!")
                }
            }
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal Simpan Feedback!")
            }
        } catch (e: Exception) {
            Log.e("OrderRepo", "${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Unknown Error Occurred")
            }
        }
    }

    suspend fun cancelOrder(orderId: String, rejectionReason: String): ResponseStatus {
        val order = db.collection(Order.COLLECTION).document(orderId).get().await()
            .toObject(Order::class.java)

        order?.let {
            // Delete supporting image if exists
            it.supportingImageUrl?.let { url ->
                deleteFileFromUrlIfExists(url)
            }

            // Delete feedback image if exists
            it.feedbackImageUrl?.let { url ->
                deleteFileFromUrlIfExists(url)
            }

            return try {
                db.collection(Order.COLLECTION).document(orderId).set(
                    it.copy(
                        orderStatus = OrderStatus.CANCELLED,
                        statusUpdatedAt = Timestamp.now(),
                        rejectNote = rejectionReason,
                    )
                ).await()

                ResponseStatus.SUCCESS.apply {
                    updateMessage("Pesanan berhasil dibatalkan")
                }
            } catch (e: Exception) {
                Log.e("OrderRepo", "Error: ${e.message}", e)
                ResponseStatus.FAILED.apply {
                    updateMessage("Pesanan gagal dibatalkan")
                }
            }
        }
        return ResponseStatus.FAILED.apply {
            updateMessage("Pesanan gagal dibatalkan")
        }
    }

    suspend fun markAccepted(orderId: String): ResponseStatus {
        return try {
            val order = db.collection(Order.COLLECTION).document(orderId).get().await()
                .toObject(Order::class.java)
            order?.let {
                db.collection(Order.COLLECTION).document(orderId)
                    .set(
                        it.copy(
                            orderStatus = OrderStatus.ACCEPTED,
                            statusUpdatedAt = Timestamp.now()
                        )
                    ).await()
            }
            ResponseStatus.SUCCESS.apply {
                updateMessage("Pesanan berhasil diterima")
            }
        } catch (e: Exception) {
            Log.e("OrderRepo", "Error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Pesanan gagal diterima")
            }
        }
    }

    suspend fun markAsDoneDoctor(orderId: String, medicalReport: MedicalReport? = null): ResponseStatus {
        return try {
            val order = db.collection(Order.COLLECTION).document(orderId).get().await()
                .toObject(Order::class.java)
            order?.let { orderData ->
                // Update order status
                db.collection(Order.COLLECTION).document(orderId)
                    .set(
                        orderData.copy(
                            orderStatus = OrderStatus.DOCTOR_COMPLETE,
                            statusUpdatedAt = Timestamp.now()
                        )
                    ).await()

                // Save medical report if provided
                medicalReport?.let { report ->
                    val reportId = db.collection(MedicalReport.COLLECTION).document().id
                    val completeReport = report.copy(
                        id = reportId,
                        doctorId = auth.currentUser?.uid,
                        doctorName = auth.currentUser?.displayName,
                        patientId = orderData.emailPasien, // Use patient email as ID
                        orderId = orderId,
                        createdAt = Timestamp.now(),
                        updatedAt = Timestamp.now()
                    )

                    // Save to medical reports collection
                    db.collection(MedicalReport.COLLECTION).document(reportId)
                        .set(completeReport)
                        .await()

                    // Also add to patient's medical reports array
                    val patientQuery = db.collection(User.COLLECTION)
                        .whereEqualTo(User.EMAIL, orderData.emailPasien)
                        .get()
                        .await()

                    if (!patientQuery.isEmpty) {
                        val patientDoc = patientQuery.documents.first()
                        val currentReports = patientDoc.toObject(User::class.java)?.medicalReports?.toMutableList() ?: mutableListOf()
                        currentReports.add(completeReport)

                        patientDoc.reference.update(
                            mapOf(
                                User.SUBCOL_MEDICAL_REPORTS to currentReports,
                                User.UPDATED_AT to Timestamp.now()
                            )
                        ).await()
                    }
                }
            }
            ResponseStatus.SUCCESS.apply {
                updateMessage("Pesanan berhasil diselesaikan")
            }
        } catch (e: Exception) {
            Log.e("OrderRepo", "Error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Pesanan gagal diselesaikan")
            }
        }
    }

    suspend fun markAsDone(orderId: String): ResponseStatus {
        return try {
            val order = db.collection(Order.COLLECTION).document(orderId).get().await()
                .toObject(Order::class.java)
            order?.let {
                db.collection(Order.COLLECTION).document(orderId)
                    .set(
                        it.copy(
                            orderStatus = OrderStatus.COMPLETE,
                            statusUpdatedAt = Timestamp.now()
                        )
                    ).await()
            }
            ResponseStatus.SUCCESS.apply {
                updateMessage("Pesanan berhasil diselesaikan")
            }
        } catch (e: Exception) {
            Log.e("OrderRepo", "Error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Pesanan gagal diselesaikan")
            }
        }
    }

    suspend fun markAsArrived(orderId: String): ResponseStatus {
        return try {
            val order = db.collection(Order.COLLECTION).document(orderId).get().await()
                .toObject(Order::class.java)
            order?.let {
                db.collection(Order.COLLECTION).document(orderId)
                    .set(
                        it.copy(
                            orderStatus = OrderStatus.ARRIVED,
                            statusUpdatedAt = Timestamp.now()
                        )
                    ).await()
            }
            ResponseStatus.SUCCESS.apply {
                updateMessage("Kedatangan berhasil dikonfirmasi")
            }
        } catch (e: Exception) {
            Log.e("OrderRepo", "Error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Kedatangan gagal dikonfirmasi")
            }
        }
    }

    suspend fun saveDoctorLocation(orderId: String, addressResult: AddressResult): ResponseStatus {
        return try {
            // Update the doctor_location field in the existing order document
            db.collection(Order.COLLECTION).document(orderId)
                .update(
                    mapOf(
                        Order.DOCTOR_LOCATION_DATA to addressResult,
                        Order.UPDATED_AT to Timestamp.now()
                    )
                ).await()

            ResponseStatus.SUCCESS.apply {
                updateMessage("Lokasi dokter berhasil disimpan")
            }
        } catch (e: Exception) {
            Log.e("OrderRepo", "Error saving doctor location: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Gagal menyimpan lokasi dokter")
            }
        }
    }

    suspend fun saveToken(orderId: String, token: String): ResponseStatus {
        return try {
            val order = db.collection(Order.COLLECTION).document(orderId).get().await()
                .toObject(Order::class.java)
            order?.let {
                db.collection(Order.COLLECTION).document(orderId)
                    .set(it.copy(token = token)).await()
            }
            ResponseStatus.SUCCESS.apply {
                updateMessage("Pesanan berhasil diselesaikan")
            }
        } catch (e: Exception) {
            Log.e("OrderRepo", "Error: ${e.message}", e)
            ResponseStatus.FAILED.apply {
                updateMessage("Pesanan gagal diselesaikan")
            }
        }
    }

    private suspend fun fetchUserWithMedicalReports(email: String?): User? {
        if (email.isNullOrEmpty()) return null
        val result = db.collection(User.COLLECTION)
            .whereEqualTo("email", email)
            .get()
            .await()
        return result.documents.firstOrNull()?.toObject(User::class.java)
            ?.copy(id = result.first().id)
    }
}