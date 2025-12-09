package com.example.secondarydisplay

import android.app.PendingIntent
import android.content.*
import android.hardware.usb.UsbAccessory
import android.hardware.usb.UsbManager
import android.os.*
import android.util.Log
import android.widget.Toast
import java.io.*

abstract class AccessoryCommunicator(private val context: Context) {

    companion object {
        private const val ACTION_USB_PERMISSION = "com.example.secondarydisplay.USB_PERMISSION"
    }

    private val usbManager: UsbManager = context.getSystemService(Context.USB_SERVICE) as UsbManager
    private var fileDescriptor: ParcelFileDescriptor? = null
    private var inStream: FileInputStream? = null
    private var outStream: FileOutputStream? = null
    private var sendHandler: Handler? = null
    private var running = false

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_USB_PERMISSION) {
                synchronized(this) {
                    val accessory: UsbAccessory? = intent.getParcelableExtra(UsbManager.EXTRA_ACCESSORY)
                    if (intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)) {
                        accessory?.let {
                            openAccessory(it)
                        }
                    } else {
                        onError("User denied USB permission")
                    }
                }
            }
        }
    }

    init {
        /*val filter = IntentFilter(ACTION_USB_PERMISSION)
        context.registerReceiver(usbReceiver, filter)*/
        val filter = IntentFilter(ACTION_USB_PERMISSION)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            context.registerReceiver(usbReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            context.registerReceiver(usbReceiver, filter)
        }


        val accessoryList = usbManager.accessoryList
        if (!accessoryList.isNullOrEmpty()) {
            val accessory = accessoryList[0]
            if (usbManager.hasPermission(accessory)) {
                openAccessory(accessory)
            } else {
                val permissionIntent = PendingIntent.getBroadcast(
                    context, 0,
                    Intent(ACTION_USB_PERMISSION),
                    PendingIntent.FLAG_IMMUTABLE
                )
                usbManager.requestPermission(accessory, permissionIntent)
            }
        } else {
            onError("No accessory found")
        }
    }

    private fun openAccessory(accessory: UsbAccessory) {
        fileDescriptor = usbManager.openAccessory(accessory)
        if (fileDescriptor != null) {
            val fd = fileDescriptor!!.fileDescriptor
            inStream = FileInputStream(fd)
            outStream = FileOutputStream(fd)

            CommunicationThread().start()

            sendHandler = object : Handler(Looper.getMainLooper()) {
                override fun handleMessage(msg: Message) {
                    try {
                        val data = msg.obj as ByteArray
                        outStream?.write(data)
                        Log.d("USB_WRITE", "Data written: ${data.joinToString()}")
                    } catch (e: Exception) {
                        onError("USB Send Failed: ${e.message}")
                    }
                }
            }

            onConnected()
        } else {
            onError("Failed to open accessory")
        }
    }

    fun send(payload: ByteArray) {
        if (sendHandler != null) {
            val msg = sendHandler!!.obtainMessage()
            msg.obj = payload
            sendHandler!!.sendMessage(msg)
        } else {
            Toast.makeText(context, "USB not ready", Toast.LENGTH_SHORT).show()
            Log.e("USB_SEND", "sendHandler is null")
        }
    }

    private fun receive(payload: ByteArray, length: Int) {
        onReceive(payload, length)
    }

    private inner class CommunicationThread : Thread() {
        override fun run() {
            running = true
            val buffer = ByteArray(Constants.BUFFER_SIZE_IN_BYTES)

            try {
                var len = inStream?.read(buffer) ?: -1
                while (inStream != null && len > 0 && running) {
                    receive(buffer, len)
                    sleep(10)
                    len = inStream?.read(buffer) ?: -1
                }
            } catch (e: Exception) {
                onError("USB Receive Failed: ${e.message}")
            }
        }
    }

    fun closeAccessory() {
        running = false
        try {
            fileDescriptor?.close()
        } catch (_: IOException) {
        } finally {
            fileDescriptor = null
        }
        try {
            context.unregisterReceiver(usbReceiver)
        } catch (_: IllegalArgumentException) {
            // Already unregistered
        }
        onDisconnected()
        Log.d("USB Close","USB got closed")
    }

    abstract fun onReceive(payload: ByteArray, length: Int)
    abstract fun onError(msg: String)
    abstract fun onConnected()
    abstract fun onDisconnected()
}
