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
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.zjyc.cqs.databinding.FragmentTicketStep1Binding
import com.zjyc.cqs.databinding.ItemMatchBinding
import com.zjyc.cqs.domain.model.Match
import com.zjyc.cqs.domain.repository.MatchRepository
import com.zjyc.cqs.feature.ticket.viewmodel.TicketViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class Step1Fragment : Fragment() {

    private var _binding: FragmentTicketStep1Binding? = null
    private val binding get() = _binding!!
    private val viewModel: TicketViewModel by activityViewModels()

    @Inject lateinit var matchRepository: MatchRepository

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTicketStep1Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = MatchSelectAdapter { match ->
            viewModel.selectMatch(match)
            viewModel.loadSeats(match.id)
            viewModel.startPollingRemaining(match.id)
            viewModel.nextStep()
        }
        binding.rvMatches.layoutManager = LinearLayoutManager(requireContext())
        binding.rvMatches.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                matchRepository.getMatches().collect { adapter.submitData(it) }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

class MatchSelectAdapter(private val onClick: (Match) -> Unit) :
    PagingDataAdapter<Match, MatchSelectAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemMatchBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMatchBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val match = getItem(position) ?: return
        val dateFmt = java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault())
        holder.binding.tvHomeTeam.text = match.homeTeamName
        holder.binding.tvAwayTeam.text = match.awayTeamName
        holder.binding.tvGroup.text = match.groupName
        holder.binding.tvTime.text = dateFmt.format(java.util.Date(match.startTime))
        holder.binding.tvVenue.text = "📍 ${match.venueName}"
        holder.binding.chipStatus.text = when (match.status) {
            "finished" -> "已结束"
            "ongoing"  -> "进行中"
            else       -> "未开始"
        }
        // 只有未开始的场次可以买票
        if (match.status == "pending") {
            holder.binding.tvScore.text = "vs"
            holder.binding.root.setOnClickListener { onClick(match) }
            holder.binding.root.alpha = 1f
        } else {
            holder.binding.tvScore.text = if (match.status == "finished" || match.status == "ongoing")
                "${match.homeScore} - ${match.awayScore}" else "vs"
            holder.binding.root.setOnClickListener(null)
            holder.binding.root.alpha = 0.5f
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Match>() {
            override fun areItemsTheSame(a: Match, b: Match) = a.id == b.id
            override fun areContentsTheSame(a: Match, b: Match) = a == b
        }
    }
}
