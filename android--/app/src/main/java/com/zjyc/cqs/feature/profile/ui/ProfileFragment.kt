package com.zjyc.cqs.feature.profile.ui

import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil.load
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.yalantis.ucrop.UCrop
import com.zjyc.cqs.databinding.FragmentProfileBinding
import com.zjyc.cqs.feature.auth.ui.LoginActivity
import com.zjyc.cqs.feature.profile.viewmodel.ProfileViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.File

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()

    private var cameraUri: Uri? = null

    private val takePicture = registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
        if (success) cameraUri?.let { startCrop(it) }
    }

    private val pickMedia = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { startCrop(it) }
    }

    private fun startCrop(source: Uri) {
        val dest = Uri.fromFile(File(requireContext().cacheDir, "avatar_crop.jpg"))
        UCrop.of(source, dest).withAspectRatio(1f, 1f).start(requireActivity())
    }

    @Deprecated("Needed for UCrop result")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UCrop.REQUEST_CROP && resultCode == android.app.Activity.RESULT_OK) {
            UCrop.getOutput(data!!)?.let { viewModel.uploadAvatar(it, requireContext()) }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.ivAvatar.setOnClickListener { showAvatarSheet() }

        binding.tvFavorites.setOnClickListener { /* navigate to favorites */ }
        binding.tvBookings.setOnClickListener { /* navigate to bookings */ }
        binding.tvNotifications.setOnClickListener {
            startActivity(Intent(requireContext(), com.zjyc.cqs.feature.message.ui.MessageActivity::class.java))
        }
        binding.tvSettings.setOnClickListener { /* navigate to settings */ }
        binding.tvLogout.setOnClickListener { confirmLogout() }

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    state.profile?.let { profile ->
                        binding.ivAvatar.load(profile.avatarUrl) { crossfade(true) }
                        binding.tvNickname.text = profile.nickname
                        binding.tvPoints.text = "积分：${profile.points}"
                    }
                }
            }
        }
    }

    private fun showAvatarSheet() {
        val sheet = BottomSheetDialog(requireContext())
        val sheetView = layoutInflater.inflate(
            android.R.layout.simple_list_item_1, null
        )
        // Use a simple dialog instead of custom sheet layout
        AlertDialog.Builder(requireContext())
            .setTitle("更换头像")
            .setItems(arrayOf("拍照", "从相册选择")) { _, which ->
                if (which == 0) {
                    val file = File(requireContext().cacheDir, "avatar_camera.jpg")
                    cameraUri = FileProvider.getUriForFile(
                        requireContext(), "${requireContext().packageName}.provider", file
                    )
                    takePicture.launch(cameraUri!!)
                } else {
                    pickMedia.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            }
            .show()
    }

    private fun confirmLogout() {
        AlertDialog.Builder(requireContext())
            .setTitle("退出登录")
            .setMessage("确定要退出登录吗？")
            .setPositiveButton("确定") { _, _ ->
                viewModel.logout {
                    val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(intent)
                    requireActivity().finish()
                }
            }
            .setNegativeButton("取消", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
