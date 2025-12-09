package com.example.secondarydisplay.view

import android.app.AlertDialog
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity.MODE_PRIVATE
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.alphasoft.viewmodel.TimerViewModel
import com.example.alphasoft.viewmodel.TimerViewModelFactory
import com.example.secondarydisplay.R
import com.example.secondarydisplay.SecureAdminPreferences
import com.example.secondarydisplay.databinding.FragmentTimerBinding
import com.example.secondarydisplay.model.TimerData
import com.example.secondarydisplay.usb.UsbServiceManager
import com.example.secondarydisplay.viewmodel.SharedViewModel
import java.io.IOException

class TimerFragment : Fragment() {

    private var _binding: FragmentTimerBinding? = null
    private val binding get() = _binding!!
    private lateinit var timerViewModel: TimerViewModel
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var sharedPreferences2: SharedPreferences
    private val sharedViewModel: SharedViewModel by activityViewModels()
    private lateinit var feedbackObserver: Observer<Map<String, String>>
    private lateinit var stopFeedbackObserver: Observer<Map<String, String>>
    private val handler = Handler()
    private var activityCallback: UserActivity? = null

    private var hours = 0
    private var minutes = 0
    private var seconds = 0
    private val PREFS_NAME = "AppPreferences"
    private val PREFS_NAME2 = "SystemSettingsPrefs"
    private val KEY_EDIT_TEXT_VALUE = "editTextValue"
    private val KEY_MASS_FLOW_RATE = "massFlowRate"
    private val KEY_FLOW_TIME =  "heliumFlowTime"
    private var isHeliumFlowStarted = false
    private var isHeliumStopped = false
//    private lateinit var uartManager: UARTManager
    private lateinit var timerTextView : TextView
    private lateinit var fbmfc : String

