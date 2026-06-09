package com.zjyc.cqs.feature.map.viewmodel

import android.content.Context
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amap.api.location.AMapLocationClient
import com.amap.api.location.AMapLocationClientOption
import com.zjyc.cqs.core.network.Result
import com.zjyc.cqs.domain.model.Venue
import com.zjyc.cqs.domain.usecase.GetVenuesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.*

@HiltViewModel
class MapViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getVenuesUseCase: GetVenuesUseCase
) : ViewModel() {

    private val _venues = MutableStateFlow<List<Venue>>(emptyList())
    val venues: StateFlow<List<Venue>> = _venues.asStateFlow()

    private val _currentLocation = MutableStateFlow<Location?>(null)
    val currentLocation: StateFlow<Location?> = _currentLocation.asStateFlow()

    val venuesSortedByDistance: StateFlow<List<Pair<Venue, Float>>> =
        combine(_venues, _currentLocation) { venues, location ->
            if (location == null) {
                venues.map { it to Float.MAX_VALUE }
            } else {
                venues.map { venue ->
                    venue to haversine(location.latitude, location.longitude, venue.lat, venue.lng)
                }.sortedBy { it.second }
            }
        }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    private var locationClient: AMapLocationClient? = null

    init {
        loadVenues()
    }

    fun loadVenues() {
        viewModelScope.launch {
            when (val result = getVenuesUseCase()) {
                is Result.Success -> _venues.value = result.data
                else -> Unit
            }
        }
    }

    fun startLocation() {
        locationClient?.stopLocation()
        locationClient = AMapLocationClient(context).apply {
            setLocationOption(AMapLocationClientOption().apply {
                locationMode = AMapLocationClientOption.AMapLocationMode.Hight_Accuracy
                isOnceLocation = true
            })
            setLocationListener { aMapLocation ->
                if (aMapLocation != null && aMapLocation.errorCode == 0) {
                    _currentLocation.value = Location("amap").apply {
                        latitude = aMapLocation.latitude
                        longitude = aMapLocation.longitude
                    }
                }
                stopLocation()
            }
            startLocation()
        }
    }

    override fun onCleared() {
        super.onCleared()
        locationClient?.onDestroy()
    }

    private fun haversine(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val r = 6371000f
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        return (2 * r * asin(sqrt(a))).toFloat()
    }
}
