package com.zjyc.cqs.feature.community.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.zjyc.cqs.databinding.ItemEventBinding
import com.zjyc.cqs.domain.model.FanEvent
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class EventAdapter(
    private val onClick: (FanEvent) -> Unit
) : PagingDataAdapter<FanEvent, EventAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val event = getItem(position) ?: return
        with(holder.binding) {
            ivCover.load(event.coverUrl) { crossfade(true) }
            tvTitle.text = event.title
            tvTime.text = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(event.startTime))
            tvLocation.text = event.location
            tvParticipants.text = "${event.participants}人参与"
            root.setOnClickListener { onClick(event) }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<FanEvent>() {
            override fun areItemsTheSame(a: FanEvent, b: FanEvent) = a.id == b.id
            override fun areContentsTheSame(a: FanEvent, b: FanEvent) = a == b
        }
    }
}
