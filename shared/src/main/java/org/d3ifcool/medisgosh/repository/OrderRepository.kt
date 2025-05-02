package org.d3ifcool.medisgosh.repository

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.toObject
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.OrderDTO
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.util.AppHelper
import org.d3ifcool.medisgosh.util.ResponseStatus
import org.d3ifcool.medisgosh.util.MediaUtils
import org.d3ifcool.medisgosh.util.OrderStatus
import org.d3ifcool.medisgosh.util.PaymentStatus

class OrderRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val uid: String,
    private val storage: FirebaseStorage,
) {
    fun getOrdersFlow(isEmployee: Boolean): Flow<List<OrderDTO>> = callbackFlow {
        val emailField = if (isEmployee) Order.DOCTOR_EMAIL else Order.PATIENT_EMAIL
        val userEmail = auth.currentUser?.email

        if (userEmail.isNullOrEmpty()) {
            trySend(emptyList())
            close(IllegalStateException("User email is null or empty"))
            return@callbackFlow
        }

        val listenerRegistration = db.collection(Order.COLLECTION)
            .whereEqualTo(emailField, userEmail)
            .addSnapshotListener { snapshots, error ->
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
                            val orderStatus = OrderStatus.fromValue(data["order_status"] as? String?)
                            val paymentStatus = PaymentStatus.fromValue(data["payment_status"] as? String?)
                            val paymentMethod = data["payment_method"] as? String
                            val rating = (data["rating"] as? Long)?.toInt()
                            val supportingImageUrl = data["supportingImageUrl"] as? String

                            val clientEmail = data["email_pasien"] as? String
                            val doctorEmail = data["email_tenaga_medis"] as? String

                            suspend fun fetchUser(email: String?): User? {
                                if (email.isNullOrEmpty()) return null
                                val result = db.collection(User.COLLECTION)
                                    .whereEqualTo("email", email)
                                    .get()
                                    .await()
                                return result.documents.firstOrNull()?.toObject(User::class.java)
                                    ?.copy(id = result.first().id)
                            }

                            val client = fetchUser(clientEmail)
                            val doctor = fetchUser(doctorEmail)

                            OrderDTO(
                                id = id,
                                client = client,
                                doctor = doctor,
                                amount = amount,
                                appointmentTime = appointmentTime,
                                description = description,
                                orderStatus = orderStatus,
                                paymentStatus = paymentStatus,
                                paymentMethod = paymentMethod,
                                rating = rating,
                                supportingImageUrl = supportingImageUrl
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
            val rating = (orderData["rating"] as? Long)?.toInt()
            val supportingImageUrl = orderData["supportingImageUrl"] as? String
            val clientEmail = orderData["email_pasien"] as? String
            val doctorEmail = orderData["email_tenaga_medis"] as? String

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
                    val client = fetchUserByEmail(clientEmail)
                    val doctor = fetchUserByEmail(doctorEmail)
                    val orderDTO = OrderDTO(
                        id = id,
                        client = client,
                        doctor = doctor,
                        amount = amount,
                        appointmentTime = appointmentTime,
                        description = description,
                        orderStatus = orderStatus,
                        paymentStatus = paymentStatus,
                        paymentMethod = paymentMethod,
                        rating = rating,
                        supportingImageUrl = supportingImageUrl
                    )
                    trySend(orderDTO)
                } catch (e: Exception) {
                    close(e)
                }
            }
        }

        awaitClose { listener.remove() }
    }


    suspend fun submitOrder(order: Order, bitmap: Bitmap): ResponseStatus {
        val byteArr = MediaUtils.bitmapToByteArray(bitmap)
        return try {
            byteArr.let {
                val orderId = db.collection(Order.COLLECTION).document().id

                val storageRef =
                    storage.reference.child(
                        "${Order.COLLECTION}/$orderId/${Order.STORAGE_KELUHAN}/${AppHelper.getShortUUID()}.jpeg"
                    )

                storageRef.putBytes(it).await()
                val downloadUrl = storageRef.downloadUrl.await().toString()
                db.collection(Order.COLLECTION).document(orderId)
                    .set(
                        order.copy(
                            orderId = orderId,
                            supportingImageUrl = downloadUrl,
                            orderStatus = OrderStatus.UNPAID,
                            paymentStatus = PaymentStatus.PLACEHOLDER,
                            createdAt = Timestamp.now(),
                            updatedAt = Timestamp.now(),
                            rating = 0,
                            amount = 95000,
                        )
                    ).await()
                ResponseStatus.SUCCESS.apply {
                    updateMessage("Janji telah dibuat!")
                }
            }
        } catch (e: Exception) {
            Log.d("OrderRepo", "${e.message}")
            ResponseStatus.FAILED.apply {
                updateMessage("Unknown Error Occurred")
            }
        }
    }

    suspend fun cancelOrder(orderId: String): ResponseStatus {
        val order = db.collection(Order.COLLECTION).document(orderId).get().await()
            .toObject(Order::class.java)

        order?.let {
            it.supportingImageUrl?.let { url ->
                val filePath = MediaUtils.getFilePathFromUrl(url)
                    ?: return ResponseStatus.FAILED.apply {
                        updateMessage("Pesanan gagal dibatalkan")
                    }

                val storageRef = storage.reference.child(filePath)

                return try {
                    storageRef.delete().await()
                    db.collection(Order.COLLECTION).document(orderId).set(
                        it.copy(
                            orderStatus = OrderStatus.CANCELLED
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
        }
        return ResponseStatus.FAILED.apply {
            updateMessage("Pesanan gagal dibatalkan")
        }
    }

    suspend fun markAsDone(orderId: String): ResponseStatus {
        return try {
            val order = db.collection(Order.COLLECTION).document(orderId).get().await()
                .toObject(Order::class.java)
            order?.let {
                db.collection(Order.COLLECTION).document(orderId)
                    .set(it.copy(orderStatus = OrderStatus.COMPLETE)).await()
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
}