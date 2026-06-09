package com.zjyc.cqs.feature.message.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.zjyc.cqs.databinding.ItemMessageBinding
import com.zjyc.cqs.domain.model.Notification
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MessageAdapter : PagingDataAdapter<Notification, MessageAdapter.MessageViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<Notification>() {
            override fun areItemsTheSame(a: Notification, b: Notification) = a.id == b.id
            override fun areContentsTheSame(a: Notification, b: Notification) = a == b
        }
        private val DATE_FMT = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    }

    inner class MessageViewHolder(private val binding: ItemMessageBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Notification) {
            binding.tvTitle.text = item.title
            binding.tvContent.text = item.content
            binding.tvTime.text = DATE_FMT.format(Date(item.createdAt))
            binding.viewUnread.visibility = if (item.isRead) android.view.View.INVISIBLE else android.view.View.VISIBLE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        MessageViewHolder(ItemMessageBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: MessageViewHolder, position: Int) {
        holder.bind(getItem(position) ?: return)
    }
}
