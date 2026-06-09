package com.zjyc.cqs.feature.community.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import coil.load
import com.zjyc.cqs.databinding.ItemPostBinding
import com.zjyc.cqs.domain.model.Post
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PostAdapter(
    private val onLike: (Post) -> Unit,
    private val onClick: (Post) -> Unit
) : PagingDataAdapter<Post, PostAdapter.VH>(DIFF) {

    inner class VH(val binding: ItemPostBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemPostBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val post = getItem(position) ?: return
        with(holder.binding) {
            ivAvatar.load(post.userAvatar) { crossfade(true) }
            tvUserName.text = post.userName
            tvTime.text = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(post.createdAt))
            tvTitle.text = post.title
            tvContent.text = post.content
            tvLikes.text = post.likes.toString()
            tvComments.text = post.comments.toString()
            btnLike.setOnClickListener { onLike(post) }
            root.setOnClickListener { onClick(post) }
        }
    }

    companion object {
        val DIFF = object : DiffUtil.ItemCallback<Post>() {
            override fun areItemsTheSame(a: Post, b: Post) = a.id == b.id
            override fun areContentsTheSame(a: Post, b: Post) = a == b
        }
    }
}
