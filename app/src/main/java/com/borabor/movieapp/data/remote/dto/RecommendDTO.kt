package com.borabor.movieapp.data.remote.dto

import com.google.gson.annotations.SerializedName
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class RecommendRequestDTO(
        @SerializedName("history_movie_ids")
        val historyMovieIds: List<Int>,

        @SerializedName("top_k")
        val topK: Int = 10
)

data class RecommendResponseDTO(
        @SerializedName("recommendations")
        val recommendations: List<RecommendedMovieDTO>
)

@Parcelize
data class RecommendedMovieDTO(
    @SerializedName("movie_id")
    val movieId: Int,

    @SerializedName("title")
    val title: String?,

    @SerializedName("genres")
    val genres: String?,

    @SerializedName("score")
    val score: Float
) : Parcelable