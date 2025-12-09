// MyApp.kt
package com.example.secondarydisplay

import android.app.Application
import com.example.secondarydisplay.usb.UsbServiceManager

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
//        UsbServiceManager.initialize(this)
    }
}
