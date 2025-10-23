package com.example.nbapp.ui.players

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nbapp.data.Player
import com.example.nbapp.ui.AppBottomNavigation
import com.example.nbapp.ui.Screen

@Composable
fun PlayersScreen(
    navController: NavController,
    viewModel: PlayersViewModel
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = Modifier.navigationBarsPadding(),
        topBar = {
            TopAppBar(
                title = { Text("Players") },
                modifier = Modifier.statusBarsPadding()
            )
        },
        bottomBar = {
            AppBottomNavigation(navController = navController)
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            TextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.onSearchQueryChanged(it) },
                label = { Text("Search") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Text("First Name", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Last Name", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Team", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            Divider()

            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    uiState.isLoading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    uiState.error != null -> {
                        Text(
                            text = uiState.error!!,
                            modifier = Modifier.align(Alignment.Center).padding(16.dp)
                        )
                    }
                    else -> {
                        PlayerList(
                            players = uiState.players,
                            onClick = { player ->
                                val team = player.team
                                if (team != null) {
                                    val teamName = team.fullName ?: team.fullName ?: "Team Details"
                                    navController.navigate(
                                        Screen.TeamDetails.createRoute(team.id, teamName)
                                    )
                                } else {
                                    println("Erro: Jogador não tem time.")
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlayerList(players: List<Player>, onClick: (Player) -> Unit) {
    LazyColumn {
        items(players, key = { it.id }) { player ->
            PlayerRow(
                player = player,
                onClick = { onClick(player) }
            )
            Divider()
        }
    }
}

@Composable
fun PlayerRow(player: Player, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(player.firstName ?: "", modifier = Modifier.weight(1f))
        Text(player.lastName ?: "", modifier = Modifier.weight(1f))
        val teamName = player.team?.fullName ?: player.team?.fullName ?: "No Team"
        Text(teamName, modifier = Modifier.weight(1f))

        IconButton(onClick = onClick) {
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Details")
        }
    }
}