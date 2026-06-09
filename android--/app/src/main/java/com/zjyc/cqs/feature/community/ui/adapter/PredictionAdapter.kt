package com.zjyc.cqs.feature.community.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.zjyc.cqs.databinding.ItemPredictionBinding
import com.zjyc.cqs.domain.model.Match
import com.zjyc.cqs.domain.model.Prediction

class PredictionAdapter(
    private val onSubmit: (matchId: String, home: Int, away: Int) -> Unit
) : ListAdapter<Match, PredictionAdapter.VH>(DIFF) {

    // Track submitted predictions by matchId
    private val submitted = mutableSetOf<String>()
    fun markSubmitted(matchId: String) { submitted.add(matchId); notifyDataSetChanged() }

    inner class VH(val binding: ItemPredictionBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPredictionBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val match = getItem(position)
        with(holder.binding) {
            ivHomeLogo.load(match.homeTeamLogo) { crossfade(true) }
            ivAwayLogo.load(match.awayTeamLogo) { crossfade(true) }
            tvHomeName.text = match.homeTeamName
            tvAwayName.text = match.awayTeamName
            val done = match.id in submitted
            etHomeScore.isEnabled = !done
            etAwayScore.isEnabled = !done
            btnSubmit.isEnabled = !done
            btnSubmit.setOnClickListener {
                val h = etHomeScore.text.toString().toIntOrNull() ?: return@setOnClickListener
                val a = etAwayScore.text.toString().toIntOrNull() ?: return@setOnClickListener
                onSubmit(match.id, h, a)
                markSubmitted(match.id)
            }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Match>() {
            override fun areItemsTheSame(a: Match, b: Match) = a.id == b.id
            override fun areContentsTheSame(a: Match, b: Match) = a == b
        }
    }
}
