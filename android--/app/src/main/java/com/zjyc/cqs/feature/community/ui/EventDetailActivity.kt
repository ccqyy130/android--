package com.zjyc.cqs.feature.community.ui

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import coil.load
import com.zjyc.cqs.databinding.ActivityEventDetailBinding
import com.zjyc.cqs.domain.repository.CommunityRepository
import com.zjyc.cqs.feature.community.viewmodel.CommunityViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class EventDetailActivity : AppCompatActivity() {
    private lateinit var binding: ActivityEventDetailBinding
    private val viewModel: CommunityViewModel by viewModels()

    @Inject lateinit var repo: CommunityRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val eventId = intent.getStringExtra("eventId") ?: return

        lifecycleScope.launch {
            val result = repo.getFanEvent(eventId)
            if (result is com.zjyc.cqs.core.network.Result.Success) {
                val event = result.data
                binding.ivCover.load(event.coverUrl) { crossfade(true) }
                binding.tvTitle.text = event.title
                binding.tvTime.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(event.startTime))
                binding.tvLocation.text = event.location
                binding.tvDescription.text = event.description
                binding.tvParticipants.text = "${event.participants}人参与"
            }
        }

        binding.btnJoin.setOnClickListener {
            viewModel.joinEvent(eventId)
            binding.btnJoin.isEnabled = false
            binding.btnJoin.text = "已参与"
        }
    }
}
