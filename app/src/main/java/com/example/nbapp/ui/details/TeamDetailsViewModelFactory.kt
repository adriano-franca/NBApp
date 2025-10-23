package com.example.nbapp.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.nbapp.data.NbaApiService

class TeamDetailsViewModelFactory(
    private val apiService: NbaApiService,
    private val teamId: Int,
    private val teamName: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TeamDetailsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TeamDetailsViewModel(apiService, teamId, teamName) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}