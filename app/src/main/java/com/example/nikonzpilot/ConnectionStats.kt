package com.example.nikonzpilot

/**
 * Statistiques et diagnostics pour le monitoring
 */
data class ConnectionStats(
    val framesReceived: Int = 0,
    val framesDecoded: Int = 0,
    val bitrateKbps: Float = 0f,
    val lastPacketType: Int = 0,
    val lastPacketSize: Int = 0,
    val isStalled: Boolean = false,
    val fps: Int = 0
)
