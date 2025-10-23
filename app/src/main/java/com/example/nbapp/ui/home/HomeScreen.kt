package com.example.nbapp.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.nbapp.ui.AppBottomNavigation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.IconButton
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.example.nbapp.data.Team
import com.example.nbapp.ui.Screen

@Composable
fun HomeScreen(viewModel: HomeViewModel, navController: NavController) {
    val uiState by viewModel.uiState.collectAsState()
    var showSortDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.navigationBarsPadding(),
        topBar = {
            TopAppBar(
                title = { Text("Home") },
                modifier = Modifier.statusBarsPadding(),
                actions = {
                    Button(
                        onClick = { showSortDialog = true },
                        colors = ButtonDefaults.buttonColors(backgroundColor = MaterialTheme.colors.surface)
                    ) {
                        Text(uiState.sortOrder.displayName)
                    }
                }
            )
        },
        bottomBar = {
            AppBottomNavigation(navController = navController)
        }
    ) { paddingValues ->
        when {
            uiState.isLoading -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            uiState.error != null -> {
                Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Text("Error: ${uiState.error}")
                }
            }
            else -> {
                TeamList(
                    teams = uiState.teams,
                    onTeamClick = { team ->
                        val teamName = team.fullName ?: team.fullName ?: "Team Details"
                        navController.navigate(
                            Screen.TeamDetails.createRoute(team.id, teamName)
                        )
                    },
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }

        if (showSortDialog) {
            SortDialog(
                onDismiss = { showSortDialog = false },
                onSortSelected = { newSortOrder ->
                    viewModel.changeSortOrder(newSortOrder)
                    showSortDialog = false
                }
            )
        }
    }
}

@Composable
fun TeamList(
    teams: List<Team>,
    onTeamClick: (Team) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier.fillMaxSize()) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Name", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("City", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("Conference", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            }
            Divider()
        }

        items(teams, key = { it.id }) { team ->
            TeamRow(team = team, onClick = { onTeamClick(team) })
            Divider()
        }
    }
}

@Composable
fun TeamRow(team: Team, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(team.fullName ?: "", modifier = Modifier.weight(1f))
        Text(team.city ?: "", modifier = Modifier.weight(1f))
        Text(team.conference ?: "", modifier = Modifier.weight(1f))
        IconButton(onClick = onClick){
            Icon(Icons.Default.KeyboardArrowRight, contentDescription = "Details")
        }
    }
}

@Composable
fun SortDialog(onDismiss: () -> Unit, onSortSelected: (SortOrder) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Order by") },
        text = {
            Column {
                SortOrder.values().forEach { sortOrder ->
                    Text(
                        text = sortOrder.displayName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSortSelected(sortOrder) }
                            .padding(vertical = 12.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CANCEL")
            }
        }
    )
}