package com.example.secondarydisplay

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.util.Log
import android.util.TypedValue
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.example.secondarydisplay.databinding.ActivityChatBinding
import com.example.secondarydisplay.viewmodel.SharedViewModel
import com.google.android.material.switchmaterial.SwitchMaterial
import org.json.JSONObject
import java.io.IOException
//import kotlin.coroutines.jvm.internal.CompletedContinuation.context

class ChatActivity : AppCompatActivity() {
    private var communicator: AccessoryCommunicator? = null
    private val sharedViewModel: SharedViewModel by viewModels()
    private lateinit var binding: ActivityChatBinding // Lateinit property

    private var startButtonTimer: CountDownTimer? = null
    private var startButtonClicked = false
    private var motorsReachedRpm = false

    //Initializing elements
    private lateinit var sourceRpm : EditText
    private lateinit var collimatorRpm : EditText
    private lateinit var heliumFlowRate : EditText
    private lateinit var fbrpm1TextView: TextView
    private lateinit var fbrpm2TextView: TextView
    private lateinit var fbmfcTextview: TextView
    private lateinit var fbshutterTextView: TextView
    private lateinit var irradiationState: TextView
    private lateinit var state:String
    private lateinit var debugTextView: TextView

    private lateinit var manualSpinner: Spinner
    private lateinit var mode: String
    private lateinit var exposuretime:TextView
    private var formattedTime: String = ""
    private lateinit var timeValue : String
    private lateinit var remainingtime:TextView
    private lateinit var operationaltime:TextView

    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var openButton: Button
    private lateinit var closeButton: Button
    private lateinit var setButton: Button
    private lateinit var modeSwitch: SwitchMaterial

    private lateinit var autoTurnOff: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

    communicator = object : AccessoryCommunicator(this@ChatActivity) {
            override fun onReceive(payload: ByteArray, length: Int) {
                val message = String(payload, 0, length)
                debugTextView.text = message
                printLineToUI("host> " + String(payload, 0, length))
                parseUartData(message,this)
            }

            override fun onError(msg: String) {
                printLineToUI("notify$msg")
            }

            override fun onConnected() {
                printLineToUI("connected")
            }

            override fun onDisconnected() {
                printLineToUI("disconnected")
            }
        }


        // Assigning elements
        sourceRpm = binding.sendText1
        collimatorRpm = binding.sendText2
        heliumFlowRate = binding.sendText3

        fbrpm1TextView = binding.receiveText1
        fbrpm2TextView = binding.receiveText2
        fbmfcTextview = binding.receiveText3
        fbshutterTextView = binding.shutterstate
        irradiationState = binding.irradiationState

        manualSpinner = binding.manualSpinner
        exposuretime = binding.setautotimeset2
        remainingtime = binding.remainingtimeset2
        operationaltime = binding.operationaltime2

        startButton = binding.irradiationStartButton
        stopButton = binding.irradiationStopButton
        openButton = binding.openButton
        closeButton = binding.closeButton
        setButton = binding.setButton
        modeSwitch = binding.modeSwitch
        autoTurnOff = binding.autoTurnOff

        debugTextView = binding.debugTextView

        stopButton.isEnabled = true
        openButton.isEnabled = true
        closeButton.isEnabled = true

        // Observe UART data and update UI
        sharedViewModel.uartData.observe(this) { extractedValues ->
            debugTextView.text = "triggered:\n$extractedValues"
            fbrpm1TextView.text = extractedValues["01"] ?: "0"//"N/A"
            fbrpm2TextView.text = extractedValues["02"] ?: "0"//"N/A"
            state = extractedValues["03"] ?: "N/A"
            if(state == "0"){
                fbshutterTextView.text = "Opened"
            }
            else if(state == "1"){
                fbshutterTextView.text = "Closed"
            }
            else{
                fbshutterTextView.text = "N/A"
            }
            fbmfcTextview.text = extractedValues["04"] ?: "0"//"N/A"


            val rpm1Value = fbrpm1TextView.text.toString().toIntOrNull() ?: 0
            val rpm2Value = fbrpm2TextView.text.toString().toIntOrNull() ?: 0
//            checkMotorStatus(rpm1Value, rpm2Value)
        }



