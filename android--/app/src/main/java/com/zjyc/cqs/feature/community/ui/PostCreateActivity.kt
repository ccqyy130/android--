package com.zjyc.cqs.feature.community.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.zjyc.cqs.databinding.ActivityPostCreateBinding
import com.zjyc.cqs.feature.community.viewmodel.CommunityViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PostCreateActivity : AppCompatActivity() {
    private lateinit var binding: ActivityPostCreateBinding
    private val viewModel: CommunityViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPostCreateBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnPublish.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val content = binding.etContent.text.toString().trim()
            if (title.isNotEmpty() && content.isNotEmpty()) {
                viewModel.createPost(title, content, "")
                finish()
            }
        }
    }
}
