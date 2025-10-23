package com.example.nbapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse(
    val data: List<Team>
)

@Serializable
data class Team(
    val id: Int,
    @SerialName("full_name")
    val fullName: String?,
    val city: String?,
    val conference: String?
)