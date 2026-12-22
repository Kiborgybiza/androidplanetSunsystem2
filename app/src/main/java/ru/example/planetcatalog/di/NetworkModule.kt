package ru.example.planetcatalog.di

import android.util.Log
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import ru.example.planetcatalog.data.network.MiriadeApi
import ru.example.planetcatalog.data.network.SolarSystemApi

object NetworkModule {

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d("SolarSystemHTTP", message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val request = chain.request().newBuilder()
                .header("Accept", "application/json")
                .header("User-Agent", "SolarSystemCatalog/10.0 (Android educational app)")
                .build()
            chain.proceed(request)
        }
        .addInterceptor(loggingInterceptor)
        .protocols(listOf(Protocol.HTTP_1_1))
        .retryOnConnectionFailure(true)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()

    val miriadeApi: MiriadeApi = Retrofit.Builder()
        .baseUrl("https://ssp.imcce.fr/webservices/miriade/api/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(MiriadeApi::class.java)

    val solarSystemApi: SolarSystemApi = Retrofit.Builder()
        .baseUrl("https://cdn.jsdelivr.net/")
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(SolarSystemApi::class.java)
}
