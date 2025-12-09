package com.example.alphasoft.model

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Handler
import android.os.IBinder

class TimerService : Service() {

    private val binder = TimerBinder()
    private val handler = Handler()
    private var startTime: Long = 0L
    private var isRunning = false
    private val updateInterval = 1000L

    var elapsedTime: Long = 0L
        private set



    override fun onBind(intent: Intent?): IBinder = binder

    inner class TimerBinder : Binder() {
        fun getService(): TimerService = this@TimerService
    }

    fun startTimer() {
        if (isRunning) return
        isRunning = true
        startTime = System.currentTimeMillis()
        handler.post(updateRunnable)
    }

    fun stopTimer() {
        isRunning = false
        handler.removeCallbacks(updateRunnable)
    }

    private val updateRunnable = object : Runnable {
        override fun run() {
            if (isRunning) {
                elapsedTime = System.currentTimeMillis() - startTime
                handler.postDelayed(this, updateInterval)
            }
        }
    }
}
