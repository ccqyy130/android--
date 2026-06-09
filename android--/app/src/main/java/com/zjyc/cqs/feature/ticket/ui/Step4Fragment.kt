package com.zjyc.cqs.feature.ticket.ui

import android.content.ContentValues
import android.os.Bundle
import android.provider.MediaStore
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.zjyc.cqs.databinding.FragmentTicketStep4Binding
import com.zjyc.cqs.feature.ticket.viewmodel.TicketViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.io.OutputStream

@AndroidEntryPoint
class Step4Fragment : Fragment() {

    private var _binding: FragmentTicketStep4Binding? = null
    private val binding get() = _binding!!
    private val viewModel: TicketViewModel by activityViewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentTicketStep4Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    binding.tvOrderId.text = "订单号：${state.orderId ?: ""}"
                    state.qrBitmap?.let { binding.ivQrCode.setImageBitmap(it) }
                }
            }
        }

        binding.btnSave.setOnClickListener { saveQrToGallery() }
        binding.btnDone.setOnClickListener { requireActivity().finish() }
    }

    private fun saveQrToGallery() {
        val bitmap = viewModel.uiState.value.qrBitmap ?: return
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "ticket_qr_${System.currentTimeMillis()}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/吴越杯")
        }
        val uri = requireContext().contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        uri?.let {
            val out: OutputStream? = requireContext().contentResolver.openOutputStream(it)
            bitmap.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, out!!)
            out.close()
            Toast.makeText(requireContext(), "已保存到相册", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
