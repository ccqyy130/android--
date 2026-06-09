package com.zjyc.cqs.feature.ticket.ui

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.zjyc.cqs.databinding.ActivityTicketBinding
import com.zjyc.cqs.feature.ticket.viewmodel.TicketViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class TicketActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTicketBinding
    val viewModel: TicketViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTicketBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewPager.isUserInputEnabled = false
        binding.viewPager.adapter = object : FragmentStateAdapter(this) {
            override fun getItemCount() = 4
            override fun createFragment(position: Int) = when (position) {
                0 -> Step1Fragment()
                1 -> Step2Fragment()
                2 -> Step3Fragment()
                else -> Step4Fragment()
            }
        }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.viewPager.currentItem = state.currentStep
                    updateStepIndicator(state.currentStep)
                }
            }
        }
    }

    private fun updateStepIndicator(step: Int) {
        val dots = listOf(binding.dot0, binding.dot1, binding.dot2, binding.dot3)
        dots.forEachIndexed { index, dot ->
            dot.setBackgroundResource(
                if (index == step) android.R.drawable.btn_default_small
                else android.R.drawable.btn_default
            )
        }
    }
}
