package com.zjyc.cqs.feature.message.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.zjyc.cqs.domain.repository.NotificationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MessageViewModel @Inject constructor(
    private val repo: NotificationRepository
) : ViewModel() {

    val messages = repo.getNotifications().cachedIn(viewModelScope)

    val unreadCount = repo.unreadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun markAllRead() = viewModelScope.launch { repo.markAllRead() }

    fun deleteMessage(id: String) = viewModelScope.launch { repo.deleteNotification(id) }
}
