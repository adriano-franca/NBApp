package com.example.nbapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerApiResponse(
    val data: List<Player>? = null
)

@Serializable
data class Player (
    val id: Int,
    @SerialName("first_name")
    val firstName: String?,
    @SerialName("last_name")
    val lastName: String?,
    val team: Team?
)