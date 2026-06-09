package com.zjyc.cqs.feature.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyc.cqs.domain.model.Announcement
import com.zjyc.cqs.domain.model.Banner
import com.zjyc.cqs.domain.usecase.GetHomeDataUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val banners: List<Banner> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getHomeDataUseCase: GetHomeDataUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                getHomeDataUseCase.getBanners(),
                getHomeDataUseCase.getAnnouncements()
            ) { banners, announcements ->
                banners to announcements
            }.collect { (banners, announcements) ->
                _uiState.update { it.copy(banners = banners, announcements = announcements) }
            }
        }
    }

    private fun loadData() = Unit // no-op, replaced by Flow in init
}
