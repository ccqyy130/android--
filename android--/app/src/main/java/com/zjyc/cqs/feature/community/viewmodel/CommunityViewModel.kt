package com.zjyc.cqs.feature.community.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.zjyc.cqs.domain.model.FanEvent
import com.zjyc.cqs.domain.model.Post
import com.zjyc.cqs.domain.model.Prediction
import com.zjyc.cqs.domain.repository.CommunityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val repo: CommunityRepository
) : ViewModel() {

    val posts: Flow<PagingData<Post>> = repo.getPosts().cachedIn(viewModelScope)
    val events: Flow<PagingData<FanEvent>> = repo.getFanEvents().cachedIn(viewModelScope)

    private val _predictions = MutableStateFlow<List<Prediction>>(emptyList())
    val predictions: StateFlow<List<Prediction>> = _predictions.asStateFlow()

    init {
        viewModelScope.launch {
            repo.getPredictions().collect { _predictions.value = it }
        }
    }

    fun createPost(title: String, content: String, images: String) {
        viewModelScope.launch { repo.createPost(title, content, images) }
    }

    fun submitPrediction(matchId: String, homeScore: Int, awayScore: Int) {
        viewModelScope.launch { repo.submitPrediction(matchId, homeScore, awayScore) }
    }

    fun joinEvent(eventId: String) {
        viewModelScope.launch { repo.joinEvent(eventId) }
    }

    fun likePost(id: String) {
        viewModelScope.launch { repo.likePost(id) }
    }
}
