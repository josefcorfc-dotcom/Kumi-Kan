package com.example.core

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.SystemClock

data class DeviceTelemetrySnapshot(
    val deviceLabel: String,
    val androidVersion: String,
    val apiLevel: Int,
    val primaryAbi: String,
    val heapUsedMb: Long,
    val heapMaxMb: Long,
    val uptimeMinutes: Long,
    val networkTransport: String
) {
    val memoryRatio: Float
        get() = if (heapMaxMb > 0L) (heapUsedMb.toFloat() / heapMaxMb.toFloat()).coerceIn(0f, 1f) else 0f
}

object DeviceTelemetry {
    fun capture(context: Context): DeviceTelemetrySnapshot {
        val runtime = Runtime.getRuntime()
        val usedBytes = runtime.totalMemory() - runtime.freeMemory()
        val maxBytes = runtime.maxMemory().coerceAtLeast(1L)

        val transport = resolveNetworkTransport(context)
        val manufacturer = Build.MANUFACTURER.orEmpty().replaceFirstChar { it.uppercase() }
        val model = Build.MODEL.orEmpty()
        val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: "unknown"

        return DeviceTelemetrySnapshot(
            deviceLabel = "$manufacturer $model".trim(),
            androidVersion = Build.VERSION.RELEASE ?: "?",
            apiLevel = Build.VERSION.SDK_INT,
            primaryAbi = abi,
            heapUsedMb = (usedBytes / (1024L * 1024L)).coerceAtLeast(1L),
            heapMaxMb = (maxBytes / (1024L * 1024L)).coerceAtLeast(1L),
            uptimeMinutes = SystemClock.elapsedRealtime() / 60_000L,
            networkTransport = transport
        )
    }

    private fun resolveNetworkTransport(context: Context): String {
        return try {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return "DESCONOCIDA"
            val network = cm.activeNetwork ?: return "SIN RED"
            val caps = cm.getNetworkCapabilities(network) ?: return "LIMITADA"
            when {
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> "WI-FI"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> "CELULAR"
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> "ETHERNET"
                else -> "ACTIVA"
            }
        } catch (_: SecurityException) {
            "RESTRINGIDA"
        }
    }
}
