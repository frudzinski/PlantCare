package com.example.plantcare.data.model

data class SpeciesPage(
    val items: List<SpeciesSummary>,
    val currentPage: Int,
    val lastPage: Int,
    val total: Int
) {
    val hasMore: Boolean
        get() = currentPage < lastPage
}