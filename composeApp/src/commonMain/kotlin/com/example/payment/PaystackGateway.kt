package com.example.payment

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlin.math.roundToLong

@Serializable
data class PaystackMetadata(
    val full_name: String,
    val phone: String,
    val bus_code: String,
    val route_name: String,
    val trip_count: Int
)

@Serializable
data class PaystackInitializeRequest(
    val email: String,
    val amount: Long,
    val currency: String = "ZAR",
    val channels: List<String> = listOf("card", "eft"),
    val callback_url: String = PaystackGateway.CALLBACK_URL,
    val reference: String,
    val metadata: PaystackMetadata
)

@Serializable
data class PaystackInitializeData(
    val authorization_url: String = "",
    val access_code: String = "",
    val reference: String = ""
)

@Serializable
data class PaystackInitializeResponse(
    val status: Boolean = false,
    val message: String = "",
    val data: PaystackInitializeData? = null
)

@Serializable
data class PaystackVerifyData(
    val status: String = "",
    val reference: String = "",
    val amount: Long = 0L,
    val currency: String = "ZAR",
    val channel: String? = null,
    val gateway_response: String? = null
)

@Serializable
data class PaystackVerifyResponse(
    val status: Boolean = false,
    val message: String = "",
    val data: PaystackVerifyData? = null
)

class PaystackGateway(private val secretKey: String) {

    private val client = HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                coerceInputValues = true
            })
        }
    }

    fun isConfigured(): Boolean {
        return secretKey.isNotEmpty() && secretKey != "MY_PAYSTACK_SECRET_KEY"
    }

    suspend fun initializeZarCheckout(
        email: String,
        fullName: String,
        phone: String,
        busCode: String,
        routeName: String,
        tripCount: Int,
        totalAmountZar: Double
    ): Result<PaystackInitializeData> {
        if (!isConfigured()) {
            return Result.failure(IllegalStateException("Paystack secret key is not configured."))
        }
        val amountInCents = (totalAmountZar * 100.0).roundToLong()
        val reference = "MLT-${com.example.util.getCurrentTimeMillis()}"
        val request = PaystackInitializeRequest(
            email = email.trim(),
            amount = amountInCents,
            reference = reference,
            metadata = PaystackMetadata(
                full_name = fullName,
                phone = phone,
                bus_code = busCode,
                route_name = routeName,
                trip_count = tripCount
            )
        )

        return try {
            val response: PaystackInitializeResponse = client.post("https://api.paystack.co/transaction/initialize") {
                header("Authorization", "Bearer $secretKey")
                contentType(ContentType.Application.Json)
                setBody(request)
            }.body()

            if (response.status && response.data != null) {
                Result.success(response.data)
            } else {
                Result.failure(IllegalStateException(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyZarPayment(
        reference: String,
        expectedAmountCents: Long
    ): Result<PaystackVerifyData> {
        if (!isConfigured()) return Result.failure(IllegalStateException("Not configured"))
        
        return try {
            val response: PaystackVerifyResponse = client.get("https://api.paystack.co/transaction/verify/$reference") {
                header("Authorization", "Bearer $secretKey")
            }.body()

            val data = response.data
            if (response.status && data != null && data.status == "success") {
                Result.success(data)
            } else {
                Result.failure(IllegalStateException(response.message))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val CALLBACK_URL = "https://malutibus.app/paystack-callback"
    }
}
