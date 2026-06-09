package com.zjyc.cqs.feature.auth.ui

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.tabs.TabLayout
import com.zjyc.cqs.R
import com.zjyc.cqs.databinding.FragmentLoginBinding
import com.zjyc.cqs.feature.auth.viewmodel.LoginViewModel
import com.zjyc.cqs.feature.auth.viewmodel.NavTarget
import com.zjyc.cqs.feature.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class LoginFragment : Fragment() {
    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("手机号登录"))
        binding.tabLayout.addTab(binding.tabLayout.newTab().setText("账号密码登录"))
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                binding.layoutPhone.visibility = if (tab.position == 0) View.VISIBLE else View.GONE
                binding.layoutPassword.visibility = if (tab.position == 1) View.VISIBLE else View.GONE
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        binding.btnSendCode.setOnClickListener {
            val phone = binding.etPhone.text?.toString() ?: return@setOnClickListener
            viewModel.sendSmsCode(phone)
        }

        binding.btnLogin.setOnClickListener {
            if (binding.tabLayout.selectedTabPosition == 0) {
                viewModel.login(
                    binding.etPhone.text?.toString() ?: "",
                    binding.etCode.text?.toString() ?: ""
                )
            } else {
                viewModel.loginWithPassword(
                    binding.etAccount.text?.toString() ?: "",
                    binding.etPasswordLogin.text?.toString() ?: ""
                )
            }
        }

        binding.tvRegister.setOnClickListener {
            findNavController().navigate(R.id.action_loginFragment_to_registerFragment)
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.btnLogin.isEnabled = !state.isLoading
                        binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
                        state.error?.let {
                            Snackbar.make(binding.root, it, Snackbar.LENGTH_SHORT).show()
                            viewModel.clearError()
                        }
                        if (state.navigateTo == NavTarget.MAIN) {
                            startActivity(Intent(requireContext(), MainActivity::class.java))
                            requireActivity().finish()
                        }
                    }
                }
                launch {
                    viewModel.countdownSeconds.collect { sec ->
                        if (sec > 0) {
                            binding.btnSendCode.isEnabled = false
                            binding.btnSendCode.text = "${sec}s"
                        } else {
                            binding.btnSendCode.isEnabled = true
                            binding.btnSendCode.text = "获取验证码"
                        }
                    }
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
