package com.zjyc.cqs.feature.rank.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyc.cqs.core.network.Result
import com.zjyc.cqs.domain.model.RankItem
import com.zjyc.cqs.domain.usecase.GetPlayerRankUseCase
import com.zjyc.cqs.domain.usecase.GetTeamRankUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RankUiState(
    val teamRanks: List<RankItem> = emptyList(),
    val playerRanks: List<RankItem> = emptyList(),
    val selectedProject: String? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class RankViewModel @Inject constructor(
    private val getTeamRankUseCase: GetTeamRankUseCase,
    private val getPlayerRankUseCase: GetPlayerRankUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RankUiState())
    val uiState: StateFlow<RankUiState> = _uiState.asStateFlow()

    init {
        startPolling()
    }

    private fun startPolling() = viewModelScope.launch {
        while (true) {
            refresh()
            delay(10_000)
        }
    }

    private suspend fun refresh() {
        _uiState.update { it.copy(isLoading = true) }
        val project = _uiState.value.selectedProject
        val teamRanks = when (val r = getTeamRankUseCase(project)) {
            is Result.Success -> r.data
            else -> _uiState.value.teamRanks
        }
        val playerRanks = when (val r = getPlayerRankUseCase(project)) {
            is Result.Success -> r.data
            else -> _uiState.value.playerRanks
        }
        _uiState.update { it.copy(teamRanks = teamRanks, playerRanks = playerRanks, isLoading = false) }
    }

    fun selectProject(project: String?) {
        _uiState.update { it.copy(selectedProject = project) }
        viewModelScope.launch { refresh() }
    }
}
