package com.zjyc.cqs.feature.schedule.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.zjyc.cqs.domain.model.Match
import com.zjyc.cqs.domain.repository.MatchRepository
import com.zjyc.cqs.domain.usecase.GetMatchesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class ScheduleUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isOffline: Boolean = false
)

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val getMatchesUseCase: GetMatchesUseCase,
    private val matchRepository: MatchRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    val searchQuery = MutableStateFlow("")
    val selectedDate = MutableStateFlow<String?>(null)
    val selectedProject = MutableStateFlow<String?>(null)
    val selectedGroup = MutableStateFlow<String?>(null)

    // 用 observeMatches() Flow 触发刷新，确保数据库写入后能更新
    val pagingData: Flow<PagingData<Match>> = combine(
        searchQuery.debounce(300),
        selectedDate,
        selectedProject,
        selectedGroup,
        matchRepository.observeMatches().map { it.size } // 数据库有变化时重新触发
    ) { q, date, project, group, _ ->
        getMatchesUseCase(
            date = date,
            project = project,
            group = group,
            q = q.takeIf { it.isNotBlank() }
        )
    }
        .flatMapLatest { it }
        .cachedIn(viewModelScope)

    fun setOffline(offline: Boolean) {
        _uiState.value = _uiState.value.copy(isOffline = offline)
    }
}
