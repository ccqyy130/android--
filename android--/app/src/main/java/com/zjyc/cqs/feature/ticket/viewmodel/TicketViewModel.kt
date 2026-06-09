package com.zjyc.cqs.feature.ticket.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder
import com.zjyc.cqs.core.network.Result
import com.zjyc.cqs.domain.model.Match
import com.zjyc.cqs.domain.model.Order
import com.zjyc.cqs.domain.model.TicketSeat
import com.zjyc.cqs.domain.repository.TicketRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TicketUiState(
    val currentStep: Int = 0,
    val selectedMatch: Match? = null,
    val seats: List<TicketSeat> = emptyList(),
    val selectedSeats: List<String> = emptyList(),
    val orderId: String? = null,
    val qrBitmap: Bitmap? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val remainingTickets: Int = 0
)

@HiltViewModel
class TicketViewModel @Inject constructor(
    private val ticketRepository: TicketRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TicketUiState())
    val uiState: StateFlow<TicketUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null

    fun loadSeats(matchId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = ticketRepository.getSeats(matchId)) {
                is Result.Success -> _uiState.update { it.copy(seats = result.data, isLoading = false) }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.exception.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun startPollingRemaining(matchId: String) {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            flow {
                while (true) {
                    val result = ticketRepository.getRemainingTickets(matchId)
                    if (result is Result.Success) emit(result.data)
                    delay(10_000)
                }
            }.collect { remaining ->
                _uiState.update { it.copy(remainingTickets = remaining) }
            }
        }
    }

    fun selectSeat(seatNo: String) {
        val current = _uiState.value.selectedSeats
        if (current.size < 4 && seatNo !in current) {
            _uiState.update { it.copy(selectedSeats = current + seatNo) }
        }
    }

    fun deselectSeat(seatNo: String) {
        _uiState.update { it.copy(selectedSeats = it.selectedSeats - seatNo) }
    }

    fun selectMatch(match: Match) {
        _uiState.update { it.copy(selectedMatch = match) }
    }

    fun submitOrder(payMethod: String) {
        val state = _uiState.value
        val match = state.selectedMatch ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = ticketRepository.createOrder(match.id, state.selectedSeats, payMethod)) {
                is Result.Success -> {
                    val order = result.data
                    val qr = BarcodeEncoder().encodeBitmap(order.id, BarcodeFormat.QR_CODE, 400, 400)
                    _uiState.update { it.copy(orderId = order.id, qrBitmap = qr, isLoading = false) }
                }
                is Result.Error -> _uiState.update { it.copy(isLoading = false, error = result.exception.message) }
                is Result.Loading -> Unit
            }
        }
    }

    fun nextStep() = _uiState.update { it.copy(currentStep = (it.currentStep + 1).coerceAtMost(3)) }
    fun prevStep() = _uiState.update { it.copy(currentStep = (it.currentStep - 1).coerceAtLeast(0)) }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}
