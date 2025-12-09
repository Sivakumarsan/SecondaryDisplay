package com.example.secondarydisplay.utils

import android.util.Log
import com.example.secondarydisplay.AccessoryCommunicator

fun send2UartData(communicator: AccessoryCommunicator?, uartData: String) {
    val dataBytes = uartData.toByteArray()
    val payload = ByteArray(2 + dataBytes.size)
    payload[0] = 3 // Activity ID
    payload[1] = 1 // Function ID
    System.arraycopy(dataBytes, 0, payload, 2, dataBytes.size)
    communicator?.send(payload)
    Log.d("UART_SEND", "Sending UART Data: $uartData")
}