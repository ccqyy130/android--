package com.zjyc.cqs.feature.profile.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyc.cqs.core.database.AppDatabase
import com.zjyc.cqs.core.datastore.TokenDataStore
import com.zjyc.cqs.core.network.Result
import com.zjyc.cqs.domain.model.Order
import com.zjyc.cqs.domain.model.UserProfile
import com.zjyc.cqs.domain.repository.FavoriteRepository
import com.zjyc.cqs.domain.repository.ProfileRepository
import com.zjyc.cqs.domain.repository.TicketRepository
import com.zjyc.cqs.domain.usecase.GetProfileUseCase
import com.zjyc.cqs.domain.usecase.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

data class ProfileUiState(
    val profile: UserProfile? = null,
    val orders: List<Order> = emptyList(),
    val favorites: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val profileRepository: ProfileRepository,
    private val ticketRepository: TicketRepository,
    private val favoriteRepository: FavoriteRepository,
    private val tokenDataStore: TokenDataStore,
    private val appDatabase: AppDatabase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getProfileUseCase()) {
                is Result.Success -> {
                    val profile = result.data
                    val orders = ticketRepository.getOrders().first()
                    val favorites = favoriteRepository.getFavorites(profile.id).first()
                    _uiState.update {
                        it.copy(profile = profile, orders = orders, favorites = favorites, isLoading = false)
                    }
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.exception.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun updateProfile(nickname: String, unit: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = updateProfileUseCase(nickname, unit)) {
                is Result.Success -> _uiState.update { it.copy(profile = result.data, isLoading = false) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.exception.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun uploadAvatar(uri: Uri, context: Context) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: return@launch
            val requestBody = bytes.toRequestBody("image/*".toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("avatar", "avatar.jpg", requestBody)
            when (val result = profileRepository.uploadAvatar(part)) {
                is Result.Success -> {
                    _uiState.update { state ->
                        state.copy(
                            profile = state.profile?.copy(avatarUrl = result.data),
                            isLoading = false
                        )
                    }
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.exception.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                tokenDataStore.clearToken()
                appDatabase.clearAllTables()
            }
            onComplete()
        }
    }
}
