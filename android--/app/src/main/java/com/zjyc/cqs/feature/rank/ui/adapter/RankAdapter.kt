package com.zjyc.cqs.feature.rank.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.zjyc.cqs.databinding.ItemRankBinding
import com.zjyc.cqs.domain.model.RankItem

class RankAdapter : ListAdapter<RankItem, RankAdapter.RankViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<RankItem>() {
            override fun areItemsTheSame(old: RankItem, new: RankItem) = old.id == new.id
            override fun areContentsTheSame(old: RankItem, new: RankItem) = old == new
        }
    }

    inner class RankViewHolder(private val binding: ItemRankBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RankItem) {
            binding.tvRank.text = item.rank.toString()
            binding.tvName.text = item.name
            binding.tvSubtitle.text = item.subtitle
            binding.tvPoints.text = item.points.toString()
            binding.ivAvatar.load(item.logoUrl) { crossfade(true) }
            when {
                item.change > 0 -> {
                    binding.ivChange.setImageResource(android.R.drawable.arrow_up_float)
                    binding.tvChange.text = "+${item.change}"
                    binding.tvChange.setTextColor(0xFF4CAF50.toInt())
                }
                item.change < 0 -> {
                    binding.ivChange.setImageResource(android.R.drawable.arrow_down_float)
                    binding.tvChange.text = "${item.change}"
                    binding.tvChange.setTextColor(0xFFF44336.toInt())
                }
                else -> {
                    binding.ivChange.setImageDrawable(null)
                    binding.tvChange.text = "-"
                    binding.tvChange.setTextColor(0xFF9E9E9E.toInt())
                }
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        RankViewHolder(ItemRankBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: RankViewHolder, position: Int) = holder.bind(getItem(position))
}
