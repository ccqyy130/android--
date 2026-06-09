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
import com.google.android.material.snackbar.Snackbar
import com.zjyc.cqs.databinding.FragmentRegisterBinding
import com.zjyc.cqs.feature.auth.viewmodel.LoginViewModel
import com.zjyc.cqs.feature.auth.viewmodel.NavTarget
import com.zjyc.cqs.feature.main.MainActivity
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RegisterFragment : Fragment() {
    private var _binding: FragmentRegisterBinding? = null
    private val binding get() = _binding!!
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRegisterBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSendCode.setOnClickListener {
            viewModel.sendSmsCode(binding.etPhone.text?.toString() ?: "")
        }

        binding.btnRegister.setOnClickListener {
            val role = when (binding.rgRole.checkedRadioButtonId) {
                binding.rbPlayer.id -> "player"
                binding.rbReferee.id -> "referee"
                else -> "audience"
            }
            viewModel.register(
                binding.etPhone.text?.toString() ?: "",
                binding.etCode.text?.toString() ?: "",
                binding.etPassword.text?.toString() ?: "",
                role
            )
        }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                launch {
                    viewModel.uiState.collect { state ->
                        binding.btnRegister.isEnabled = !state.isLoading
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
