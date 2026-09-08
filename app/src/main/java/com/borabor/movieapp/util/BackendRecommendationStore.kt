package com.borabor.movieapp.util

import com.borabor.movieapp.data.remote.dto.RecommendedMovieDTO

object BackendRecommendationStore {
    var recommendations: List<RecommendedMovieDTO> = emptyList()
}