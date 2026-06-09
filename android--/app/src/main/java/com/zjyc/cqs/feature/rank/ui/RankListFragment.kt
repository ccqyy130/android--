package com.zjyc.cqs.feature.rank.ui

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import coil.load
import com.zjyc.cqs.databinding.FragmentRankListBinding
import com.zjyc.cqs.domain.model.RankItem
import com.zjyc.cqs.feature.rank.ui.adapter.RankAdapter
import com.zjyc.cqs.feature.rank.viewmodel.RankViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RankListFragment : Fragment() {

    private var _binding: FragmentRankListBinding? = null
    private val binding get() = _binding!!
    private val viewModel: RankViewModel by viewModels({ requireParentFragment() })
    private val adapter = RankAdapter()
    private var isTeam = true

    companion object {
        fun newInstance(isTeam: Boolean) = RankListFragment().apply {
            arguments = Bundle().apply { putBoolean("isTeam", isTeam) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isTeam = arguments?.getBoolean("isTeam", true) ?: true
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRankListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.tvHeaderPoints.text = if (isTeam) "积分" else "进球"
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val items = if (isTeam) state.teamRanks else state.playerRanks
                    updateTop3(items)
                    adapter.submitList(items)
                }
            }
        }
    }

    private var prevPoints = IntArray(3)

    private fun updateTop3(items: List<RankItem>) {
        val top3Views = listOf(
            binding.top1Name to binding.top1Points,
            binding.top2Name to binding.top2Points,
            binding.top3Name to binding.top3Points
        )
        val top3Avatars = listOf(binding.top1Avatar, binding.top2Avatar, binding.top3Avatar)

        items.take(3).forEachIndexed { i, item ->
            top3Views[i].first.text = item.name
            top3Avatars[i].load(item.logoUrl) { crossfade(true) }
            val oldScore = prevPoints[i]
            val newScore = item.points
            if (oldScore != newScore) {
                ValueAnimator.ofInt(oldScore, newScore).apply {
                    duration = 500
                    addUpdateListener { top3Views[i].second.text = (it.animatedValue as Int).toString() }
                    start()
                }
                prevPoints[i] = newScore
            } else {
                top3Views[i].second.text = newScore.toString()
            }
        }

        val visibility3 = if (items.size >= 3) View.VISIBLE else View.GONE
        val visibility2 = if (items.size >= 2) View.VISIBLE else View.GONE
        binding.layoutTop1.visibility = if (items.isNotEmpty()) View.VISIBLE else View.GONE
        binding.layoutTop2.visibility = visibility2
        binding.layoutTop3.visibility = visibility3
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