        startButton.setOnClickListener {
//            showProceedDialog()
            val username = sourceRpm.text.toString()
            val password = collimatorRpm.text.toString()
            val isAdmin = false
            sendLoginRequest(username,password,isAdmin)
        }
        stopButton.setOnClickListener{
            val stopData = "0001550"
            // Show confirmation dialog
            val dialog = AlertDialog.Builder(this)
                .setTitle("Confirm Action")
                .setMessage("Are you sure you want to stop the system?")
                .setPositiveButton("Yes", null) // We'll override later
                .setNegativeButton("No", null)
                .create()

            dialog.setOnShowListener {
                // Customize title
                val titleId = this.resources.getIdentifier("alertTitle", "id", "android")
                dialog.findViewById<TextView>(titleId)?.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
                }

                // Customize message
                dialog.findViewById<TextView>(android.R.id.message)?.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
                }

                // Customize buttons
                val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

                positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
                negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)

                positiveButton.setTextColor(ContextCompat.getColor(this, R.color.lavendar))
                negativeButton.setTextColor(Color.RED)

                // Set positive button click manually
                positiveButton.setOnClickListener {
                    val stopData = "0001550"
                    sendString(stopData)
//                    stopsystem()
//                    setButtonStates(openButton, closeButton, false, false)

                    dialog.dismiss()
                }
                // Negative button dismiss already handled
            }
            dialog.show()
        }

        openButton.setOnClickListener {
            val openData = "0001331"
            sendString(openData)
//            if (!isTimerRunning) {
//                            startTimer()
//                        }

//            setButtonStates(openButton, closeButton, false, true)
        }

        closeButton.setOnClickListener {
//            setButtonStates(openButton, closeButton, false, false)
//            stopIrradiation()

            val closeData = "0001330"
            sendString(closeData)
        }
        binding.sendButton.setOnClickListener {
            val inputString = binding.inputEdittext.text.toString()
            if (inputString.isNotEmpty()) {
                sendString(inputString)
                printLineToUI(getString(R.string.local_prompt) + inputString)
                binding.inputEdittext.setText("")
            } else {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show()
            }
        }

    }
    fun sendLoginRequest(username: String, password: String, isAdmin: Boolean) {
        val loginJson = JSONObject().apply {
            put("username", username)
            put("password", password)
            put("isAdmin", isAdmin)
        }

        val jsonData = loginJson.toString().toByteArray()

        val activityId: Byte = 1
        val functionId: Byte = 1

        val formattedData = ByteArray(2 + jsonData.size)
        formattedData[0] = activityId
        formattedData[1] = functionId
        System.arraycopy(jsonData, 0, formattedData, 2, jsonData.size)

        communicator?.send(formattedData)
    }


    protected fun printLineToUI(line: String) {
        runOnUiThread {
            binding.contentText.text = binding.contentText.text.toString() + "\n" + line
        }
    }
    private fun showProceedDialog() {
        val title = SpannableString("Confirm Action").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val message = SpannableString("Are you sure you want to proceed?").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Yes") { _, _ ->
//                experimentIssues.clear()
//                activityCallback?.disableButton()
                sendRpmValues(sourceRpm.text.toString(), collimatorRpm.text.toString())

                Handler(Looper.getMainLooper()).postDelayed({
                    val startData = "0001551"
                    sendString(startData)

                }, 1000)

                startButton.isEnabled = false
                                startButtonClicked = true
                                motorsReachedRpm = false
                                setButton.isEnabled = false
                                stopButton.isEnabled = false


                fbrpm1TextView.backgroundTintList = ColorStateList.valueOf(Color.GREEN)
                fbrpm2TextView.backgroundTintList = ColorStateList.valueOf(Color.GREEN)
                startButtonTimer?.cancel()
                startButtonTimer = object : CountDownTimer(60000, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        // Optional: show timer countdown
                    }

                    override fun onFinish() {
//                        if (!motorsReachedRpm) {
                        stopButton.isEnabled = true
                        setButton.isEnabled = true
//                            activityCallback?.enableButton()
//                            startButtonClicked = false
//                            Toast.makeText(requireContext(), "Motors did not reach optimal RPM. Try again.", Toast.LENGTH_SHORT).show()
//                        }
                    }
                }.start()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                setTextColor(Color.parseColor("#272643"))
                textSize = 25f
            }
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.apply {
                setTextColor(Color.RED)
                textSize = 25f
            }
        }

        dialog.show()
    }
    private fun sendRpmValues(rpm1: String, rpm2: String) {
//        val binding = _binding ?: run {
//            Log.e("SettingsFragment", "Attempt to use uninitialized binding.")
//            return
//        }

        try {
            val addresses = arrayOf("01", "02")
            val values = arrayOf(rpm1, rpm2)

            val dataBuilder = StringBuilder()
            var totalDataLength = 0

            for (i in addresses.indices) {
                val address = addresses[i]
                val value = values[i]
                val sizeOfData = String.format("%02d", value.length)

                dataBuilder.append(address).append(sizeOfData).append(value)
                totalDataLength += 4 + value.length
            }

            val totalDataLengthStr = String.format("%04d", totalDataLength)
            val command = "82"
            val dataToSend = totalDataLengthStr + command + dataBuilder.toString()

            sendString(dataToSend)

        } catch (e: IOException) {
            Log.e("UART", "Error sending RPM values", e)
        }
    }

    private fun sendTimeValue(time: String, mode: String) {
//        val binding = _binding ?: run {
//            Log.e("SettingsFragment", "Attempt to use uninitialized binding.")
//            return
//        }

        try {
            val address = "03"
            var value: String

            value = if (mode == "Auto") {
                if (time.isBlank() || !time.contains(":")) {
                    Log.e("UART", "Invalid or empty time string: $time")
                    return
                }

                val timeParts = time.split(":")
                if (timeParts.size != 3) {
                    Log.e("UART", "Time format must be HH:MM:SS but was: $time")
                    return
                }

                val hours = timeParts[0].toIntOrNull()
                val minutes = timeParts[1].toIntOrNull()
                val seconds = timeParts[2].toIntOrNull()

                if (hours == null || minutes == null || seconds == null) {
                    Log.e("UART", "Invalid numeric values in time string: $time")
                    return
                }

                val totalSeconds = (hours * 3600) + (minutes * 60) + seconds
                totalSeconds.toString()
            } else {
                "0"
            }

            val sizeOfData = String.format("%02d", value.length)
            val dataBuilder = StringBuilder()
                .append(address).append(sizeOfData).append(value)

            val totalDataLength = 4 + value.length
            val totalDataLengthStr = String.format("%04d", totalDataLength)
            val command = "82"
            val dataToSend = totalDataLengthStr + command + dataBuilder.toString()

            sendString(dataToSend)

        } catch (e: IOException) {
            Log.e("UART", "Error sending time value", e)
        }
    }

