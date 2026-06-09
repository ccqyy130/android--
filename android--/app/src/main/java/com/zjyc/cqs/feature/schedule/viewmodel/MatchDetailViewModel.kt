package com.zjyc.cqs.feature.schedule.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.zjyc.cqs.core.network.Result
import com.zjyc.cqs.domain.model.Match
import com.zjyc.cqs.domain.repository.FavoriteRepository
import com.zjyc.cqs.domain.usecase.GetMatchUseCase
import com.zjyc.cqs.domain.usecase.ToggleFavoriteUseCase
import com.zjyc.cqs.feature.worker.MatchReminderWorker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

data class MatchDetailUiState(
    val match: Match? = null,
    val isFavorite: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MatchDetailViewModel @Inject constructor(
    private val getMatchUseCase: GetMatchUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val favoriteRepository: FavoriteRepository,
    private val workManager: WorkManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchDetailUiState())
    val uiState: StateFlow<MatchDetailUiState> = _uiState.asStateFlow()

    fun loadMatch(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            when (val r = getMatchUseCase(id)) {
                is Result.Success -> _uiState.update { it.copy(match = r.data, isLoading = false) }
                is Result.Error   -> _uiState.update { it.copy(error = r.exception.message, isLoading = false) }
                else -> {}
            }
        }
        viewModelScope.launch {
            favoriteRepository.isFavorite(id, "me").collect { fav ->
                _uiState.update { it.copy(isFavorite = fav) }
            }
        }
    }

    /** 本地模式：每30秒从Room刷新比分（无WebSocket）*/
    fun startScorePolling(matchId: String) {
        viewModelScope.launch {
            while (true) {
                delay(30_000)
                if (getMatchUseCase(matchId) is Result.Success) {
                    val r = getMatchUseCase(matchId) as Result.Success
                    _uiState.update { it.copy(match = r.data) }
                }
            }
        }
    }

    fun toggleFavorite(matchId: String, userId: String) = viewModelScope.launch {
        toggleFavoriteUseCase(matchId, userId)
        val match = _uiState.value.match ?: return@launch
        if (!_uiState.value.isFavorite) {
            val delayMs = match.startTime - 30 * 60 * 1000L - System.currentTimeMillis()
            if (delayMs > 0) {
                val request = OneTimeWorkRequestBuilder<MatchReminderWorker>()
                    .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                    .addTag("reminder_$matchId")
                    .setInputData(workDataOf(
                        "matchId" to matchId,
                        "matchTitle" to "${match.homeTeamName} vs ${match.awayTeamName}",
                        "startTimeMillis" to match.startTime
                    ))
                    .build()
                workManager.enqueueUniqueWork("reminder_$matchId", ExistingWorkPolicy.REPLACE, request)
            }
        } else {
            workManager.cancelAllWorkByTag("reminder_$matchId")
        }
    }
}

