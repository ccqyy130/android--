package com.zjyc.cqs.feature.ticket.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.zjyc.cqs.databinding.FragmentTicketStep3Binding
import com.zjyc.cqs.feature.ticket.viewmodel.TicketViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class Step3Fragment : Fragment() {

    private var _binding: FragmentTicketStep3Binding? = null
    private val binding get() = _binding!!
    private val viewModel: TicketViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTicketStep3Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { viewModel.prevStep() }
        binding.btnPay.setOnClickListener {
            val method = when (binding.rgPayMethod.checkedRadioButtonId) {
                binding.rbAlipay.id -> "alipay"
                binding.rbWechat.id -> "wechat"
                else -> "alipay"
            }
            viewModel.submitOrder(method)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val match = state.selectedMatch
                    if (match != null) {
                        binding.tvMatchInfo.text = "${match.homeTeamName} vs ${match.awayTeamName}"
                        binding.tvVenue.text = match.venueName
                        binding.tvTime.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
                            .format(Date(match.startTime))
                    }
                    binding.tvSeats.text = "座位：${state.selectedSeats.joinToString(", ")}"
                    // 计算总价：根据已选座位在 seats 中查找对应价格
                    val total = state.selectedSeats.sumOf { seatNo ->
                        state.seats.find { it.seatNo == seatNo }?.price ?: 0.0
                    }
                    binding.tvTotalPrice.text = "合计：¥%.0f".format(total)
                    binding.btnPay.isEnabled = !state.isLoading
                    if (state.orderId != null) viewModel.nextStep()
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
