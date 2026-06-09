package com.zjyc.cqs.feature.home.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.zjyc.cqs.databinding.ItemBannerBinding
import com.zjyc.cqs.databinding.ItemAnnouncementBinding
import com.zjyc.cqs.domain.model.Banner
import com.zjyc.cqs.domain.model.Announcement

class BannerAdapter : ListAdapter<Banner, BannerAdapter.BannerViewHolder>(DIFF) {
    inner class BannerViewHolder(val binding: ItemBannerBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        BannerViewHolder(ItemBannerBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: BannerViewHolder, position: Int) {
        holder.binding.ivBanner.load(getItem(position).imageUrl) { crossfade(true) }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Banner>() {
            override fun areItemsTheSame(a: Banner, b: Banner) = a.id == b.id
            override fun areContentsTheSame(a: Banner, b: Banner) = a == b
        }
    }
}

class AnnouncementAdapter : ListAdapter<Announcement, AnnouncementAdapter.ViewHolder>(DIFF) {
    inner class ViewHolder(val binding: ItemAnnouncementBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        ViewHolder(ItemAnnouncementBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.binding.tvTitle.text = item.title
        holder.binding.tvTime.text = java.text.SimpleDateFormat("MM-dd", java.util.Locale.getDefault()).format(java.util.Date(item.createdAt))
        holder.binding.root.setOnClickListener {
            androidx.appcompat.app.AlertDialog.Builder(holder.binding.root.context)
                .setTitle(item.title)
                .setMessage(item.content)
                .setPositiveButton("关闭", null)
                .show()
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Announcement>() {
            override fun areItemsTheSame(a: Announcement, b: Announcement) = a.id == b.id
            override fun areContentsTheSame(a: Announcement, b: Announcement) = a == b
        }
    }
}
