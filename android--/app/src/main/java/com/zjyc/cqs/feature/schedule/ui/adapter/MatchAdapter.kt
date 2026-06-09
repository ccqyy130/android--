package com.zjyc.cqs.feature.schedule.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.zjyc.cqs.R
import com.zjyc.cqs.databinding.ItemMatchBinding
import com.zjyc.cqs.domain.model.Match
import java.text.SimpleDateFormat
import java.util.*

class MatchAdapter(
    private val onClick: (Match) -> Unit
) : PagingDataAdapter<Match, MatchAdapter.MatchViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Match>() {
            override fun areItemsTheSame(a: Match, b: Match) = a.id == b.id
            override fun areContentsTheSame(a: Match, b: Match) = a == b
        }
        private val dateFmt = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    }

    inner class MatchViewHolder(private val binding: ItemMatchBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(match: Match) = with(binding) {
            ivHomeTeam.load(match.homeTeamLogo) { crossfade(true); placeholder(R.drawable.ic_launcher_background) }
            ivAwayTeam.load(match.awayTeamLogo) { crossfade(true); placeholder(R.drawable.ic_launcher_background) }
            tvHomeTeam.text = match.homeTeamName
            tvAwayTeam.text = match.awayTeamName
            tvGroup.text = match.groupName
            tvVenue.text = "📍 ${match.venueName}"

            when (match.status) {
                "finished" -> {
                    tvScore.text = "${match.homeScore} - ${match.awayScore}"
                    chipStatus.text = "已结束"
                    chipStatus.setChipBackgroundColorResource(android.R.color.darker_gray)
                    tvTime.text = dateFmt.format(Date(match.startTime))
                }
                "ongoing" -> {
                    tvScore.text = "${match.homeScore} - ${match.awayScore}"
                    chipStatus.text = "进行中"
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_green_dark)
                    tvTime.text = "进行中"
                }
                else -> {
                    tvScore.text = "vs"
                    chipStatus.text = "未开始"
                    chipStatus.setChipBackgroundColorResource(android.R.color.holo_blue_dark)
                    tvTime.text = dateFmt.format(Date(match.startTime))
                }
            }
            root.setOnClickListener { onClick(match) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        MatchViewHolder(ItemMatchBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: MatchViewHolder, position: Int) {
        getItem(position)?.let { holder.bind(it) }
    }
}
