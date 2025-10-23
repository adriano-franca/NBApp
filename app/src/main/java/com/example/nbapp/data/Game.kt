package com.example.nbapp.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class GamesApiResponse(
    val data: List<Game>,
    val meta: MetaData? = null
)

@Serializable
data class Game(
    val id: Int,
    @SerialName("home_team")
    val homeTeam: Team,
    @SerialName("home_team_score")
    val homeTeamScore: Int,
    @SerialName("visitor_team")
    val visitorTeam: Team,
    @SerialName("visitor_team_score")
    val visitorTeamScore: Int
)

@Serializable
data class MetaData(
    @SerialName("next_page")
    val nextPage: Int? = null,
    @SerialName("total_pages")
    val totalPages: Int? = null
)