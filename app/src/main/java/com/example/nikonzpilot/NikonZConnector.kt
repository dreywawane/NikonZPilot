package com.example.nikonzpilot

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.usb.*
import android.util.Log
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicInteger

class NikonZConnector(
    private val onStateChanged: (ConnectionState) -> Unit
) {

    companion object {
        private const val TAG = "NikonZConnector"
        private const val NIKON_VENDOR_ID = 0x04B0
    }

    // =========================================================
    // STATE
    // =========================================================

    private val _logs = MutableStateFlow<List<String>>(emptyList())
    val logs: StateFlow<List<String>> = _logs.asStateFlow()

    private val _stats = MutableStateFlow(ConnectionStats())
    val connectionStats: StateFlow<ConnectionStats> = _stats.asStateFlow()

    private val _liveView = MutableStateFlow<Bitmap?>(null)
    val liveViewFrames: StateFlow<Bitmap?> = _liveView.asStateFlow()

    private fun addLog(msg: String) {
        Log.d(TAG, msg)
        _logs.update { (listOf(msg) + it).take(200) }
    }

    // =========================================================
    // USB
    // =========================================================

    private var connection: UsbDeviceConnection? = null
    private var inEp: UsbEndpoint? = null
    private var outEp: UsbEndpoint? = null

    private val tx = AtomicInteger(1)
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    // =========================================================
    // CONNECT
    // =========================================================

    fun connect(context: Context) {
        scope.launch {
            try {
                addLog("=== USB SCAN ===")
                val usbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
                val device = usbManager.deviceList.values.firstOrNull {
                    it.vendorId == NIKON_VENDOR_ID
                }

                if (device == null) {
                    addLog("No Nikon device")
                    onStateChanged(ConnectionState.ERROR)
                    return@launch
                }

                if (!usbManager.hasPermission(device)) {
                    addLog("USB permission missing")
                    onStateChanged(ConnectionState.ERROR)
                    return@launch
                }

                val iface = (0 until device.interfaceCount)
                    .map { device.getInterface(it) }
                    .firstOrNull { it.interfaceClass == UsbConstants.USB_CLASS_STILL_IMAGE }
                    ?: device.getInterface(0)

                val conn = usbManager.openDevice(device)
                if (conn == null) {
                    addLog("Cannot open device")
                    onStateChanged(ConnectionState.ERROR)
                    return@launch
                }

                conn.claimInterface(iface, true)
                connection = conn

                for (i in 0 until iface.endpointCount) {
                    val ep = iface.getEndpoint(i)
                    if (ep.direction == UsbConstants.USB_DIR_IN) inEp = ep
                    if (ep.direction == UsbConstants.USB_DIR_OUT) outEp = ep
                }

                addLog("✅ USB READY")
                onStateChanged(ConnectionState.CONNECTED)

                openSession()
                startLiveView()

            } catch (e: Exception) {
                addLog("CONNECT ERROR ${e.message}")
                onStateChanged(ConnectionState.ERROR)
            }
        }
    }

    private fun openSession() {
        addLog("PTP Session opened (mock)")
        _stats.update { it.copy(isStalled = false) }
    }

    private fun startLiveView() {
        addLog("Start LiveView")
        onStateChanged(ConnectionState.LIVEVIEW)

        scope.launch {
            var frames = 0
            while (isActive) {
                delay(33)
                frames++
                _stats.update { it.copy(framesReceived = frames, fps = 30) }
                // mock frame decode...
            }
        }
    }

    fun disconnect() {
        try {
            connection?.close()
        } catch (_: Exception) {}
        connection = null
        onStateChanged(ConnectionState.DISCONNECTED)
    }
}
