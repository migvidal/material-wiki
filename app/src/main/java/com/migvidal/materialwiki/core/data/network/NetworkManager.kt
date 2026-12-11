package com.migvidal.materialwiki.core.data.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.migvidal.materialwiki.core.data.network.ConnectionStatus.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkManager @Inject constructor(@ApplicationContext private val context: Context) {
    private val _status = MutableStateFlow(LOSING)
    val status = _status.asStateFlow()

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            _status.update { GAINED }
        }

        override fun onLost(network: Network) {
            _status.update { LOST }
        }

        override fun onUnavailable() {
            _status.update { LOST }
        }

        override fun onLosing(network: Network, maxMsToLive: Int) {
            _status.update { LOSING }
        }

    }

    private fun makeRequest() {
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_ETHERNET)
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .build()

        val connectivityManager =
            context.getSystemService(ConnectivityManager::class.java) as ConnectivityManager
        connectivityManager.requestNetwork(request, networkCallback)
    }

    init {
        makeRequest()
    }

}

enum class ConnectionStatus {
    GAINED, LOSING, LOST
}