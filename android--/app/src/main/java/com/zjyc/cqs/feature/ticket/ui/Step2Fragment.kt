package com.zjyc.cqs.feature.ticket.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.zjyc.cqs.R
import com.zjyc.cqs.databinding.FragmentTicketStep2Binding
import com.zjyc.cqs.feature.ticket.viewmodel.TicketViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class Step2Fragment : Fragment() {

    private var _binding: FragmentTicketStep2Binding? = null
    private val binding get() = _binding!!
    private val viewModel: TicketViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTicketStep2Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnNext.setOnClickListener {
            if (viewModel.uiState.value.selectedSeats.isNotEmpty()) viewModel.nextStep()
        }
        binding.btnBack.setOnClickListener { viewModel.prevStep() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.tvRemaining.text = "剩余票数：${state.remainingTickets}"
                    binding.tvSelected.text = "已选：${state.selectedSeats.joinToString(", ")}"
                    renderSeats(state.seats.map { it.seatNo to (it.isSold || it.seatNo in state.selectedSeats) }
                        .map { Triple(it.first, it.second, it.first in state.selectedSeats) })
                }
            }
        }
    }

    private fun renderSeats(seats: List<Triple<String, Boolean, Boolean>>) {
        binding.gridSeats.removeAllViews()
        seats.forEach { (seatNo, isSold, isSelected) ->
            val tv = TextView(requireContext()).apply {
                text = seatNo
                setPadding(16, 16, 16, 16)
                setBackgroundColor(
                    when {
                        isSold && !isSelected -> ContextCompat.getColor(context, android.R.color.darker_gray)
                        isSelected -> ContextCompat.getColor(context, android.R.color.holo_blue_light)
                        else -> ContextCompat.getColor(context, android.R.color.holo_green_light)
                    }
                )
                setTextColor(ContextCompat.getColor(context, android.R.color.white))
                if (!isSold || isSelected) {
                    setOnClickListener {
                        if (isSelected) viewModel.deselectSeat(seatNo)
                        else viewModel.selectSeat(seatNo)
                    }
                }
            }
            val params = android.widget.GridLayout.LayoutParams().apply {
                setMargins(4, 4, 4, 4)
            }
            binding.gridSeats.addView(tv, params)
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
