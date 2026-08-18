package vn.ictu.mobile.capstone

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class MarketProductDto(
    val id: Int,
    val remoteId: String,
    val name: String,
    val category: String,
    val price: Int,
    val rating: Double,
    val stock: Int
)

data class CreateOrderItemRequest(val productId: Int, val quantity: Int)
data class CreateOrderRequest(val clientOrderId: String, val items: List<CreateOrderItemRequest>)
data class OrderLineDto(
    val productId: Int,
    val name: String,
    val quantity: Int,
    val unitPrice: Int,
    val lineTotal: Int
)
data class MarketOrderDto(
    val id: String,
    val clientOrderId: String,
    val items: List<OrderLineDto>,
    val total: Int,
    val status: String
)

interface MarketApi {
    @GET("products")
    suspend fun getProducts(): List<MarketProductDto>

    @GET("products/{id}")
    suspend fun getProduct(@Path("id") id: Int): MarketProductDto

    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): MarketOrderDto
}

object MarketApiClient {
    val api: MarketApi by lazy {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .callTimeout(5, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8766/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MarketApi::class.java)
    }
}
