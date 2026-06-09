package com.zjyc.cqs.feature.community.ui

import android.content.Intent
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
import com.zjyc.cqs.databinding.FragmentFanCircleBinding
import com.zjyc.cqs.feature.community.ui.adapter.EventAdapter
import com.zjyc.cqs.feature.community.viewmodel.CommunityViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class FanCircleFragment : Fragment() {
    private var _binding: FragmentFanCircleBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CommunityViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFanCircleBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = EventAdapter { event ->
            startActivity(Intent(requireContext(), EventDetailActivity::class.java).apply {
                putExtra("eventId", event.id)
            })
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.events.collect { adapter.submitData(it) }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
