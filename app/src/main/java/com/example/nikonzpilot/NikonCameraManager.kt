package com.example.nikonzpilot

import android.content.Context
import android.hardware.usb.UsbDevice
import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import kotlinx.coroutines.*

class NikonCameraManager {

    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // ---------------------------
    // CONNECTION STATE
    // ---------------------------
    private val _connectionState = mutableStateOf(ConnectionState.DISCONNECTED)
    val connectionState: State<ConnectionState> = _connectionState

    // ---------------------------
    // LOGS (FIX COMPILATION ERROR)
    // ---------------------------
    private val _logs = mutableStateOf<List<String>>(emptyList())
    val logs: State<List<String>> = _logs

    // ---------------------------
    // STATS (FIX COMPILATION ERROR)
    // ---------------------------
    private val _connectionStats = mutableStateOf(
        ConnectionStats(
            packets = 0,
            errors = 0,
            fps = 0
        )
    )
    val connectionStats: State<ConnectionStats> = _connectionStats

    // ---------------------------
    // CONNECTOR
    // ---------------------------
    private val connector = NikonZConnector { newState ->
        _connectionState.value = newState
        addLog("STATE -> $newState")
    }

    val liveViewFrames = connector.liveViewFrames

    // ---------------------------
    // START DISCOVERY
    // ---------------------------
    fun startDiscovery(context: Context) {
        if (_connectionState.value == ConnectionState.SEARCHING) return

        scope.launch {
            addLog("startDiscovery()")
            connector.connect(context)
        }
    }

    // ---------------------------
    // DIRECT USB CONNECT
    // ---------------------------
    fun connectDirectly(context: Context, device: UsbDevice) {
        scope.launch {
            addLog("connectDirectly(${device.deviceName})")
            connector.connect(context)
        }
    }

    // ---------------------------
    // DISCONNECT
    // ---------------------------
    fun disconnect() {
        scope.launch {
            addLog("disconnect()")
            connector.disconnect()
            _connectionState.value = ConnectionState.DISCONNECTED
        }
    }

    // ---------------------------
    // LOG SYSTEM
    // ---------------------------
    private fun addLog(msg: String) {
        Log.d("NikonZPilot", msg)
        _logs.value = (_logs.value + msg).takeLast(200)
    }
}

// =====================================================
// GLOBAL INSTANCE
// =====================================================
val cameraManager = NikonCameraManager()

// =====================================================
// STATS MODEL (FIX MISSING CLASS)
// =====================================================
data class ConnectionStats(
    val packets: Int = 0,
    val errors: Int = 0,
    val fps: Int = 0
)
