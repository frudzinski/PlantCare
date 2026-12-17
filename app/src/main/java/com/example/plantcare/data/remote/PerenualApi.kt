package com.example.plantcare.data.remote

import com.example.plantcare.data.remote.dto.SpeciesDetailsDto
import com.example.plantcare.data.remote.dto.SpeciesListResponseDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PerenualApi {

    @GET("species-list")
    suspend fun searchSpecies(
        @Query("q") query: String,
        @Query("page") page: Int = 1
    ): SpeciesListResponseDto

    @GET("species/details/{id}")
    suspend fun getSpeciesDetails(
        @Path("id") id: Int
    ): SpeciesDetailsDto

    companion object {
        const val BASE_URL = "https://perenual.com/api/v2/"
    }
}