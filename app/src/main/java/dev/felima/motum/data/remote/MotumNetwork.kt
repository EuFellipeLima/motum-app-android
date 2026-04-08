package dev.felima.motum.data.remote

import com.squareup.moshi.Moshi
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

object MotumNetwork {
    private const val BASE_URL = "https://raw.githubusercontent.com/"

    private val moshi = Moshi.Builder().build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val api: MotumApiService by lazy {
        retrofit.create(MotumApiService::class.java)
    }
}