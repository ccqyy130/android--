package com.zjyc.cqs.feature.home.ui

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.zjyc.cqs.databinding.FragmentHomeBinding
import com.zjyc.cqs.feature.home.ui.adapter.AnnouncementAdapter
import com.zjyc.cqs.feature.home.ui.adapter.BannerAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: com.zjyc.cqs.feature.home.viewmodel.HomeViewModel by viewModels()
    private val bannerHandler = Handler(Looper.getMainLooper())
    private val bannerRunnable = object : Runnable {
        override fun run() {
            val count = binding.viewPagerBanner.adapter?.itemCount ?: 0
            if (count > 0) {
                val next = (binding.viewPagerBanner.currentItem + 1) % count
                binding.viewPagerBanner.setCurrentItem(next, true)
            }
            bannerHandler.postDelayed(this, 3000)
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val bannerAdapter = BannerAdapter()
        binding.viewPagerBanner.adapter = bannerAdapter
        binding.dotsIndicator.attachTo(binding.viewPagerBanner)

        val announcementAdapter = AnnouncementAdapter()
        binding.rvAnnouncements.layoutManager = LinearLayoutManager(requireContext())
        binding.rvAnnouncements.adapter = announcementAdapter
        binding.rvAnnouncements.isNestedScrollingEnabled = false

        // 快捷入口跳转
        val bottomNav = requireActivity().findViewById<com.google.android.material.bottomnavigation.BottomNavigationView>(com.zjyc.cqs.R.id.bottomNav)
        binding.shortcutSchedule.setOnClickListener { bottomNav.selectedItemId = com.zjyc.cqs.R.id.nav_schedule }
        binding.shortcutMap.setOnClickListener { bottomNav.selectedItemId = com.zjyc.cqs.R.id.nav_map }
        binding.shortcutRank.setOnClickListener { bottomNav.selectedItemId = com.zjyc.cqs.R.id.nav_rank }
        binding.shortcutProfile.setOnClickListener { bottomNav.selectedItemId = com.zjyc.cqs.R.id.nav_profile }
        binding.cardBuyTicket.setOnClickListener {
            startActivity(android.content.Intent(requireContext(), com.zjyc.cqs.feature.ticket.ui.TicketActivity::class.java))
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    bannerAdapter.submitList(state.banners)
                    announcementAdapter.submitList(state.announcements)
                }
            }
        }
    }

    override fun onResume() { super.onResume(); bannerHandler.postDelayed(bannerRunnable, 3000) }
    override fun onPause() { super.onPause(); bannerHandler.removeCallbacks(bannerRunnable) }
    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
