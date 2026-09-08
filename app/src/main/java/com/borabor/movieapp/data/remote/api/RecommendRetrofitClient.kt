package com.borabor.movieapp.data.remote.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RecommendRetrofitClient {

/*
 * Android Emulator uses 10.0.2.2 to access the host machine.
 * This points to your local FastAPI backend:
 * http://127.0.0.1:8000 on your Mac
 */
private const val BASE_URL = "http://10.0.2.2:8000/"

val api: RecommendApi by lazy {
    Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(RecommendApi::class.java)
}
}