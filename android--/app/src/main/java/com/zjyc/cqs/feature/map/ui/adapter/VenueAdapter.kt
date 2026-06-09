package com.zjyc.cqs.feature.map.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.zjyc.cqs.databinding.ItemVenueListBinding
import com.zjyc.cqs.domain.model.Venue

class VenueAdapter(
    private val onClick: (Venue) -> Unit
) : ListAdapter<Pair<Venue, Float>, VenueAdapter.VenueViewHolder>(DIFF) {

    inner class VenueViewHolder(private val binding: ItemVenueListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Pair<Venue, Float>) {
            val (venue, dist) = item
            binding.tvName.text = venue.name
            binding.tvDistance.text = if (dist == Float.MAX_VALUE) "—" else formatDist(dist)
            binding.tvTodayMatches.text = "今日 ${venue.todayMatchCount} 场"
            binding.root.setOnClickListener { onClick(venue) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VenueViewHolder(ItemVenueListBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VenueViewHolder, position: Int) =
        holder.bind(getItem(position))

    private fun formatDist(meters: Float) =
        if (meters < 1000) "${meters.toInt()} m" else "${"%.1f".format(meters / 1000)} km"

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Pair<Venue, Float>>() {
            override fun areItemsTheSame(a: Pair<Venue, Float>, b: Pair<Venue, Float>) = a.first.id == b.first.id
            override fun areContentsTheSame(a: Pair<Venue, Float>, b: Pair<Venue, Float>) = a == b
        }
    }
}
