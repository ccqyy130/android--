package com.zjyc.cqs.feature.auth.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zjyc.cqs.core.network.Result
import com.zjyc.cqs.domain.usecase.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class NavTarget { MAIN }

data class LoginUiState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val navigateTo: NavTarget? = null
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val loginUseCase: LoginUseCase,
    private val loginWithPasswordUseCase: LoginWithPasswordUseCase,
    private val sendSmsCodeUseCase: SendSmsCodeUseCase,
    private val registerUseCase: RegisterUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _countdownSeconds = MutableStateFlow(0)
    val countdownSeconds: StateFlow<Int> = _countdownSeconds.asStateFlow()

    fun login(phone: String, code: String) = viewModelScope.launch {
        _uiState.value = LoginUiState(isLoading = true)
        when (val r = loginUseCase(phone, code)) {
            is Result.Success -> _uiState.value = LoginUiState(navigateTo = NavTarget.MAIN)
            is Result.Error -> _uiState.value = LoginUiState(error = r.exception.message)
            else -> {}
        }
    }

    fun loginWithPassword(account: String, password: String) = viewModelScope.launch {
        _uiState.value = LoginUiState(isLoading = true)
        when (val r = loginWithPasswordUseCase(account, password)) {
            is Result.Success -> _uiState.value = LoginUiState(navigateTo = NavTarget.MAIN)
            is Result.Error -> _uiState.value = LoginUiState(error = r.exception.message)
            else -> {}
        }
    }

    fun sendSmsCode(phone: String) = viewModelScope.launch {
        sendSmsCodeUseCase(phone)
        flow { repeat(60) { emit(60 - it); kotlinx.coroutines.delay(1000) } }
            .collect { _countdownSeconds.value = it }
        _countdownSeconds.value = 0
    }

    fun register(phone: String, code: String, password: String, role: String) = viewModelScope.launch {
        _uiState.value = LoginUiState(isLoading = true)
        when (val r = registerUseCase(phone, code, password, role)) {
            is Result.Success -> _uiState.value = LoginUiState(navigateTo = NavTarget.MAIN)
            is Result.Error -> _uiState.value = LoginUiState(error = r.exception.message)
            else -> {}
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
}
