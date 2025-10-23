package com.example.nbapp.ui.details

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nbapp.data.Game
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@Composable
fun TeamDetailsScreen(
    navController: NavController,
    viewModel: TeamDetailsViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    Scaffold(
        modifier = Modifier.navigationBarsPadding(),
        topBar = {
            TopAppBar(
                title = { Text(uiState.teamName) },
                modifier = Modifier.statusBarsPadding(),
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { paddingValues ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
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
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item {
                            GameHeaderRow()
                            Divider()
                        }

                        items(uiState.games, key = { it.id }) { game ->
                            GameRow(game = game)
                            Divider()
                        }

                        if (uiState.isLoadingMore) {
                            item {
                                Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo }
            .distinctUntilChanged()
            .filter {
                val lastVisibleItemIndex = it.visibleItemsInfo.lastOrNull()?.index ?: 0
                lastVisibleItemIndex >= uiState.games.size - 5 && !uiState.isLoadingMore && uiState.canLoadMore
            }
            .collect {
                viewModel.loadMoreGames()
            }
    }
}

@Composable
fun GameHeaderRow() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Home Name", fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
        Text("Score", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text("Visitor Name", fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
        Text("Score", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
    }
}

@Composable
fun GameRow(game: Game) {
    val homeName = game.homeTeam.fullName ?: game.homeTeam.fullName ?: "Team"
    val visitorName = game.visitorTeam.fullName ?: game.visitorTeam.fullName ?: "Team"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(homeName, modifier = Modifier.weight(2f))
        Text(game.homeTeamScore.toString(), modifier = Modifier.weight(1f))
        Text(visitorName, modifier = Modifier.weight(2f))
        Text(game.visitorTeamScore.toString(), modifier = Modifier.weight(1f))
    }
}