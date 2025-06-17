package org.d3ifcool.medisgosh.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import org.d3ifcool.medisgosh.model.CompletedOrder
import org.d3ifcool.medisgosh.model.CompletedOrderDTO
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.util.OrderStatus

class ServiceRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val uid: String,
) {
    private var registration: ListenerRegistration? = null

    fun getDoctors(
        onDataUpdated: (List<User>?) -> Unit,
        onError: (Exception) -> Unit
    ) {
        registration = db.collection(User.COLLECTION)
            .whereNotEqualTo(User.SUBCOL_EMPLOYEE, null)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error)
                    return@addSnapshotListener
                }

                val users = snapshot?.documents?.map {
                    it.toObject(User::class.java)?.copy(id = it.id) ?: User()
                }

                onDataUpdated(users)
            }
    }

    suspend fun getDoctorById(id: String): User? {
        return try {
            val userDoc = db.collection(User.COLLECTION).document(id).get().await()
            val user = userDoc.toObject(User::class.java)?.copy(id = id)

            if (user?.role == User.EMPLOYEE_ROLE && user.email != null) {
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
                return user.copy(employeeData = updatedEmployee)
            }

            user
        } catch (e: Exception) {
            Log.e("Repo", "Error: ${e.message}", e)
            null
        }
    }

    suspend fun getReviews(doctorId: String? = null): List<CompletedOrderDTO> {
        return try {
            val user = doctorId?.let {
                db.collection(User.COLLECTION).document(it).get().await().toObject(User::class.java)
            }
            val email = user?.email ?: auth.currentUser?.email
            val reviewDocs = db.collection(Order.COLLECTION)
                .whereEqualTo(
                    Order.DOCTOR_EMAIL,
                    email
                )
                .whereEqualTo(Order.ORDER_STATUS, OrderStatus.COMPLETE)
                .whereGreaterThan(Order.FEEDBACK, "")
                .orderBy(Order.CREATED_AT, Query.Direction.DESCENDING).get().await()

            reviewDocs.map {
                val doc = it.toObject(Order::class.java).copy(orderId = it.id)
                val client = db.collection(User.COLLECTION)
                    .whereEqualTo(User.EMAIL, doc.emailPasien!!).get().await().first()
                    .toObject(User::class.java)
                val completeOrder = CompletedOrderDTO(
                    id = doc.orderId,
                    client = client,
                    feedback = doc.feedback,
                    rating = doc.rating?.toDouble(),
                    supportingImageUrl = doc.feedbackImageUrl,
                )
                Log.d("ServiceRepo", "data: $completeOrder")
                completeOrder
            }

        } catch (e: Exception) {
            Log.e("ServiceRepo", "Error: ${e.message}", e)
            emptyList()
        }
    }

    fun removeListener() {
        registration?.remove()
    }

}