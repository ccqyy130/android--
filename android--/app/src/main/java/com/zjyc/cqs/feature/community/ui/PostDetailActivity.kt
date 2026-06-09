package com.zjyc.cqs.feature.community.ui

import android.os.Bundle
import android.view.animation.AnimationUtils
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.zjyc.cqs.R
import com.zjyc.cqs.databinding.ActivityPostDetailBinding
import com.zjyc.cqs.domain.repository.CommunityRepository
import com.zjyc.cqs.feature.community.ui.adapter.CommentAdapter
import com.zjyc.cqs.feature.community.viewmodel.CommunityViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PostDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPostDetailBinding
    private val viewModel: CommunityViewModel by viewModels()

    @Inject lateinit var repo: CommunityRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val postId = intent.getStringExtra("postId") ?: return
        val commentAdapter = CommentAdapter()
        binding.rvComments.layoutManager = LinearLayoutManager(this)
        binding.rvComments.adapter = commentAdapter

        lifecycleScope.launch {
            val result = repo.getPost(postId)
            if (result is com.zjyc.cqs.core.network.Result.Success) {
                val post = result.data
                binding.tvTitle.text = post.title
                binding.tvContent.text = post.content
                binding.tvAuthor.text = post.userName
                binding.btnLike.text = post.likes.toString()
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                repo.getComments(postId).collect { commentAdapter.submitList(it) }
            }
        }

        val scaleAnim = AnimationUtils.loadAnimation(this, R.anim.scale_like)
        binding.btnLike.setOnClickListener {
            it.startAnimation(scaleAnim)
            viewModel.likePost(postId)
        }

        binding.btnSend.setOnClickListener {
            val text = binding.etComment.text.toString().trim()
            if (text.isNotEmpty()) {
                lifecycleScope.launch {
                    repo.addComment(postId, text)
                    binding.etComment.setText("")
                }
            }
        }
    }
}
