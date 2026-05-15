package com.example.nikonzpilot

import android.content.Context
import android.hardware.usb.UsbDevice
import android.util.Log
import kotlinx.coroutines.flow.StateFlow

object NikonCameraManager {

    private const val TAG = "NikonZPilot"

    // =========================================================
    // STATE
    // =========================================================

    private var connected = false

    // =========================================================
    // CONNECTOR SINGLETON
    // =========================================================

    private val connector = NikonZConnector { state ->

        Log.d(TAG, "STATE = $state")
    }

    // =========================================================
    // EXPOSED
    // =========================================================

    val logs: StateFlow<List<String>>
        get() = connector.logs

    val connectionStats: StateFlow<String>
        get() = connector.connectionStats

    // =========================================================
    // START
    // =========================================================

    fun startDiscovery(context: Context) {

        if (connected) {

            Log.d(TAG, "Already connected")
            return
        }

        connected = true

        Log.d(TAG, "startDiscovery(context)")

        connector.connect(context)
    }

    // =========================================================
    // DIRECT CONNECT
    // =========================================================

    fun connectDirectly(
        context: Context,
        device: UsbDevice
    ) {

        startDiscovery(context)
    }

    // =========================================================
    // DISCONNECT
    // =========================================================

    fun disconnect() {

        connected = false

        connector.disconnect()
    }
}