/*private fun parseUartData(data: String, activity: AccessoryCommunicator) {
        try {
            var index = 0
            val extractedValues: MutableMap<String, String> = HashMap()

            while (index < data.length) {
                if (index + 3 > data.length) {
                    Log.e("UARTParser", "Unexpected end of data at index $index")
                    break // Prevent accessing non-existing characters
                }

                val identifier =
                    data.substring(index, index + 2) // Extract identifier (01, 02, 03, 04)

                var length: Int
                try {
                    length = data.substring(index + 2, index + 3).toInt() // Extract length
                } catch (e: NumberFormatException) {
                    Log.e("UARTParser", "Invalid length format at index $index")
                    break // Stop processing if length is not a valid number
                }

                if (index + 3 + length > data.length) {
                    Log.e(
                        "UARTParser",
                        "Data string too short for expected length at index " + index +
                                ". Expected length: " + length + ", Available: " + (data.length - index - 3)
                    )
                    break // Stop if the expected value length is greater than available data
                }

                val value = data.substring(index + 3, index + 3 + length) // Extract value
                extractedValues[identifier] = value // Store in map

                index += 3 + length // Move to the next identifier
            }

            // Update ViewModel with parsed data
//            SharedViewModel sharedViewModel = new ViewModelProvider((UserActivity) activity).get(SharedViewModel.class);
            val sharedViewModel: SharedViewModel = ViewModelProvider(
                (activity as ViewModelStoreOwner)!!
            ).get(SharedViewModel::class.java)

            sharedViewModel.updateData(extractedValues)

            Log.d("UARTParser", "Parsed Data: $extractedValues")
        } catch (e: Exception) {
            Log.e("UARTParser", "Error parsing UART data: " + e.message)
        }
    }*/

    /*private fun parseUartData(data: String, activity: AccessoryCommunicator) {
        try {
            var index = 0
            val extractedValues: MutableMap<String, String> = HashMap()

            while (index < data.length) {
                if (index + 3 > data.length) {
                    Log.e("UARTParser", "Unexpected end of data at index $index")
                    break
                }

                val identifier = data.substring(index, index + 2)
                val length = try {
                    data.substring(index + 2, index + 3).toInt()
                } catch (e: NumberFormatException) {
                    Log.e("UARTParser", "Invalid length format at index $index")
                    break
                }

                if (index + 3 + length > data.length) {
                    Log.e("UARTParser", "Data string too short for expected length at index $index")
                    break
                }

                val value = data.substring(index + 3, index + 3 + length)
                extractedValues[identifier] = value
                index += 3 + length
            }

            // UI update must run on the UI thread
            (activity as Activity).runOnUiThread {
                val chatActivity = activity as ChatActivity

                chatActivity.fbrpm1TextView.text = extractedValues["01"] ?: "0"
                chatActivity.fbrpm2TextView.text = extractedValues["02"] ?: "0"

                val shutterState = extractedValues["03"]
                chatActivity.fbshutterTextView.text = when (shutterState) {
                    "0" -> "Opened"
                    "1" -> "Closed"
                    else -> "N/A"
                }

                chatActivity.fbmfcTextview.text = extractedValues["04"] ?: "0"
            }

            Log.d("UARTParser", "Parsed and updated UI: $extractedValues")

        } catch (e: Exception) {
            Log.e("UARTParser", "Error parsing UART data: ${e.message}", e)
        }
    }*/

    private fun parseUartData(data: String, activity: AccessoryCommunicator) {
        try {
            var index = 0
            val extractedValues: MutableMap<String, String> = HashMap()

            // 1. Loop through the string
            while (index < data.length) {
                // Safety Check: Need at least 3 chars (2 for ID + 1 for Length)
                // Header is now 3 chars long (e.g., "01" + "4")
                if (index + 3 > data.length) {
                    Log.e("UARTParser", "Unexpected end of data at index $index")
                    break
                }

                // 2. Extract Identifier (2 chars)
                val identifier = data.substring(index, index + 2)

                // 3. Extract Length (1 char)
                // Matches C code's "%d" (single digit for standard lengths)
                val length = try {
                    data.substring(index + 2, index + 3).toInt()
                } catch (e: NumberFormatException) {
                    Log.e("UARTParser", "Invalid length format at index $index")
                    break
                }

                // 4. Safety Check: Do we have the full Value?
                if (index + 3 + length > data.length) {
                    Log.e("UARTParser", "Data string too short at index $index. Expected $length chars.")
                    break
                }

                // 5. Extract Value
                val value = data.substring(index + 3, index + 3 + length)
                extractedValues[identifier] = value

                // 6. Move Index (2 ID + 1 Len + Value Length)
                index += 3 + length
            }

            // 7. Update ViewModel
            val sharedViewModel: SharedViewModel = ViewModelProvider(
                (activity as ViewModelStoreOwner)
            ).get(SharedViewModel::class.java)

            sharedViewModel.updateData(extractedValues)

            // 8. Update UI on Main Thread
            (activity as Activity).runOnUiThread {
                // Safe cast to ChatActivity to access specific UI elements
                if (activity is Activity) {
                    val chatActivity = activity as ChatActivity
                    activity.fbrpm1TextView.text = extractedValues["01"] ?: "0"
                    activity.fbrpm2TextView.text = extractedValues["02"] ?: "0"

                    // Handle Shutter (03)
                    val shutterState = extractedValues["03"]
                    activity.fbshutterTextView.text = when (shutterState) {
                        "0" -> "Opened"
                        "1" -> "Closed"
                        else -> "N/A"
                    }

                    // Handle MFC (04)
                    activity.fbmfcTextview.text = extractedValues["04"] ?: "0"

                    // --- NEW: Handle Last Command (05) ---
                    if (extractedValues.containsKey("05")) {
                        val lastCmd = extractedValues["05"]
                        // You can display this wherever you need, or just log it
                        Log.d("UARTParser", "Last Command Feedback: $lastCmd")
                        // Example: activity.debugTextView.text = "Last Cmd: $lastCmd"
                    }
                }
            }

            Log.d("UARTParser", "Parsed and updated UI: $extractedValues")

        } catch (e: Exception) {
            Log.e("UARTParser", "Error parsing UART data: ${e.message}", e)
        }
    }

    fun sendString(string: String) {
        communicator!!.send(string.toByteArray())
    }
}
/*
package com.example.secondarydisplay

import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.util.Log
import android.util.TypedValue
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.example.secondarydisplay.databinding.ActivityChatBinding
import com.example.secondarydisplay.viewmodel.SharedViewModel
import com.google.android.material.switchmaterial.SwitchMaterial
import org.json.JSONObject
import java.io.IOException

class ChatActivity : AppCompatActivity() {
    private var communicator: AccessoryCommunicator? = null
    private val sharedViewModel: SharedViewModel by viewModels()
    private lateinit var binding: ActivityChatBinding

    // 1. Persistent Buffer for Data Fragmentation
    private val dataAccumulator = StringBuilder()

    private var startButtonTimer: CountDownTimer? = null
    private var startButtonClicked = false
    private var motorsReachedRpm = false

    //Initializing elements
    private lateinit var sourceRpm : EditText
    private lateinit var collimatorRpm : EditText
    private lateinit var heliumFlowRate : EditText
    private lateinit var fbrpm1TextView: TextView
    private lateinit var fbrpm2TextView: TextView
    private lateinit var fbmfcTextview: TextView
    private lateinit var fbshutterTextView: TextView
    private lateinit var irradiationState: TextView
    private lateinit var state:String
    private lateinit var debugTextView: TextView

    private lateinit var manualSpinner: Spinner
    private lateinit var mode: String
    private lateinit var exposuretime:TextView
    private var formattedTime: String = ""
    private lateinit var timeValue : String
    private lateinit var remainingtime:TextView
    private lateinit var operationaltime:TextView

    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var openButton: Button
    private lateinit var closeButton: Button
    private lateinit var setButton: Button
    private lateinit var modeSwitch: SwitchMaterial

    private lateinit var autoTurnOff: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 2. Updated Communicator Implementation
// Explicitly pass the Activity Context
        communicator = object : AccessoryCommunicator(this@ChatActivity) {
            override fun onReceive(payload: ByteArray, length: Int) {
                val chunk = String(payload, 0, length)

                // Synchronize to ensure thread safety when modifying the buffer
                synchronized(dataAccumulator) {
                    dataAccumulator.append(chunk)

                    // Log raw chunk for debugging
                    printLineToUI("Rx Chunk: $chunk")

                    // Attempt to process the buffer
                    processBufferedData()
                }
            }

            override fun onError(msg: String) {
                printLineToUI("notify: $msg")
            }

            override fun onConnected() {
                printLineToUI("connected")
            }

            override fun onDisconnected() {
                printLineToUI("disconnected")
            }
        }

        // Assigning elements
        sourceRpm = binding.sendText1
        collimatorRpm = binding.sendText2
        heliumFlowRate = binding.sendText3

        fbrpm1TextView = binding.receiveText1
        fbrpm2TextView = binding.receiveText2
        fbmfcTextview = binding.receiveText3
        fbshutterTextView = binding.shutterstate
        irradiationState = binding.irradiationState

        manualSpinner = binding.manualSpinner
        exposuretime = binding.setautotimeset2
        remainingtime = binding.remainingtimeset2
        operationaltime = binding.operationaltime2

        startButton = binding.irradiationStartButton
        stopButton = binding.irradiationStopButton
        openButton = binding.openButton
        closeButton = binding.closeButton
        setButton = binding.setButton
        modeSwitch = binding.modeSwitch
        autoTurnOff = binding.autoTurnOff

        debugTextView = binding.debugTextView

        stopButton.isEnabled = true
        openButton.isEnabled = true
        closeButton.isEnabled = true

        // Note: Since we are processing data directly in onReceive now,
        // the SharedViewModel observer below is redundant for incoming data,
        // but kept here if you use it for other logic.
        sharedViewModel.uartData.observe(this) { extractedValues ->
            // Optional: You can keep this if you update SharedViewModel elsewhere
        }

        startButton.setOnClickListener {
            val username = sourceRpm.text.toString()
            val password = collimatorRpm.text.toString()
            val isAdmin = false
            sendLoginRequest(username,password,isAdmin)
        }

        stopButton.setOnClickListener{
            val dialog = AlertDialog.Builder(this)
                .setTitle("Confirm Action")
                .setMessage("Are you sure you want to stop the system?")
                .setPositiveButton("Yes", null)
                .setNegativeButton("No", null)
                .create()

            dialog.setOnShowListener {
                val titleId = this.resources.getIdentifier("alertTitle", "id", "android")
                dialog.findViewById<TextView>(titleId)?.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
                }
                dialog.findViewById<TextView>(android.R.id.message)?.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
                }

                val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

                positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
                negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)

                positiveButton.setTextColor(ContextCompat.getColor(this, R.color.lavendar))
                negativeButton.setTextColor(Color.RED)

                positiveButton.setOnClickListener {
                    val stopData = "0001550"
                    sendString(stopData)
                    dialog.dismiss()
                }
            }
            dialog.show()
        }

        openButton.setOnClickListener {
            val openData = "0001331"
            sendString(openData)
        }

        closeButton.setOnClickListener {
            val closeData = "0001330"
            sendString(closeData)
        }

        binding.sendButton.setOnClickListener {
            val inputString = binding.inputEdittext.text.toString()
            if (inputString.isNotEmpty()) {
                sendString(inputString)
                printLineToUI(getString(R.string.local_prompt) + inputString)
                binding.inputEdittext.setText("")
            } else {
                Toast.makeText(this, "Please enter a message", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 3. New Processing Logic handles Fragmentation
    private fun processBufferedData() {
        val extractedValues = HashMap<String, String>()
        var dataProcessed = false

        // Loop as long as we have at least 3 chars (ID:2 + Len:1)
        while (dataAccumulator.length >= 3) {

            // Check if the 3rd char (index 2) is a valid length digit
            if (!dataAccumulator[2].isDigit()) {
                // Corruption or misalignment: discard 1 char and try again
                dataAccumulator.deleteCharAt(0)
                continue
            }

            val length = Character.getNumericValue(dataAccumulator[2])
            val totalCommandSize = 2 + 1 + length // ID(2) + Len(1) + Value(length)

            // Check if the buffer has the full command
            if (dataAccumulator.length >= totalCommandSize) {
                val identifier = dataAccumulator.substring(0, 2)
                val value = dataAccumulator.substring(3, 3 + length)

                extractedValues[identifier] = value

                // Remove this command from buffer
                dataAccumulator.delete(0, totalCommandSize)
                dataProcessed = true
            } else {
                // Not enough data yet, wait for next chunk
                break
            }
        }

        if (dataProcessed) {
            updateUI(extractedValues)
        }
    }

    // 4. UI Update Logic (Includes handling for "05")
    private fun updateUI(extractedValues: Map<String, String>) {
        runOnUiThread {
            debugTextView.text = "Parsed: $extractedValues"

            // Update RPM 1
            if (extractedValues.containsKey("01")) {
                fbrpm1TextView.text = extractedValues["01"]
            }

            // Update RPM 2
            if (extractedValues.containsKey("02")) {
                fbrpm2TextView.text = extractedValues["02"]
            }

            // Update Shutter
            if (extractedValues.containsKey("03")) {
                state = extractedValues["03"] ?: "N/A"
                if(state == "0"){
                    fbshutterTextView.text = "Opened"
                } else if(state == "1"){
                    fbshutterTextView.text = "Closed"
                } else{
                    fbshutterTextView.text = "N/A"
                }
            }

            // Update MFC
            if (extractedValues.containsKey("04")) {
                fbmfcTextview.text = extractedValues["04"]
            }

            // Handle Bounce Back "05"
            if (extractedValues.containsKey("05")) {
                val bounceBackValue = extractedValues["05"]
                // You can store this, log it, or update a specific UI element
                Log.d("UART_BOUNCE", "Received Bounce Back: $bounceBackValue")
                printLineToUI("Bounce Back Received: $bounceBackValue")
            }
        }
    }

    fun sendLoginRequest(username: String, password: String, isAdmin: Boolean) {
        val loginJson = JSONObject().apply {
            put("username", username)
            put("password", password)
            put("isAdmin", isAdmin)
        }

        val jsonData = loginJson.toString().toByteArray()
        val activityId: Byte = 1
        val functionId: Byte = 1

        val formattedData = ByteArray(2 + jsonData.size)
        formattedData[0] = activityId
        formattedData[1] = functionId
        System.arraycopy(jsonData, 0, formattedData, 2, jsonData.size)

        communicator?.send(formattedData)
    }

    protected fun printLineToUI(line: String) {
        runOnUiThread {
            binding.contentText.text = binding.contentText.text.toString() + "\n" + line
        }
    }

    private fun sendRpmValues(rpm1: String, rpm2: String) {
        try {
            val addresses = arrayOf("01", "02")
            val values = arrayOf(rpm1, rpm2)

            val dataBuilder = StringBuilder()
            var totalDataLength = 0

            for (i in addresses.indices) {
                val address = addresses[i]
                val value = values[i]
                val sizeOfData = String.format("%02d", value.length)

                dataBuilder.append(address).append(sizeOfData).append(value)
                totalDataLength += 4 + value.length
            }

            val totalDataLengthStr = String.format("%04d", totalDataLength)
            val command = "82"
            val dataToSend = totalDataLengthStr + command + dataBuilder.toString()

            sendString(dataToSend)

        } catch (e: IOException) {
            Log.e("UART", "Error sending RPM values", e)
        }
    }

    private fun sendTimeValue(time: String, mode: String) {
        try {
            val address = "03"
            var value: String

            value = if (mode == "Auto") {
                if (time.isBlank() || !time.contains(":")) {
                    Log.e("UART", "Invalid or empty time string: $time")
                    return
                }

                val timeParts = time.split(":")
                if (timeParts.size != 3) {
                    Log.e("UART", "Time format must be HH:MM:SS but was: $time")
                    return
                }

                val hours = timeParts[0].toIntOrNull()
                val minutes = timeParts[1].toIntOrNull()
                val seconds = timeParts[2].toIntOrNull()

                if (hours == null || minutes == null || seconds == null) {
                    Log.e("UART", "Invalid numeric values in time string: $time")
                    return
                }

                val totalSeconds = (hours * 3600) + (minutes * 60) + seconds
                totalSeconds.toString()
            } else {
                "0"
            }

            val sizeOfData = String.format("%02d", value.length)
            val dataBuilder = StringBuilder()
                .append(address).append(sizeOfData).append(value)

            val totalDataLength = 4 + value.length
            val totalDataLengthStr = String.format("%04d", totalDataLength)
            val command = "82"
            val dataToSend = totalDataLengthStr + command + dataBuilder.toString()

            sendString(dataToSend)

        } catch (e: IOException) {
            Log.e("UART", "Error sending time value", e)
        }
    }

    fun sendString(string: String) {
        communicator?.send(string.toByteArray())
    }
}*/
