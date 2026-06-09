package com.zjyc.cqs.feature.map.ui

import android.Manifest
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.amap.api.maps2d.AMapOptions
import com.amap.api.maps2d.CameraUpdateFactory
import com.amap.api.maps2d.model.BitmapDescriptorFactory
import com.amap.api.maps2d.model.LatLng
import com.amap.api.maps2d.model.MarkerOptions
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.zjyc.cqs.databinding.FragmentMapBinding
import com.zjyc.cqs.domain.model.Venue
import com.zjyc.cqs.feature.map.ui.adapter.VenueAdapter
import com.zjyc.cqs.feature.map.viewmodel.MapViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MapFragment : Fragment() {

    private var _binding: FragmentMapBinding? = null
    private val binding get() = _binding!!
    private val viewModel: MapViewModel by viewModels()
    private lateinit var adapter: VenueAdapter
    private lateinit var bottomSheet: BottomSheetBehavior<*>

    private val requestPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.startLocation()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentMapBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.mapView.onCreate(savedInstanceState)

        adapter = VenueAdapter { venue ->
            VenueBottomSheetDialog.newInstance(venue).show(childFragmentManager, "venue")
        }
        binding.rvVenues.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVenues.adapter = adapter

        bottomSheet = BottomSheetBehavior.from(binding.bottomSheet).apply {
            peekHeight = (120 * resources.displayMetrics.density).toInt()
            state = BottomSheetBehavior.STATE_COLLAPSED
        }

        binding.fabLocation.setOnClickListener {
            requestPermission.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        val aMap = binding.mapView.map
        aMap.setOnMarkerClickListener { marker ->
            val venue = marker.`object` as? Venue ?: return@setOnMarkerClickListener false
            VenueBottomSheetDialog.newInstance(venue).show(childFragmentManager, "venue")
            true
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    viewModel.venuesSortedByDistance.collect { list ->
                        adapter.submitList(list)
                        aMap.clear()
                        list.forEach { (venue, _) ->
                            aMap.addMarker(
                                MarkerOptions()
                                    .position(LatLng(venue.lat, venue.lng))
                                    .title(venue.name)
                                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_RED))
                            ).`object` = venue
                        }
                    }
                }
                launch {
                    viewModel.currentLocation.collect { location ->
                        location ?: return@collect
                        aMap.animateCamera(
                            CameraUpdateFactory.newLatLngZoom(LatLng(location.latitude, location.longitude), 13f)
                        )
                    }
                }
            }
        }
    }

    override fun onResume() { super.onResume(); binding.mapView.onResume() }
    override fun onPause() { super.onPause(); binding.mapView.onPause() }
    override fun onSaveInstanceState(outState: Bundle) { super.onSaveInstanceState(outState); binding.mapView.onSaveInstanceState(outState) }
    override fun onDestroyView() {
        super.onDestroyView()
        binding.mapView.onDestroy()
        _binding = null
    }
}