    private var isFlowHappening = false

    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is UserActivity) {
            activityCallback = context
        } else {
            throw RuntimeException("$context must be MainActivity")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTimerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val activity = requireActivity() as UserActivity
        // Initialize SharedPreferences
        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("isTimerCompleted", false).apply()
        sharedPreferences.edit().putBoolean("isTimerRunning", false).apply()

        // Retrieve saved value or use default
        sharedPreferences2 = requireContext().getSharedPreferences(PREFS_NAME2, Context.MODE_PRIVATE)
        val savedValue = sharedPreferences2.getString(KEY_MASS_FLOW_RATE, "0") ?: "0"
        val flowTime = sharedPreferences2.getString(KEY_FLOW_TIME,"0")?:"0"

        // Start observing UART data and update UI
        sharedViewModel.uartData.observe(viewLifecycleOwner) { extractedValues ->
            fbmfc = extractedValues["04"] ?: "N/A"
        }

        binding.sendText1.setText(savedValue)
//        updateTimeDisplay(savedValue)
        binding.timerTextView.setText(flowTime)
        activityCallback?.hideProgressbar()
        // Initialize UARTManager
/*        uartManager = UARTManager { data ->
            Log.d("UARTCallback", "Received: $data")
        }*/
//        activityCallback?.updateLoadingBar()

        /*val isOpened = uartManager.open("/dev/ttyS0", 115200)
        if (isOpened) {
            Log.d("TimerFragment", "UART connection opened successfully.")
        } else {
            Log.e("TimerFragment", "Failed to open UART connection.")
        }*/

        binding.sendText1.setOnClickListener{
            showConfirmationDialog()
        }

        // Initialize ViewModel
        val factory = TimerViewModelFactory(requireActivity().application)
        timerViewModel = ViewModelProvider(this, factory)[TimerViewModel::class.java]

        // Observe remaining time
        timerViewModel.remainingTime.observe(viewLifecycleOwner) { millisUntilFinished ->
            millisUntilFinished?.let { updateTimerUI(it) }
        }

        // Observe isRunning state
        timerViewModel.isRunning.observe(viewLifecycleOwner) { running ->
            binding.startButton.isEnabled = !running
            activityCallback?.setTimerStart(true)
        }

        // Observe isComplete state
        timerViewModel.isComplete.observe(viewLifecycleOwner) { complete ->
            if (complete) {
                binding.startButton.isEnabled = false
                activityCallback?.setTimerStatus(true)
                activityCallback?.setTimerStart(false)
                sharedPreferences.edit().putBoolean("isTimerRunning", false).apply()
                sharedPreferences.edit().putBoolean("isTimerCompleted", true).apply()
//                activityCallback?.updateLoadingBar()
            }
        }
        sharedViewModel.uartData.observe(viewLifecycleOwner) { extractedValues ->
//            binding.receiveText1.text = extractedValues["04"] ?: "0"//"N/A"
            val value = extractedValues["04"] ?: "0"
            binding.receiveText1.text = value
            isFlowHappening = value != "0"

            if (isFlowHappening) {
                sharedPreferences.edit()
                    .putBoolean("isflowStarted", true)
                    .apply()
                binding.stopButton.isEnabled = true
                binding.stopButton.visibility = View.VISIBLE
                binding.startButton.isEnabled = false
                binding.startButton.visibility = View.GONE
            } else {
                sharedPreferences.edit()
                    .putBoolean("isflowStarted", false)
                    .apply()
                binding.stopButton.isEnabled = false
                binding.stopButton.visibility = View.GONE
                binding.startButton.isEnabled = true
                binding.startButton.visibility = View.VISIBLE
            }
        }
        // Set up TextWatcher for EditText
        /*binding.sendText1.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                val inputText = s.toString()
                sharedPreferences.edit().putString(KEY_EDIT_TEXT_VALUE, inputText).apply()
//                updateTimeDisplay(inputText)
            }
        })*/
//        stopTimer()
        // Set button click listeners
        binding.setButton.setOnClickListener {
//            val inputText = binding.sendText1.text.toString()
//            val formattedMessage = createFormattedMessage(inputText)
//            (activity as? UserActivity)?.communicator?.send("00012".toByteArray())
            sendUartDataAsString("00012")
//            uartManager.send("00012")
//            val time = binding.timerTextView.text.toString().toIntOrNull() ?: 0
//            activityCallback?.startFillingAnimation(time)
        }

        binding.startButton.setOnClickListener {
                val input = binding.sendText1.text.toString()
                if (input.isNotEmpty()) {
                    val value = input.toIntOrNull()
                    if (value != null && value in 10..500) {
                        showstartPopup("Do you want to start the Helium flow?")
                    } else {
                        // Show an error message or handle the invalid input case
                        Toast.makeText(requireContext(), "Please enter a valid number between 10 and 500.", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    // Show an error message or handle the empty input case
                    Toast.makeText(requireContext(), "Please enter a valid number between 10 and 500.", Toast.LENGTH_SHORT).show()
                }
//            showstartPopup("Do you want to start the Helium flow?")
        }

        binding.stopButton.setOnClickListener{
            showstopPopup("Do you want to stop the Helium flow ?")
        }
        /*binding.sendText1.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val value = s.toString().toIntOrNull()
                if (value != null && (value < 10 || value > 500)) {
                    binding.sendText1.error = "Enter a value between 10 and 500"
                    binding.startButton.isEnabled= false
                }else{
                    binding.startButton.isEnabled= true
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })*/
    }

    /*private fun showConfirmationDialog() {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Confirm Change")
            .setMessage("Do you want to change the flow rate value?")
            .setPositiveButton("Yes", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            // Set title and message text sizes
            val titleView = dialog.findViewById<TextView>(resources.getIdentifier("alertTitle", "id", "android"))
            val messageView = dialog.findViewById<TextView>(android.R.id.message)
            titleView?.textSize = 25f
            messageView?.textSize = 25f

            // Buttons
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.textSize = 25f
            negativeButton.textSize = 25f

            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            negativeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))

            positiveButton.setOnClickListener {
                dialog.dismiss()
                showFlowRateInputDialog()
            }
        }

        dialog.show()
    }*/

    private fun showConfirmationDialog() {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Confirm Change")
            .setMessage("Do you want to change the flow rate value?")
            .setPositiveButton("Yes", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            // Title
            val titleView = dialog.findViewById<TextView>(
                resources.getIdentifier("alertTitle", "id", "android")
            )
            titleView?.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showConfirmationDialog_title_text_size)
            )

            // Message
            val messageView = dialog.findViewById<TextView>(android.R.id.message)
            messageView?.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showConfirmationDialog_message_text_size)
            )

            // Buttons
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showConfirmationDialog_button_text_size)
            )
            negativeButton.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showConfirmationDialog_button_text_size)
            )

            positiveButton.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.lavendar)
            )
            negativeButton.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.red)
            )

            // Handle click
            positiveButton.setOnClickListener {
                dialog.dismiss()
                showFlowRateInputDialog()
            }
        }

        dialog.show()
    }

    /*private fun showFlowRateInputDialog() {
        // Container layout with padding
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10) // left, top, right, bottom padding
        }

        // EditText inside container
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Enter flow rate (10-500)"
            textSize = 25f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        container.addView(input)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Enter Flow Rate")
            .setView(container)
            .setPositiveButton("Authenticate", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            // Set title text size
            val titleView = dialog.findViewById<TextView>(resources.getIdentifier("alertTitle", "id", "android"))
            titleView?.textSize = 25f

            // Get buttons
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            // Set button text size
            positiveButton.textSize = 25f
            negativeButton.textSize = 25f

            // Set button colors
            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            negativeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))

            // Manual click handler
            positiveButton.setOnClickListener {
                val flowValue = input.text.toString().toIntOrNull()
                if (flowValue != null && flowValue in 10..500) {
                    dialog.dismiss()
                    askPasswordAndAuthenticate(flowValue)
                } else {
                    Toast.makeText(requireContext(), "Please enter a valid flow rate between 10 and 500.", Toast.LENGTH_SHORT).show()
                    input.text.clear()
                    input.requestFocus()
                }
            }
        }

        dialog.show()
    }*/

    private fun showFlowRateInputDialog() {
        // Container layout with padding from dimens
        val container = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                resources.getDimensionPixelSize(R.dimen.showFlowRateInputDialog_padding_left),
                resources.getDimensionPixelSize(R.dimen.showFlowRateInputDialog_padding_top),
                resources.getDimensionPixelSize(R.dimen.showFlowRateInputDialog_padding_right),
                resources.getDimensionPixelSize(R.dimen.showFlowRateInputDialog_padding_bottom)
            )
        }

        // EditText inside container
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_NUMBER
            hint = "Enter flow rate (10-500)"
            setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showFlowRateInputDialog_edittext_text_size)
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
        }

        container.addView(input)

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Enter Flow Rate")
            .setView(container)
            .setPositiveButton("Authenticate", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            // Title
            val titleView = dialog.findViewById<TextView>(
                resources.getIdentifier("alertTitle", "id", "android")
            )
            titleView?.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showFlowRateInputDialog_title_text_size)
            )

            // Buttons
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showFlowRateInputDialog_button_text_size)
            )
            negativeButton.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showFlowRateInputDialog_button_text_size)
            )

            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            negativeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))

            // Manual click handler
            positiveButton.setOnClickListener {
                val flowValue = input.text.toString().toIntOrNull()
                if (flowValue != null && flowValue in 10..500) {
                    dialog.dismiss()
                    askPasswordAndAuthenticate(flowValue)
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Please enter a valid flow rate between 10 and 500.",
                        Toast.LENGTH_SHORT
                    ).show()
                    input.text.clear()
                    input.requestFocus()
                }
            }
        }

        dialog.show()
    }


    /*private fun askPasswordAndAuthenticate(flowRate: Int) {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            hint = "Enter authentication password"
            textSize = 25f
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val toggleView = ImageView(requireContext()).apply {
            setImageResource(R.drawable.ic_eye_closed)
            setPadding(20, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            setOnClickListener {
                if (input.inputType == (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                    input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    setImageResource(R.drawable.ic_eye_open)
                } else {
                    input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                    setImageResource(R.drawable.ic_eye_closed)
                }
                input.setSelection(input.text.length)
            }
        }

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(32, 16, 32, 16)
            addView(input)
            addView(toggleView)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Authentication Required")
            .setView(layout)
            .setPositiveButton("Authenticate", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            val titleView = dialog.findViewById<TextView>(resources.getIdentifier("alertTitle", "id", "android"))
            titleView?.textSize = 25f

            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            negativeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))

            positiveButton.textSize = 25f
            negativeButton.textSize = 25f

            positiveButton.setOnClickListener {
                val enteredPassword = input.text.toString()
                val correctPassword = SecureAdminPreferences.getAuthPassword(requireContext())

                if (enteredPassword == correctPassword) {
                    if (isFlowHappening) {
                        // First sendData immediately
                        sendData(flowRate.toString())

                        // Delay uartManager.send() by 1 second
                        Handler(Looper.getMainLooper()).postDelayed({
                            val data = "0001441"
//                            (activity as? UserActivity)?.communicator?.send(data.toByteArray())
                            sendUartDataAsString(data)
                        }, 1000) // 1000 ms = 1 second
                    }


                    // Update UI and SharedPreferences
                    binding.sendText1.setText(flowRate.toString())
                    sharedPreferences2.edit()
                        .putString(KEY_MASS_FLOW_RATE, flowRate.toString())
                        .apply()

                    Toast.makeText(requireContext(), "Flow rate updated", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(requireContext(), "Incorrect password. Please try again.", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    askPasswordAndAuthenticate(flowRate)
                }
            }
        }

        dialog.show()
    }*/

    private fun askPasswordAndAuthenticate(flowRate: Int) {
        val input = EditText(requireContext()).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            hint = "Enter authentication password"
            setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.askPasswordAndAuthenticate_edittext_text_size)
            )
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val toggleView = ImageView(requireContext()).apply {
            setImageResource(R.drawable.ic_eye_closed)
            setPadding(
                resources.getDimensionPixelSize(R.dimen.askPasswordAndAuthenticate_eye_padding_left),
                resources.getDimensionPixelSize(R.dimen.askPasswordAndAuthenticate_eye_padding_top),
                resources.getDimensionPixelSize(R.dimen.askPasswordAndAuthenticate_eye_padding_right),
                resources.getDimensionPixelSize(R.dimen.askPasswordAndAuthenticate_eye_padding_bottom)
            )
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            setOnClickListener {
                if (input.inputType == (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                    input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    setImageResource(R.drawable.ic_eye_open)
                } else {
                    input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                    setImageResource(R.drawable.ic_eye_closed)
                }
                input.setSelection(input.text.length)
            }
        }

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(
                resources.getDimensionPixelSize(R.dimen.askPasswordAndAuthenticate_layout_padding_left),
                resources.getDimensionPixelSize(R.dimen.askPasswordAndAuthenticate_layout_padding_top),
                resources.getDimensionPixelSize(R.dimen.askPasswordAndAuthenticate_layout_padding_right),
                resources.getDimensionPixelSize(R.dimen.askPasswordAndAuthenticate_layout_padding_bottom)
            )
            addView(input)
            addView(toggleView)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("Authentication Required")
            .setView(layout)
            .setPositiveButton("Authenticate", null)
            .setNegativeButton("Cancel", null)
            .create()

        dialog.setOnShowListener {
            val titleView = dialog.findViewById<TextView>(
                resources.getIdentifier("alertTitle", "id", "android")
            )
            titleView?.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.askPasswordAndAuthenticate_title_text_size)
            )

            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.askPasswordAndAuthenticate_button_text_size)
            )
            negativeButton.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.askPasswordAndAuthenticate_button_text_size)
            )

            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            negativeButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.red))

            positiveButton.setOnClickListener {
                val enteredPassword = input.text.toString()
                val correctPassword = SecureAdminPreferences.getAuthPassword(requireContext())

                if (enteredPassword == correctPassword) {
                    if (isFlowHappening) {
                        sendData(flowRate.toString())
                        Handler(Looper.getMainLooper()).postDelayed({
                            val data = "0001441"
                            sendUartDataAsString(data)
                        }, 1000)
                    }

                    binding.sendText1.setText(flowRate.toString())
                    sharedPreferences2.edit()
                        .putString(KEY_MASS_FLOW_RATE, flowRate.toString())
                        .apply()

                    Toast.makeText(requireContext(), "Flow rate updated", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                } else {
                    Toast.makeText(requireContext(), "Incorrect password. Please try again.", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                    askPasswordAndAuthenticate(flowRate)
                }
            }
        }

        dialog.show()
    }

    override fun onResume() {
        super.onResume()

        // Restore isRunning state when the fragment is visible again
        if (timerViewModel.isRunning.value == true) {
            binding.startButton.isEnabled = false
            activityCallback?.setTimerStart(true)
        }
//        activityCallback?.updateLoadingBar()
    }
    override fun onPause() {
        super.onPause()

        // Save the current running state before fragment is hidden
        timerViewModel.setTimerRunning(timerViewModel.isRunning.value == true)
    }

    private fun sendData(data: String) {
        val binding = _binding ?: run {
            Log.e("Timer Fragment", "Binding is null. Cannot send data.")
            return
        }

        try {
            // Define addresses for each field
            val address = "04"

            // Construct the data string with addresses, size of data, and values
            val dataBuilder = StringBuilder()
            var totalDataLength = 0

            val value = data
            val sizeOfData = String.format("%02d", value.length)
            dataBuilder.append(address).append(sizeOfData).append(value)

            // Update total data length
            totalDataLength += 4 + value.length // 2 for address + 2 for sizeOfData + length of value
            val totalDataLengthStr = String.format("%04d", totalDataLength)

            val command: String = "85"
            val dataToSend = totalDataLengthStr + command + dataBuilder.toString()

            // Send data via UART
//            (activity as? UserActivity)?.communicator?.send(dataToSend.toByteArray())
            sendUartDataAsString(dataToSend)
            Log.d("UART", "First data sent: $dataToSend")

            // Schedule sending of the second data after 1 second
           /* val handler = android.os.Handler(android.os.Looper.getMainLooper())
            handler.postDelayed({
                val secondDataToSend = "0001441"
                (activity as? UserActivity)?.uartManager?.send(secondDataToSend)
                Log.d("UART", "Second data sent: $secondDataToSend")
            }, 1000) // 1000 milliseconds = 1 second*/
        } catch (e: IOException) {
            Log.e("UART", "Error sending data", e)
        }
    }

    /*private fun updateTimeDisplay(input: String) {
        if (input.isEmpty()) {
            binding.timerTextView.text = "Please enter mass flow rate"
            return
        }
        val massFlowRate = input.toDoubleOrNull()
        if (massFlowRate != null && massFlowRate > 0) {
            val timeInHours = 293.244084 / massFlowRate
            val totalSeconds = (timeInHours * 3600).toInt()
            hours = totalSeconds / 3600
            minutes = (totalSeconds % 3600) / 60
            seconds = totalSeconds % 60
            binding.timerTextView.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)
        }
    }*/
    companion object {
        fun newInstance(): TimerFragment {
            return TimerFragment()
        }
    }
    private fun resetUI() {
        // Reset timer UI
        binding.timerTextView.text = "00:00:00"
        binding.progressBar.progress = 0

        // Enable start button, disable stop button
        binding.startButton.isEnabled = true
        binding.stopButton.isEnabled = false

        // Reset ViewModel values if needed
//        timerViewModel.resetTimer()

        // Update SharedPreferences to reset completion status
        val sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("isTimerCompleted", false).apply()

        Log.d("TimerActivity", "UI Reset Completed")
    }

    private fun startTimer() {
        sharedPreferences2 = requireContext().getSharedPreferences(PREFS_NAME2, Context.MODE_PRIVATE)
        sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPreferences.edit().putBoolean("isTimerRunning", true).apply()
        // ✅ Retrieve stored time from SharedPreferences
        val flowTime = sharedPreferences2.getString(KEY_FLOW_TIME, "00:00:00") ?: "00:00:00"

        // ✅ Convert HH:MM:SS string into hours, minutes, and seconds
        val timeParts = flowTime.split(":").map { it.toIntOrNull() ?: 0 }
        if (timeParts.size == 3) {
            hours = timeParts[0]
            minutes = timeParts[1]
            seconds = timeParts[2]
        }
        val totalTimeInMillis = TimerData(hours, minutes, seconds).toMilliseconds()
        if (totalTimeInMillis > 0) {
            binding.progressBar.visibility = View.VISIBLE
            binding.progressBar.max = (totalTimeInMillis / 1000).toInt()
            timerViewModel.startTimer(totalTimeInMillis)
        } else {
            Toast.makeText(requireContext(), "Please set a valid time!", Toast.LENGTH_SHORT).show()
        }
    }

    /*private fun updateTimerUI(millisUntilFinished: Long) {
        val timeData = TimerData.fromMilliseconds(millisUntilFinished)
        binding.timerTextView.text = String.format(
            "%02d:%02d:%02d", timeData.hours, timeData.minutes, timeData.seconds
        )

        val totalSeconds = (timerViewModel.getTotalTimeInMillis() / 1000).toInt()
        val secondsElapsed = ((totalSeconds * 1000L - millisUntilFinished) / 1000).toInt()
        activityCallback?.startFillingAnimation(secondsElapsed)
        sharedPreferences.edit().putInt("flushingTime",totalSeconds).apply()

        binding.progressBar.progress = secondsElapsed

        if (millisUntilFinished <= 0) {
            // Keep the UI in its finished state
            binding.timerTextView.text = "00:00:00"
            binding.progressBar.progress = binding.progressBar.max // Show complete progress
            //Toast.makeText(this, "Helium filled!", Toast.LENGTH_SHORT).show()
            Log.d("TimerActivity", "Helium filled: ${timerViewModel.isComplete.value}")

            // Update SharedPreference to indicate timer completion
            val sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
            sharedPreferences.edit().putBoolean("isTimerCompleted", true).apply()
            Log.d("TimerActivity","Shared preference: $sharedPreferences")
            // Ensure startButton stays disabled
            binding.startButton.isEnabled = false
        }
    }*/
    private fun updateTimerUI(millisUntilFinished: Long) {
        activity?.runOnUiThread {  // ✅ Ensure UI update happens on the main thread
            val timeData = TimerData.fromMilliseconds(millisUntilFinished)
            binding.timerTextView.text = String.format(
                "%02d:%02d:%02d", timeData.hours, timeData.minutes, timeData.seconds
            )

            val totalSeconds = (timerViewModel.getTotalTimeInMillis() / 1000).toInt()
            val secondsElapsed = ((totalSeconds * 1000L - millisUntilFinished) / 1000).toInt()
            activityCallback?.startFillingAnimation(secondsElapsed)
            sharedPreferences.edit().putInt("flushingTime", totalSeconds).apply()

            binding.progressBar.progress = secondsElapsed

            if (millisUntilFinished <= 0) {
                binding.timerTextView.text = "00:00:00"
                binding.progressBar.progress = binding.progressBar.max
                Log.d("TimerActivity", "Helium filled: ${timerViewModel.isComplete.value}")

                val sharedPreferences = requireContext().getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                sharedPreferences.edit().putBoolean("isTimerRunning", false).apply()
                sharedPreferences.edit().putBoolean("isTimerCompleted", true).apply()
                Log.d("TimerActivity","Shared preference: $sharedPreferences")

                binding.startButton.isEnabled = false
            }
        }
    }

    private fun createFormattedMessage(inputText: String): String {
        val commandCode = "82"
        val designatorCode = "04"
        val actualDataLength = inputText.length.toString().padStart(2, '0')
        val totalDataLength = (designatorCode.length + actualDataLength.length + inputText.length)
            .toString().padStart(4, '0')
        return "$totalDataLength$commandCode$designatorCode$actualDataLength$inputText"
    }
    private fun saveHeliumMFC(heliumMFC: String) {
        val sharedPreferences = requireActivity().getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val editor = sharedPreferences.edit()
        editor.putString("heliumMFC", heliumMFC)
        editor.apply()
    }

    /*private fun initiateTimer(){
        binding.startButton.isEnabled = false

        saveHeliumMFC(binding.sendText1.text.toString().trim())
//            binding.sendText1.isEnabled = false
        binding.sendText1.isEnabled = false
        binding.setButton.isEnabled = false
        isHeliumFlowStarted = true

        sendData(binding.sendText1.text.toString())

        // Add a 1-second delay before sending UART command
        Handler(Looper.getMainLooper()).postDelayed({
            uartManager.send("0001441")
        }, 1000) // 1000 milliseconds = 1 second

//        uartManager.startReading()
        startTimer()

        binding.startButton.visibility = View.GONE
        binding.stopButton.isEnabled = true
        binding.stopButton.visibility = View.VISIBLE
    }*/

    /*private fun initiateTimer() {
        binding.startButton.isEnabled = false

        saveHeliumMFC(binding.sendText1.text.toString().trim())
        binding.sendText1.isEnabled = false
        binding.setButton.isEnabled = false
        isHeliumFlowStarted = true

        sendData(binding.sendText1.text.toString())

        // Send UART command after a 1-second delay
        Handler(Looper.getMainLooper()).postDelayed({
            uartManager.send("0001441")
        }, 1000)

        val expectedValue = binding.sendText1.text.toString().toFloatOrNull() ?: return
        val lowerLimit = expectedValue * 0.8f  // -20%
        val upperLimit = expectedValue * 1.2f  // +20%

        // Observe feedback and start the timer when the value is in range
        sharedViewModel.uartData.observe(viewLifecycleOwner) { extractedValues ->
            val fbmfc = extractedValues["04"]?.toFloatOrNull() ?: return@observe

            if (fbmfc in lowerLimit..upperLimit) {
                startTimer() // Start the timer as soon as fbmfc is within range
                activityCallback?.setFlowStatus(true)

                // Update UI on the main thread
                requireActivity().runOnUiThread {
                    binding.startButton.visibility = View.GONE
                    binding.stopButton.isEnabled = true
                    binding.stopButton.visibility = View.VISIBLE
                }

                // Stop observing after detecting valid feedback
                sharedViewModel.uartData.removeObservers(viewLifecycleOwner)
            }
        }
    }*/


    private fun initiateTimer() {
        binding.startButton.isEnabled = false

        saveHeliumMFC(binding.sendText1.text.toString().trim())
//        binding.sendText1.isEnabled = false
        binding.setButton.isEnabled = false
        isHeliumFlowStarted = true

        sendData(binding.sendText1.text.toString())

//        uartManager.stopReading()

        // Send UART command after a 1-second delay
        Handler(Looper.getMainLooper()).postDelayed({
//            (activity as? UserActivity)?.communicator?.send("0001441".toByteArray())
            sendUartDataAsString("0001441")
//            uartManager.send("0001441")
        }, 100)

        val expectedValue = binding.sendText1.text.toString().toFloatOrNull() ?: return
        val lowerLimit = expectedValue * 0.5f  // -50%
        val upperLimit = expectedValue * 1.5f  // +50%

        val startTime = System.currentTimeMillis()
        var isFeedbackValid = false
        val feedbackCheckHandler = Handler(Looper.getMainLooper())

        // Define feedback observer as a variable
        feedbackObserver = Observer<Map<String, String>> { extractedValues ->
            val fbmfc = extractedValues["04"]?.toFloatOrNull() ?: return@Observer
            extractedValues["04"]?.let { Log.d("fbmfc", it) }

            if (fbmfc in lowerLimit..upperLimit) {
                isFeedbackValid = true
                startTimer() // Start the timer as soon as fbmfc is within range                // Update the override status in SharedPreferences
                sharedPreferences.edit().putBoolean("isOverride", false).apply()
                sharedPreferences.edit()
                    .putBoolean("isflowStarted",true)
                    .putBoolean("isFlowValid", true)
                    .putBoolean("isOverride", false)
                    .apply()
                activityCallback?.setFlowStatus(true)

                requireActivity().runOnUiThread {
                    binding.startButton.visibility = View.GONE
                    binding.stopButton.isEnabled = true
                    binding.stopButton.visibility = View.VISIBLE
                }

                // Stop checking & remove observer
                feedbackCheckHandler.removeCallbacksAndMessages(null)
                sharedViewModel.uartData.removeObserver(feedbackObserver)
            }
        }

        // Attach the observer
        sharedViewModel.uartData.observe(viewLifecycleOwner, feedbackObserver)

        // Start a 5-second timeout check
        feedbackCheckHandler.postDelayed({
            if (!isFeedbackValid) {
//                (activity as? UserActivity)?.communicator?.send("0001440".toByteArray())
                sendUartDataAsString("0001440")
//                    .send("0001440") // Stop signal uartManager
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Issue in Helium flow", Toast.LENGTH_SHORT).show()
                    sharedPreferences.edit()
                        .putBoolean("isFlowValid", false)
                        .apply()
                    binding.startButton.isEnabled = true
                    binding.startButton.visibility = View.VISIBLE
                    binding.stopButton.isEnabled = false
                    binding.stopButton.visibility = View.GONE
                }
                sharedViewModel.uartData.removeObserver(feedbackObserver) // Remove observer
            }
        }, 5000) // Timeout after 5 seconds
    }

    /*private fun stopTimer() {
        // Save the helium MFC value as "0" to indicate the stop
        saveHeliumMFC("0")

        // Send the stop signal to UART
        uartManager.send("0001440")

        // Set initial expected value to 0 (stop condition)
        val stopExpectedValue = 0f

        // Calculate the acceptable range (-20% to +20% of 0)
        val stopLowerLimit = stopExpectedValue - (stopExpectedValue * 0.2f)  // 0 - 20% of 0 = 0
        val stopUpperLimit = stopExpectedValue + (stopExpectedValue * 0.2f)  // 0 + 20% of 0 = 0

        // Allow feedback values within a small margin of error (e.g., -1 to 1, close to zero)
        val acceptableRangeLower = -1f  // Lower bound for acceptable values near zero
        val acceptableRangeUpper = 1f   // Upper bound for acceptable values near zero

        var isStopFeedbackValid = false
        val stopFeedbackHandler = Handler(Looper.getMainLooper())

        // Define the stop feedback observer
        stopFeedbackObserver = Observer<Map<String, String>> { extractedValues ->
            val fbmfc = extractedValues["04"]?.toFloatOrNull() ?: return@Observer

            // Log the received feedback for debugging
            extractedValues["04"]?.let { Log.d("Stop fbmfc", it) }

            // Check if the feedback value is within the acceptable range (-1 to 1, near zero)
            if (fbmfc in acceptableRangeLower..acceptableRangeUpper) {
                isStopFeedbackValid = true

                // Update shared preferences to mark the flow as stopped and invalid
                sharedPreferences.edit()
                    .putBoolean("isflowStarted", false)
                    .putBoolean("isFlowValid", false)
                    .putBoolean("isOverride", false)
                    .putBoolean("isTimerRunning", false)
                    .putBoolean("isTimerCompleted", false)
                    .apply()

                // Stop the timer and indicate helium stopped
                timerViewModel.stopTimer()
                activityCallback?.setHeliumStopped(true)

                // Reset the UI to reflect the stop action
                resetUI()

                // Update the UI to show the start button and hide the stop button
                requireActivity().runOnUiThread {
                    binding.stopButton.isEnabled = false
                    binding.stopButton.visibility = View.GONE
                    binding.startButton.isEnabled = true
                    binding.startButton.visibility = View.VISIBLE
                }

                // Stop the feedback check handler and remove the observer
                stopFeedbackHandler.removeCallbacksAndMessages(null)
                sharedViewModel.uartData.removeObserver(stopFeedbackObserver)
            }
        }

        // Attach the stop feedback observer
        sharedViewModel.uartData.observe(viewLifecycleOwner, stopFeedbackObserver)

        // Start a 5-second timeout check in case feedback is not valid
        stopFeedbackHandler.postDelayed({
            if (!isStopFeedbackValid) {
                uartManager.send("0001440")  // Send stop signal again

                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Issue in Helium flow", Toast.LENGTH_SHORT).show()

                    // Update shared preferences to reflect invalid flow
                    sharedPreferences.edit()
                        .putBoolean("isFlowValid", false)
                        .apply()

                    // Reset UI elements
                    binding.startButton.isEnabled = true
                    binding.startButton.visibility = View.VISIBLE
                    binding.stopButton.isEnabled = false
                    binding.stopButton.visibility = View.GONE
                }

                // Remove the observer if the feedback is invalid
                sharedViewModel.uartData.removeObserver(stopFeedbackObserver)
            }
        }, 5000) // Timeout after 5 seconds
    }*/

    private fun stopTimer() {
        // Save the helium MFC value as "0" to indicate the stop
        saveHeliumMFC("0")

        // Send the stop signal to UART
//        (activity as? UserActivity)?.communicator?.send("0001440".toByteArray())
        sendUartDataAsString("0001440")
//        uartManager.send("0001440")

        // Set expected stop condition
        val stopExpectedValue = 0f

        // Allow feedback values within a small margin of error near zero (-1 to +1)
        val acceptableRangeLower = -1f
        val acceptableRangeUpper = 1f

        var isStopFeedbackValid = false
        val stopFeedbackHandler = Handler(Looper.getMainLooper())

        // Define the stop feedback observer
        stopFeedbackObserver = Observer<Map<String, String>> { extractedValues ->
            val fbmfc = extractedValues["04"]?.toFloatOrNull() ?: return@Observer

            Log.d("Stop fbmfc", "Feedback MFC: $fbmfc")

            // Check if feedback value is within acceptable stop range
            if (fbmfc in acceptableRangeLower..acceptableRangeUpper) {
                isStopFeedbackValid = true

                // Update shared preferences: stopped and invalid
                sharedPreferences.edit()
                    .putBoolean("isflowStarted", false)
                    .putBoolean("isFlowValid", false)
                    .putBoolean("isOverride", false)
                    .putBoolean("isTimerRunning", false)
                    .putBoolean("isTimerCompleted", false)
                    .apply()

                // Stop timer and reset UI
                timerViewModel.stopTimer()
                activityCallback?.setHeliumStopped(true)
                resetUI()

                requireActivity().runOnUiThread {
                    binding.startButton.isEnabled = true
                    binding.startButton.visibility = View.VISIBLE
                    binding.stopButton.isEnabled = false
                    binding.stopButton.visibility = View.GONE
                }

                // Stop handler and observer
                stopFeedbackHandler.removeCallbacksAndMessages(null)
                sharedViewModel.uartData.removeObserver(stopFeedbackObserver)
            }
        }

        // Attach the stop feedback observer
        sharedViewModel.uartData.observe(viewLifecycleOwner, stopFeedbackObserver)

        // Start a 5-second timeout to recheck feedback
        stopFeedbackHandler.postDelayed({
            if (!isStopFeedbackValid) {
                // Retry sending stop signal
//                uartManager.send("0001440")
//                (activity as? UserActivity)?.communicator?.send("0001440".toByteArray())
                sendUartDataAsString("0001440")
                requireActivity().runOnUiThread {
                    Toast.makeText(requireContext(), "Issue in Helium flow. Retrying stop...", Toast.LENGTH_SHORT).show()

                    // Keep flow in STOP state, don't enable START
                    binding.stopButton.isEnabled = true
                    binding.stopButton.visibility = View.VISIBLE
                    binding.startButton.isEnabled = false
                    binding.startButton.visibility = View.GONE
                }

                // Update shared preferences to reflect that flow is still ongoing
                sharedPreferences.edit()
                    .putBoolean("isflowStarted", true)
                    .putBoolean("isFlowValid", false)
                    .apply()

                // Remove the observer since we already retried
                sharedViewModel.uartData.removeObserver(stopFeedbackObserver)
            }
        }, 5000) // Timeout after 5 seconds
    }

    private fun showstopPopup(message: String) {
        val alertDialog = AlertDialog.Builder(requireContext())
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, _ ->
                stopTimer()
                dialog.dismiss()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        alertDialog.setOnShowListener {
            val messageText = alertDialog.findViewById<TextView>(android.R.id.message)
            messageText?.textSize = 25f

            val positiveButton = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)

            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            negativeButton.setTextColor(Color.RED)
        }

        alertDialog.show()
    }

   /* private fun showstartPopup(message: String) {
        val alertDialog = AlertDialog.Builder(requireContext())
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, _ ->
                initiateTimer()
                dialog.dismiss()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        alertDialog.setOnShowListener {
            // Set message text size
            alertDialog.findViewById<TextView>(android.R.id.message)?.textSize = 25f

            val positiveButton = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            // Set button text size
            positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)

            // Set button text colors
            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            negativeButton.setTextColor(Color.RED)
        }

        alertDialog.show()
    }*/

    private fun showstartPopup(message: String) {
        val alertDialog = AlertDialog.Builder(requireContext())
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Yes") { dialog, _ ->
                initiateTimer()
                dialog.dismiss()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        alertDialog.setOnShowListener {
            // Message text
            alertDialog.findViewById<TextView>(android.R.id.message)?.apply {
                setTextSize(
                    TypedValue.COMPLEX_UNIT_PX,
                    resources.getDimension(R.dimen.showstartPopup_message_text_size)
                )
            }

            // Buttons
            val positiveButton = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showstartPopup_button_text_size)
            )
            negativeButton.setTextSize(
                TypedValue.COMPLEX_UNIT_PX,
                resources.getDimension(R.dimen.showstartPopup_button_text_size)
            )

            positiveButton.setTextColor(
                ContextCompat.getColor(requireContext(), R.color.lavendar)
            )
            negativeButton.setTextColor(Color.RED)
        }
        alertDialog.show()
    }


    fun sendUartDataAsString(data: String) {
        val payload = ByteArray(2 + data.length)
        payload[0] = 3 // Activity ID
        payload[1] = 1 // Function ID
        System.arraycopy(data.toByteArray(Charsets.UTF_8), 0, payload, 2, data.length)

        UsbServiceManager.communicator?.send(payload)

        Log.d("UART_SEND", "Sent UART String: $data")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
