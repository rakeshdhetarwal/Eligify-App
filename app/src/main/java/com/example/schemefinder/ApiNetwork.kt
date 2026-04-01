package com.example.schemefinder

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// 1. Data Box (Internet se jo data aayega wo isme save hoga)
data class TestScheme(
    val id: Int,
    val title: String,
    val body: String
)

// 2. The Waiter (Ye interface batata hai ki kya data lana hai)
interface ApiService {
    @GET("posts") // Ye ek free testing link hai
    suspend fun getTestSchemes(): List<TestScheme>
}

// 3. The Connection (Tumhara main Retrofit Engine)
object RetrofitClient {
    // Ye free testing website hai taaki app crash na ho
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create()) // Data ko convert karne ke liye
            .build()
            .create(ApiService::class.java)
    }
}