package com.zjyc.cqs.feature.schedule.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.Lifecycle
import androidx.paging.LoadState
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.chip.Chip
import com.zjyc.cqs.databinding.FragmentScheduleBinding
import com.zjyc.cqs.feature.schedule.ui.adapter.MatchAdapter
import com.zjyc.cqs.feature.schedule.viewmodel.ScheduleViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ScheduleFragment : Fragment() {

    private var _binding: FragmentScheduleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ScheduleViewModel by viewModels()

    private val adapter = MatchAdapter { match ->
        startActivity(Intent(requireContext(), MatchDetailActivity::class.java).apply {
            putExtra("matchId", match.id)
        })
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentScheduleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?) = false
            override fun onQueryTextChange(newText: String?): Boolean {
                viewModel.searchQuery.value = newText.orEmpty()
                return true
            }
        })

        binding.chipGroupDate.setOnCheckedStateChangeListener { group, checkedIds ->
            viewModel.selectedDate.value = checkedIds.firstOrNull()
                ?.let { group.findViewById<Chip>(it).text.toString() }
        }
        binding.chipGroupProject.setOnCheckedStateChangeListener { group, checkedIds ->
            viewModel.selectedProject.value = checkedIds.firstOrNull()
                ?.let { group.findViewById<Chip>(it).text.toString() }
        }
        binding.chipGroupGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            viewModel.selectedGroup.value = checkedIds.firstOrNull()
                ?.let { group.findViewById<Chip>(it).text.toString() }
        }

        binding.swipeRefresh.setOnRefreshListener { adapter.refresh() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.pagingData.collectLatest { adapter.submitData(it) }
                }
                launch {
                    adapter.loadStateFlow.collectLatest { states ->
                        binding.swipeRefresh.isRefreshing = states.refresh is LoadState.Loading
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
