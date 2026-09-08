package com.borabor.movieapp.data.remote.api

import com.borabor.movieapp.data.remote.dto.RecommendRequestDTO
import com.borabor.movieapp.data.remote.dto.RecommendResponseDTO
import retrofit2.http.Body
import retrofit2.http.POST

interface RecommendApi {

    @POST("recommend")
    suspend fun getRecommendations(
        @Body request: RecommendRequestDTO
    ): RecommendResponseDTO
}