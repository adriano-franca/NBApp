package com.example.nbapp.ui

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Players : Screen("players")

    object TeamDetails : Screen("team_details/{teamId}/{teamName}") {
        fun createRoute(teamId: Int, teamName: String): String {
            return "team_details/$teamId/$teamName"
        }
    }
}