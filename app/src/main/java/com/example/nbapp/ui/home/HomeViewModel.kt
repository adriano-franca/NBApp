package com.example.nbapp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.nbapp.data.NbaApiService
import com.example.nbapp.data.Team
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class SortOrder(val displayName: String) {
    NAME("Name"),
    CITY("City"),
    CONFERENCE("Conference")
}

data class HomeUiState(
    val teams: List<Team> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val sortOrder: SortOrder = SortOrder.NAME
)

class HomeViewModel(private val apiService: NbaApiService) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    private var originalTeams: List<Team> = emptyList()

    init {
        fetchTeams()
    }

    private fun fetchTeams() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                // MODIFICAÇÃO: Adicione o .filter { ... } aqui
                originalTeams = apiService.getTeams().filter { team ->
                    // A função isNullOrEmpty() checa por ambos: null e "" (string vazia)
                    !team.fullName.isNullOrEmpty() &&
                            !team.city.isNullOrEmpty() &&
                            !team.conference.isNullOrEmpty()
                }

                _uiState.update {
                    it.copy(isLoading = false, teams = sortTeams(originalTeams, it.sortOrder))
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun changeSortOrder(newSortOrder: SortOrder) {
        _uiState.update {
            it.copy(
                sortOrder = newSortOrder,
                teams = sortTeams(originalTeams, newSortOrder)
            )
        }
    }

    private fun sortTeams(teams: List<Team>, order: SortOrder): List<Team> {
        return when (order) {
            SortOrder.NAME -> teams.sortedBy { it.fullName }
            SortOrder.CITY -> teams.sortedBy { it.city }
            SortOrder.CONFERENCE -> teams.sortedBy { it.conference }
        }
    }
}