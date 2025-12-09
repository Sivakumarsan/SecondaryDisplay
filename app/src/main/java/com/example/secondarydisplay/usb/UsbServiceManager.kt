package com.example.secondarydisplay.usb

import android.app.Activity
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import com.example.secondarydisplay.AccessoryCommunicator
import com.example.secondarydisplay.SyncActivity
import com.example.secondarydisplay.view.UserActivity

object UsbServiceManager {
    private var listener: UsbMessageListener? = null
    const val UART_TAG = "UART:"
    var communicator: AccessoryCommunicator? = null
        private set

    /** Flag to control whether UART data should be accepted */
    private var acceptUartData: Boolean = false
    private var isUsbReceivingMode = false
    private var usbMessageHandler: ((String) -> Unit)? = null
    private var uartMessageHandler: ((String) -> Unit)? = null

    /** Called from SyncActivity */
    fun disableUartReception() {
        acceptUartData = false
        Log.d("USB_SINGLETON", "UART reception disabled")
    }

    /** Called from UserActivity */
    fun enableUartReception() {
        acceptUartData = true
        Log.d("USB_SINGLETON", "UART reception enabled")
    }

    fun initialize(activity: Activity) {
        /*if (communicator == null) {
            communicator = object : AccessoryCommunicator(activity.applicationContext) {

                override fun onReceive(payload: ByteArray, length: Int) {
                    if (length <= 0) return
                    val data = String(payload, 0, length, Charsets.UTF_8)
                    Log.d("USB_RECEIVER", "Received: $data")

                    if (activity is UserActivity) {
                        activity.parseUartData(data, activity)
                    }
                }

                override fun onError(msg: String) {
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(activity, "USB Error: $msg", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onConnected() {
                    Handler(Looper.getMainLooper()).post {
                        val formattedData = byteArrayOf(2, 1, 0)
                        Log.d("USB_DEBUG", "Sending formatted data: ${formattedData.joinToString()}")
                        communicator?.send(formattedData)
                        Toast.makeText(activity, "USB Connected", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onDisconnected() {
                    Handler(Looper.getMainLooper()).post {
                        val formattedData = byteArrayOf(2, 2, 0)
                        Log.d("USB_DEBUG", "Sending formatted data: ${formattedData.joinToString()}")
                        communicator?.send(formattedData)
                        Toast.makeText(activity, "USB Disconnected", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }*/

        communicator?.closeAccessory()  // clean up old one
        communicator = object : AccessoryCommunicator(activity.applicationContext) {

            override fun onReceive(payload: ByteArray, length: Int) {
                if (length <= 0) return
                val data = String(payload, 0, length, Charsets.UTF_8)
                Log.d("USB_RECEIVER", "Received: $data")

                /*if (activity is UserActivity) {
                    activity.parseUartData(data, activity)  // ✅ this now refers to new activity
                }*/
                /*else if (activity is SyncActivity) {
                    activity.handleUsbMessage(data, activity)  // ✅ this now refers to new activity
                }*/

                if (isUsbReceivingMode) {
                    usbMessageHandler?.invoke(data)
                } else if (acceptUartData) {
                    uartMessageHandler?.invoke(data)
                } else {
                    Log.w("USB_RECEIVER", "Data received but no handler active.")
                }
            }

            override fun onError(msg: String) {
                Handler(Looper.getMainLooper()).post {
//                    Toast.makeText(activity, "USB Error: $msg", Toast.LENGTH_SHORT).show()
                    Log.e("USB Error:","$msg")
                }
            }

            override fun onConnected() {
                Handler(Looper.getMainLooper()).post {
                    if(activity is UserActivity) {
                        val formattedData = byteArrayOf(2, 1, 0)
                        Log.d(
                            "USB_DEBUG",
                            "Sending formatted data: ${formattedData.joinToString()}"
                        )
                        communicator?.send(formattedData)
                    }
//                    Toast.makeText(activity, "USB Connected", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onDisconnected() {
                Handler(Looper.getMainLooper()).post {
                    val formattedData = byteArrayOf(2, 2, 0)
                    Log.d("USB_DEBUG", "Sending formatted data: ${formattedData.joinToString()}")
                    communicator?.send(formattedData)
//                    Toast.makeText(activity, "USB Disconnected", Toast.LENGTH_SHORT).show()
                    Log.d("USB Status:","USB Disconnected")

                }
            }
        }

    }

    /*fun initialize(application: Application) {
        if (communicator == null) {
            communicator = object : AccessoryCommunicator(application.applicationContext) {

                override fun onReceive(payload: ByteArray, length: Int) {
                    if (length <= 0) return
                    val data = String(payload, 0, length, Charsets.UTF_8)
                    Log.d("USB_RECEIVER", "Received: $data")

                    // Optional: broadcast or use EventBus/LiveData for decoupling
                }

                override fun onError(msg: String) {
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(application, "USB Error: $msg", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onConnected() {
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(application, "USB Connected", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onDisconnected() {
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(application, "USB Disconnected", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }*/

    fun setUsbReceivingHandler(handler: (String) -> Unit) {
        usbMessageHandler = handler
        isUsbReceivingMode = true
        Log.d("USB_RECEIVER", "USB receiving mode enabled.")
    }

    fun clearUsbReceivingHandler() {
        usbMessageHandler = null
        isUsbReceivingMode = false
        Log.d("USB_RECEIVER", "USB receiving mode disabled.")
    }

    fun setUartReceivingHandler(handler: (String) -> Unit) {
        uartMessageHandler = handler
    }


    interface UsbMessageListener {
        fun onUsbMessage(message: String)
    }

    fun setUsbMessageListener(l: UsbMessageListener) {
        listener = l
    }

}
