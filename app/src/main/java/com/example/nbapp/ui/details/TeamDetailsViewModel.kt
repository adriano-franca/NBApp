package com.example.nbapp.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nbapp.data.Game
import com.example.nbapp.data.NbaApiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TeamDetailsUiState(
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val games: List<Game> = emptyList(),
    val teamName: String = "",
    val canLoadMore: Boolean = true
)

class TeamDetailsViewModel(
    private val apiService: NbaApiService,
    private val teamId: Int,
    teamName: String
) : ViewModel() {

    private val _uiState = MutableStateFlow(TeamDetailsUiState(teamName = teamName))
    val uiState = _uiState.asStateFlow()

    private var currentPage = 1

    init {
        loadGames(isInitialLoad = true)
    }

    fun loadMoreGames() {
        if (_uiState.value.isLoading || _uiState.value.isLoadingMore) return

        loadGames(isInitialLoad = false)
    }

    private fun loadGames(isInitialLoad: Boolean) {
        viewModelScope.launch {
            if (isInitialLoad) {
                _uiState.update { it.copy(isLoading = true) }
            } else {
                _uiState.update { it.copy(isLoadingMore = true) }
            }

            try {
                val response = apiService.getGamesForTeam(teamId, currentPage)

                _uiState.update { currentState ->
                    currentState.copy(
                        isLoading = false,
                        isLoadingMore = false,
                        games = currentState.games + response.data,
                        canLoadMore = response.meta?.nextPage != null
                    )
                }

                if(response.meta?.nextPage != null) {
                    currentPage++
                }

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, isLoadingMore = false, error = e.message)
                }
            }
        }
    }
}