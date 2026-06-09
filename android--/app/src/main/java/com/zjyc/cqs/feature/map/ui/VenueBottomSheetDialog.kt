package com.zjyc.cqs.feature.map.ui

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.zjyc.cqs.databinding.DialogVenueBottomSheetBinding
import com.zjyc.cqs.domain.model.Venue

class VenueBottomSheetDialog : BottomSheetDialogFragment() {

    private var _binding: DialogVenueBottomSheetBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val ARG_ID = "id"
        private const val ARG_NAME = "name"
        private const val ARG_ADDRESS = "address"
        private const val ARG_LAT = "lat"
        private const val ARG_LNG = "lng"
        private const val ARG_CAPACITY = "capacity"
        private const val ARG_TODAY = "today"

        fun newInstance(venue: Venue) = VenueBottomSheetDialog().apply {
            arguments = Bundle().apply {
                putString(ARG_ID, venue.id)
                putString(ARG_NAME, venue.name)
                putString(ARG_ADDRESS, venue.address)
                putDouble(ARG_LAT, venue.lat)
                putDouble(ARG_LNG, venue.lng)
                putInt(ARG_CAPACITY, venue.capacity)
                putInt(ARG_TODAY, venue.todayMatchCount)
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = DialogVenueBottomSheetBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val args = requireArguments()
        val name = args.getString(ARG_NAME, "")
        val lat = args.getDouble(ARG_LAT)
        val lng = args.getDouble(ARG_LNG)

        binding.tvName.text = name
        binding.tvAddress.text = args.getString(ARG_ADDRESS, "")
        binding.tvCapacity.text = "容纳人数：${args.getInt(ARG_CAPACITY)}"
        binding.tvTodayMatches.text = "今日赛程：${args.getInt(ARG_TODAY)} 场"

        binding.btnNavigate.setOnClickListener { navigate(name, lat, lng) }
    }

    private fun navigate(name: String, lat: Double, lng: Double) {
        // 1. 高德地图
        try {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("androidamap://navi?sourceApplication=cqs&poiname=${Uri.encode(name)}&lat=$lat&lon=$lng&dev=0&style=2")))
            return
        } catch (_: ActivityNotFoundException) {}
        // 2. 百度地图
        try {
            startActivity(Intent(Intent.ACTION_VIEW,
                Uri.parse("baidumap://map/direction?destination=name:${Uri.encode(name)}|latlng:$lat,$lng&coord_type=gcj02&mode=driving")))
            return
        } catch (_: ActivityNotFoundException) {}
        // 3. geo: URI fallback
        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("geo:$lat,$lng?q=$lat,$lng(${Uri.encode(name)})")))
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
