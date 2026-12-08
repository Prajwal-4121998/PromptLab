package com.example.promptlab.core.ai

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

object AppContextHolder {
    var context: Context? = null
}

interface NetworkMonitor {
    fun isConnected(): Boolean
}

class AndroidNetworkMonitor(private val context: Context? = null) : NetworkMonitor {
    override fun isConnected(): Boolean {
        val ctx = context ?: AppContextHolder.context ?: return true
        val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        return capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
