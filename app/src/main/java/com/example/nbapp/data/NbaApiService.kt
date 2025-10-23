package com.example.nbapp.data

import com.example.nbapp.data.ApiResponse
import com.example.nbapp.data.Team
import io.ktor.client.request.parameter
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.okhttp.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

class NbaApiService(private val apiKey: String) {

    private val httpClient = HttpClient(OkHttp) {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
            })
        }

        defaultRequest {
            header("Authorization", apiKey)
        }
    }

    suspend fun getTeams(): List<Team> {
        val response = httpClient.get("https://api.balldontlie.io/v1/teams")
        return response.body<ApiResponse>().data
    }
    suspend fun searchPlayers(query: String): List<Player> {
        val response = httpClient.get("https://api.balldontlie.io/v1/players") {
            parameter("search", query)
        }
        return response.body<PlayerApiResponse>().data ?: emptyList()
    }

    suspend fun getGamesForTeam(teamId: Int, page: Int): GamesApiResponse {
        val response = httpClient.get("https://api.balldontlie.io/v1/games") {
            parameter("team_ids[]", teamId)
            parameter("page", page)
            parameter("per_page", 25)
        }
        return response.body<GamesApiResponse>()
    }
}