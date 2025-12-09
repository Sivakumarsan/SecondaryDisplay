package com.example.secondarydisplay

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.ui.graphics.Color
import androidx.transition.Visibility
import com.example.secondarydisplay.databinding.ActivityBaseBinding
import java.text.SimpleDateFormat
import java.util.*

open class BaseActivity : AppCompatActivity() {
    lateinit var dateTimeTextView: TextView
    private val handler = Handler()
    private var timeUpdater: Runnable? = null
    private lateinit var textView: TextView
    private lateinit var binding: ActivityBaseBinding // Lateinit property
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_base) // Base layout with a dateTimeTextView
        binding = ActivityBaseBinding.inflate(layoutInflater)
        setContentView(binding.root)
//        dateTimeTextView = findViewById(R.id.dateTimeTextView) // Find the DateTime TextView

        hideSystemBars()
        setupGlobalFocusChangeListener()
        // Listen for UI visibility changes to reapply immersive mode if needed
        window.decorView.setOnSystemUiVisibilityChangeListener { visibility ->
            if (visibility and View.SYSTEM_UI_FLAG_FULLSCREEN == 0) {
                hideSystemBars()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        hideSystemBars() // Reapply immersive mode on resume
        setupGlobalFocusChangeListener()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Stop updating time to avoid memory leaks
        timeUpdater?.let { handler.removeCallbacks(it) }
    }

    private fun hideSystemBars() {
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                )
    }

    // Method to start updating the time every second
    protected fun startUpdatingTime() {
        timeUpdater = object : Runnable {
            override fun run() {
                // Get the current time and date
                val sdf = SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss", Locale.getDefault())
                val currentTime = sdf.format(Date())

                // Set the time to the TextView
                dateTimeTextView.text = currentTime

                // Repeat this runnable code every second (1000ms)
                handler.postDelayed(this, 1000)
            }
        }
        // Start the timeUpdater runnable
        handler.post(timeUpdater!!)
    }
    /*override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (v != null) {
                val location = IntArray(2)
                v.getLocationOnScreen(location)
                val x = event.rawX + v.left - location[0]
                val y = event.rawY + v.top - location[1]

                if (x < 0 || x > v.width || y < 0 || y > v.height) {
                    // Hide the keyboard
                    hideKeyboard()
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }*/
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (v is EditText) {
                val location = IntArray(2)
                v.getLocationOnScreen(location)
                val x = event.rawX + v.left - location[0]
                val y = event.rawY + v.top - location[1]

                if (x < 0 || x > v.width || y < 0 || y > v.height) {
                    // Hide the keyboard
                    hideKeyboard()

                    // ✅ Remove focus from all EditText fields
                    v.clearFocus()
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }

    fun setupGlobalFocusChangeListener() {
        val rootView = window.decorView.rootView as ViewGroup

        // Recursively find all EditText fields and set focus listener
        fun setFocusListener(viewGroup: ViewGroup) {
            for (i in 0 until viewGroup.childCount) {
                val child = viewGroup.getChildAt(i)
                if (child is EditText) {
                    child.setOnFocusChangeListener { v, hasFocus ->
                        if (hasFocus) {
                            (v as EditText).isCursorVisible = true // ✅ Re-enable cursor when focused
                        } else {
                            (v as EditText).isCursorVisible = false // ❌ Hide cursor when focus is lost
                        }
                    }
                } else if (child is ViewGroup) {
                    setFocusListener(child) // Recursively check nested views
                }
            }
        }

        setFocusListener(rootView)
    }

    private fun hideKeyboard() {
        val view = currentFocus // Get the currently focused view
        if (view != null) {
            val imm = getSystemService(InputMethodManager::class.java)
            imm?.hideSoftInputFromWindow(view.windowToken, InputMethodManager.HIDE_NOT_ALWAYS)
        }
    }

    // Method to start updating the date and time
    protected fun startUpdatingDateTime(dateTimeTextView: TextView) {
        timeUpdater = object : Runnable {
            override fun run() {
                // Get the current time and date
                val currentTime = SimpleDateFormat("EEE, d MMM yyyy HH:mm:ss", Locale.getDefault()).format(Date())

                // Set the time to the TextView
                dateTimeTextView.text = currentTime

                // Repeat this runnable code every second (1000ms)
                handler.postDelayed(this, 1000)
            }
        }
        // Start the timeUpdater runnable
        handler.post(timeUpdater!!)
    }

}