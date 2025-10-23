package com.example.nbapp.ui.players

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nbapp.data.NbaApiService
import com.example.nbapp.data.Player
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

data class PlayersUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val players: List<Player> = emptyList(),
    val searchQuery: String = ""
)

class PlayersViewModel(private val apiService: NbaApiService) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayersUiState())
    val uiState = _uiState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")

    init {
        viewModelScope.launch {
            _searchQuery
                .debounce(800)
                .collect { query ->
                    if (query.length < 3) {
                        _uiState.update { it.copy(players = emptyList(), isLoading = false) }
                    } else {
                        performSearch(query.lowercase())
                    }
                }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        _searchQuery.value = query
    }

    private fun performSearch(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val players = apiService.searchPlayers(query.lowercase()).filter {
                    !it.firstName.isNullOrEmpty() &&
                            !it.lastName.isNullOrEmpty() &&
                            it.team != null &&
                            !it.team.fullName.isNullOrEmpty()
                }
                _uiState.update { it.copy(isLoading = false, players = players) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }
}