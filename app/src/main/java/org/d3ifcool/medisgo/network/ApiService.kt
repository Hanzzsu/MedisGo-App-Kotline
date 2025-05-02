package org.d3ifcool.medisgo.network

import com.google.firebase.firestore.PropertyName
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

@JsonClass(generateAdapter = true)
data class SnapRequest(
    val orderId: String,
    val price: Int,
    val customerEmail: String,
)

@JsonClass(generateAdapter = true)
data class SnapTokenResponse(
    val token: String
)

interface MidtransService {
    @POST("/api/tokenizer")
    suspend fun createTransaction(@Body request: SnapRequest): SnapTokenResponse?
}

object ApiService {
    private const val BASE_URL = "https://medisgo.vercel.app"

    private val moshi: Moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: MidtransService = retrofit.create(MidtransService::class.java)
}