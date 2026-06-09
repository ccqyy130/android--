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
import com.zjyc.cqs.databinding.FragmentForumBinding
import com.zjyc.cqs.feature.community.ui.adapter.PostAdapter
import com.zjyc.cqs.feature.community.viewmodel.CommunityViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ForumFragment : Fragment() {
    private var _binding: FragmentForumBinding? = null
    private val binding get() = _binding!!
    private val viewModel: CommunityViewModel by viewModels({ requireParentFragment() })

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentForumBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = PostAdapter(
            onLike = { viewModel.likePost(it.id) },
            onClick = { post ->
                startActivity(Intent(requireContext(), PostDetailActivity::class.java).apply {
                    putExtra("postId", post.id)
                })
            }
        )
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        binding.swipeRefresh.setOnRefreshListener {
            adapter.refresh()
            binding.swipeRefresh.isRefreshing = false
        }
        binding.fabCreate.setOnClickListener {
            startActivity(Intent(requireContext(), PostCreateActivity::class.java))
        }
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.posts.collect { adapter.submitData(it) }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
