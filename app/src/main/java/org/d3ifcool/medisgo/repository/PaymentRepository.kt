package org.d3ifcool.medisgo.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await
import org.d3ifcool.medisgo.network.ApiService
import org.d3ifcool.medisgo.network.MidtransService
import org.d3ifcool.medisgo.network.SnapRequest
import org.d3ifcool.medisgo.network.SnapTokenResponse
import org.d3ifcool.medisgosh.model.BaseResponse
import org.d3ifcool.medisgosh.model.Order
import org.d3ifcool.medisgosh.model.User
import org.d3ifcool.medisgosh.util.ResponseStatus

class PaymentRepository(
    private val db: FirebaseFirestore,
    private val api: MidtransService,
) {

    suspend fun createTransaction(
        orderId: String,
        price: Int,
        customerEmail: String,
    ): BaseResponse<SnapTokenResponse> {
        return try {
            Log.d("PaymentRepository", "body: ${SnapRequest(orderId, price, customerEmail)}")
            val response = api.createTransaction(SnapRequest(orderId, price, customerEmail))
            Log.d("PaymentRepository", "response: $response")
            BaseResponse(
                status = if (response != null) ResponseStatus.SUCCESS else ResponseStatus.FAILED,
                data = response,
            )
        } catch (e: Exception) {
            Log.e("PaymentRepository", "Error: ${e.message}", e)
            BaseResponse(
                status = ResponseStatus.FAILED,
                data = null,
            )
        }
    }
}