package com.example.payment

import android.net.Uri
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit
import kotlin.math.roundToLong

data class PaystackMetadata(
    val full_name: String,
    val phone: String,
    val bus_code: String,
    val route_name: String,
    val trip_count: Int
)

data class PaystackInitializeRequest(
    val email: String,
    val amount: Long,
    val currency: String = "ZAR",
    val channels: List<String> = listOf("card", "eft"),
    val callback_url: String = PaystackGateway.CALLBACK_URL,
    val reference: String,
    val metadata: PaystackMetadata
)

data class PaystackInitializeData(
    val authorization_url: String = "",
    val access_code: String = "",
    val reference: String = ""
)

data class PaystackInitializeResponse(
    val status: Boolean = false,
    val message: String = "",
    val data: PaystackInitializeData? = null
)

data class PaystackVerifyData(
    val status: String = "",
    val reference: String = "",
    val amount: Long = 0L,
    val currency: String = "ZAR",
    val channel: String? = null,
    val gateway_response: String? = null
)

data class PaystackVerifyResponse(
    val status: Boolean = false,
    val message: String = "",
    val data: PaystackVerifyData? = null
)

private interface PaystackApi {
    @POST("transaction/initialize")
    suspend fun initializeTransaction(
        @Header("Authorization") authHeader: String,
        @Body request: PaystackInitializeRequest
    ): PaystackInitializeResponse

    @GET("transaction/verify/{reference}")
    suspend fun verifyTransaction(
        @Header("Authorization") authHeader: String,
        @Path("reference") reference: String
    ): PaystackVerifyResponse
}

class PaystackGateway {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    private val api: PaystackApi = Retrofit.Builder()
        .baseUrl("https://api.paystack.co/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(PaystackApi::class.java)

    fun isConfigured(): Boolean {
        val key = BuildConfig.PAYSTACK_SECRET_KEY.trim()
        return key.isNotEmpty() && key != PLACEHOLDER_KEY
    }

    suspend fun initializeZarCheckout(
        email: String,
        fullName: String,
        phone: String,
        busCode: String,
        routeName: String,
        tripCount: Int,
        totalAmountZar: Double
    ): Result<PaystackInitializeData> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException(
                    "Paystack secret key is not configured. Add PAYSTACK_SECRET_KEY in the AI Studio Secrets panel."
                )
            )
        }
        val amountInCents = (totalAmountZar * 100.0).roundToLong()
        if (amountInCents <= 0L) {
            return@withContext Result.failure(IllegalArgumentException("Invalid ZAR payment amount."))
        }
        val reference = "MLT-${System.currentTimeMillis()}-${(1000..9999).random()}"
        val request = PaystackInitializeRequest(
            email = email.trim(),
            amount = amountInCents,
            currency = "ZAR",
            channels = listOf("card", "eft"),
            callback_url = CALLBACK_URL,
            reference = reference,
            metadata = PaystackMetadata(
                full_name = fullName.trim().take(80),
                phone = phone.trim().take(24),
                bus_code = busCode.take(24),
                route_name = routeName.take(80),
                trip_count = tripCount
            )
        )
        return@withContext try {
            val response = api.initializeTransaction(
                authHeader = "Bearer ${BuildConfig.PAYSTACK_SECRET_KEY.trim()}",
                request = request
            )
            val data = response.data
            if (response.status && data != null && isTrustedPaystackUrl(data.authorization_url)) {
                Result.success(data)
            } else {
                Result.failure(
                    IllegalStateException(
                        response.message.ifBlank { "Unable to start Paystack ZAR checkout." }
                    )
                )
            }
        } catch (e: HttpException) {
            Result.failure(IllegalStateException("Paystack error (${e.code()}): check PAYSTACK_SECRET_KEY and ZAR merchant settings."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyZarPayment(
        reference: String,
        expectedAmountCents: Long
    ): Result<PaystackVerifyData> = withContext(Dispatchers.IO) {
        if (!isConfigured()) {
            return@withContext Result.failure(
                IllegalStateException("Paystack secret key is not configured.")
            )
        }
        return@withContext try {
            val response = api.verifyTransaction(
                authHeader = "Bearer ${BuildConfig.PAYSTACK_SECRET_KEY.trim()}",
                reference = reference
            )
            val data = response.data
            when {
                !response.status || data == null -> {
                    Result.failure(IllegalStateException(response.message.ifBlank { "Could not verify payment." }))
                }
                !data.status.equals("success", ignoreCase = true) -> {
                    val reason = data.gateway_response?.takeIf { it.isNotBlank() } ?: "Payment status: ${data.status}"
                    Result.failure(IllegalStateException(reason))
                }
                !data.currency.equals("ZAR", ignoreCase = true) -> {
                    Result.failure(IllegalStateException("Unexpected currency ${data.currency}; expected ZAR."))
                }
                data.amount < expectedAmountCents -> {
                    Result.failure(IllegalStateException("Verified ZAR amount was less than expected."))
                }
                else -> Result.success(data)
            }
        } catch (e: HttpException) {
            Result.failure(IllegalStateException("Paystack verification error (${e.code()})."))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        const val CALLBACK_URL = "https://malutibus.app/paystack-callback"
        private const val PLACEHOLDER_KEY = "MY_PAYSTACK_SECRET_KEY"

        fun isTrustedPaystackUrl(url: String): Boolean {
            val uri = try {
                Uri.parse(url)
            } catch (_: Exception) {
                return false
            }
            val scheme = uri.scheme?.lowercase() ?: return false
            val host = uri.host?.lowercase() ?: return false
            if (scheme != "https") return false
            return host == "paystack.co" ||
                host.endsWith(".paystack.co") ||
                host == "paystack.com" ||
                host.endsWith(".paystack.com") ||
                host == "paystack.shop" ||
                host.endsWith(".paystack.shop")
        }
    }
}
