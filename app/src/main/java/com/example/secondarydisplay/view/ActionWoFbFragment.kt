package com.example.alphasoft.view

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.DialogInterface
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextWatcher
import android.text.style.AbsoluteSizeSpan
import android.util.Log
import android.util.TypedValue
import android.view.ContextThemeWrapper
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProvider
import com.example.alphasoft.viewmodel.TimerViewModel
import com.example.alphasoft.viewmodel.TimerViewModelFactory
import com.example.secondarydisplay.AccessoryCommunicator
import com.example.secondarydisplay.DatabaseHelper
import com.example.secondarydisplay.LoginActivity
import com.example.secondarydisplay.R
import com.example.secondarydisplay.SecureAdminPreferences
import com.example.secondarydisplay.databinding.FragmentActionWoFbBinding
import com.example.secondarydisplay.databinding.TimePickerDialogBinding
import com.example.secondarydisplay.usb.UsbServiceManager
import com.example.secondarydisplay.view.UserActivity
import com.example.secondarydisplay.viewmodel.SharedViewModel
import com.google.android.material.switchmaterial.SwitchMaterial
import java.io.IOException

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [ActionFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class ActionWoFbFragment : Fragment() {
    // TODO: Rename and change types of parameters
    private var activityCallback: UserActivity? = null
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var sharedPreferences2: SharedPreferences
    private lateinit var sharedPreferences3: SharedPreferences
    private lateinit var timerViewModel: TimerViewModel
    private val sharedViewModel: SharedViewModel by activityViewModels()
    private var blinkAnimator: ValueAnimator? = null
    private lateinit var autoTurnOff: LinearLayout

    private lateinit var progressBar: ProgressBar
    private lateinit var completionBar: View
    private lateinit var errorBar: View
    private lateinit var noFlowBar : View
    private lateinit var progressText: TextView
    private var countDownTimer: CountDownTimer? = null
    private var startButtonClicked = false
    private var startButtonTimer: CountDownTimer? = null
    private var motorsReachedRpm = false
    private var motorsZeroStartTime: Long = 0L
    private var motorsZeroChecking = false

    private var hours = 0
    private var minutes = 0
    private var seconds = 0

    private lateinit var savedValue : String
    private lateinit var  rpm1 : String
    private lateinit var  rpm2 : String
    private lateinit var mfc: String
    private lateinit var  modestate : String
    private lateinit var  autoTime : String
    private var isCompleted :Boolean = false
    private var isRunning :Boolean = false
    private var isOverride : Boolean = false

    private var monitoringActive = false  // To track Start and Stop state
    private var warmUpPeriod = true // Flag to track the warm-up period
    private var popupShown = false  // Flag to track if the popup is already shownprivate var irradiationStarted = false  // Global flag to track if startIrradiation has been called
    private var irradiationStarted = false  // Global flag to track if startIrradiation has been called
    private var monitoringStartTime = 0L

    private val handler = Handler(Looper.getMainLooper())
    private var feedbackCheckRunnable: Runnable? = null
    private var isCheckingFeedback = false
    private var firstRun = true

    private var _binding: FragmentActionWoFbBinding? = null
    private val binding get() = _binding!!
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var authenticationPassword: String


    //Initializing elements
    private lateinit var sourceRpm :TextView
    private lateinit var collimatorRpm :TextView
    private lateinit var heliumFlowRate :TextView
    private lateinit var fbrpm1TextView: TextView
    private lateinit var fbrpm2TextView: TextView
    private lateinit var fbmfcTextview: TextView
    private lateinit var fbshutterTextView: TextView
    private lateinit var irradiationState:TextView
    private lateinit var state:String

    private lateinit var manualSpinner: Spinner
    private lateinit var mode: String
    private lateinit var exposuretime:TextView
    private var formattedTime: String = ""
    private lateinit var timeValue : String
    private lateinit var remainingtime:TextView
    private lateinit var operationaltime:TextView

    //Button Initialization
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var openButton: Button
    private lateinit var closeButton: Button
    private lateinit var setButton: Button
    private lateinit var modeSwitch: SwitchMaterial

    //for getting operational data every 1 second
    private var operationalSeconds = 0L
    private lateinit var opTimeHandler: Handler
    private lateinit var opTimeRunnable: Runnable
    private var isOpTimerRunning = false

    private var forwardTimerHandler: Handler? = null
    private var forwardTimerRunnable: Runnable? = null
    private var forwardSeconds = 0


    //sample name Initialization
    private lateinit var samplename: TextView
    private lateinit var sampleid: TextView
    // SharedPreferences key names
    // SharedPreferences key names
    private val PREFS_NAME = "SystemSettingsPrefs"
    private val PREFS_NAME2 = "AppPreferences"
    private val KEY_SOURCE_MOTOR = "sourceMotorRpm"
    private val KEY_COLLIMATOR_MOTOR = "collimatorMotorRpm"
    private val KEY_MASS_FLOW_RATE = "massFlowRate"
    private val KEY_FLOW_TIME =  "heliumFlowTime"
    private val KEY_SHUTTER_MODE = "shutterMode"
    private val KEY_AUTO_TIME = "autoSetTime"

    private var isFirstStart = true
//    private var timerHandler: android.os.Handler = android.os.Handler(Looper.getMainLooper())
    private val timerHandler = Handler(Looper.getMainLooper())

    private var elapsedTime: Long = 0 // Stores elapsed time in milliseconds
    private var isTimerRunning = false
    private var countdownTimer: CountDownTimer? = null
    private var setClicked = false
    private var experimentCompleted = false


    private var countdownTimer2: CountDownTimer? = null
    private var isAutoTimerRunning = false
    private var isAutoFnRunning = false
    private var hasIrradiationStarted = false // <-- Track if system has already started

    // Define these at the class level (top of your Fragment or Activity)
    private var mfcOutOfRangeCount = 0
    private var lastResetTime = System.currentTimeMillis()

    // Add these variables at the class level in ActionFragment
    private lateinit var databaseHelper: DatabaseHelper
    private var currentSampleId: Long = -1  // To track the current sample ID
    private var currentIteration: Int = 1   // To track the current iteration number
    private val experimentIssues = mutableListOf<String>()  // To track experiment issues
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }
    override fun onAttach(context: Context) {
        super.onAttach(context)
        sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPreferences2 = context.getSharedPreferences(PREFS_NAME2, Context.MODE_PRIVATE)
        sharedPreferences3 = context.getSharedPreferences("HeliumPrefs", Context.MODE_PRIVATE)
        if (context is UserActivity) {
            activityCallback = context
        } else {
            throw RuntimeException("$context must be UserActivity")
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentActionWoFbBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        databaseHelper = DatabaseHelper(requireContext())
        authenticationPassword = SecureAdminPreferences.getAuthPassword(requireContext()) // Get password safely

        val sharedPreferences = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        sharedPreferences2 = requireContext().getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)

        sharedPreferences2.registerOnSharedPreferenceChangeListener { _, key ->
            if (key == "isTimerCompleted" || key == "isTimerRunning" || key == "isError") {
                updateLoadingBar() // Refresh UI when the value changes
            }
        }
        sharedPreferences3 = requireContext().getSharedPreferences("HeliumPrefs", Context.MODE_PRIVATE)
        // Initialize ViewModel
        val factory = TimerViewModelFactory(requireActivity().application)
        timerViewModel = ViewModelProvider(this, factory)[TimerViewModel::class.java]
        startFeedbackChecking()

        rpm1 = sharedPreferences.getString(KEY_SOURCE_MOTOR,"0")?: "0" // Default value 0
        rpm2 = sharedPreferences.getString(KEY_COLLIMATOR_MOTOR,"0")?: "0"
        mfc = sharedPreferences.getString(KEY_MASS_FLOW_RATE,"0")?: "0"
        Log.e("ActionFragment", "RPM1:$rpm1,RPM2:$rpm2,MFC:$mfc")

        modestate = sharedPreferences.getString(KEY_SHUTTER_MODE,"0")?:"0"
        autoTime = sharedPreferences.getString(KEY_AUTO_TIME,"0")?:"0"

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

        samplename = binding.samplenameTextview
        sampleid = binding.sampleIdTextview

        progressBar = binding.loadingProgressBar
        completionBar = binding.completionBar
        errorBar = binding.errorBar
        noFlowBar = binding.noflowBar
        progressText = binding.progressText

        //declaration elements
        sourceRpm.setText(rpm1)
        collimatorRpm.setText(rpm2)
        heliumFlowRate.setText(mfc)

        // Observe UART data and update UI
        sharedViewModel.uartData.observe(viewLifecycleOwner) { extractedValues ->
/*            fbrpm1TextView.text = extractedValues["01"] ?: "0"//"N/A"
            fbrpm2TextView.text = extractedValues["02"] ?: "0"//"N/A"*/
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
        updateLoadingBar() // Update UI based on stored values
        // Disable other controls initially
//        setControlsEnabled(false)
        fbrpm1TextView.backgroundTintList = ColorStateList.valueOf(Color.RED)
        fbrpm2TextView.backgroundTintList = ColorStateList.valueOf(Color.RED)
        // Show dialog when fragment appears
//        showSampleEntryDialog()
        setButtonStates(openButton, closeButton, true, true)
        samplename.setOnClickListener{
            showSampleEntryDialog()
        }
        sampleid.setOnClickListener{
            showSampleEntryDialog()
        }
        // Create Spinner Items
        val items = listOf("Auto", "Manual") // Replace with actual options

        // Create Adapter
        val adapter = ArrayAdapter(requireContext(), R.layout.spinner_item, items)

        adapter.setDropDownViewResource(R.layout.spinner_item)

        // Set Adapter to Spinner
        manualSpinner.adapter = adapter

        // Handle Spinner Selection and Save to Variable
        manualSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                mode = parent.getItemAtPosition(position).toString() // Save selected value
                updateExposureTime(mode)
                validateInputs() // Check conditions when mode is selected
//                Toast.makeText(requireContext(), "Selected Mode: $mode", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: Handle no selection
            }
        }

        // Show custom time picker dialog
        exposuretime.setOnClickListener { showCustomTimePickerDialog() }
        exposuretime.addTextChangedListener { validateInputs() }

        exposuretime.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                timeValue = s.toString().trim()

                if (timeValue.isEmpty()) {
                    exposuretime.error = "Time is required"
                } else {
                    val totalSeconds = convertToSeconds(timeValue)
                    if (totalSeconds < 2) {
                        exposuretime.error = "Time should be at least 2 seconds"
//                        Toast.makeText(requireContext(), "Time should be at least 3 seconds", Toast.LENGTH_SHORT).show()
                    } else {
                        exposuretime.error = null // Clears error if input is valid
                    }
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        setButton.setOnClickListener {
            isCompleted = sharedPreferences2.getBoolean("isTimerCompleted", false)
            isRunning = sharedPreferences2.getBoolean("isTimerRunning", false)
            isOverride = sharedPreferences2.getBoolean("isOverride", false)

            if ((mode == "Auto" && (timeValue.isEmpty() || convertToSeconds(timeValue) < 2)) ||
                samplename.text.toString().isEmpty() ||
                sampleid.text.toString().isEmpty()
            ) {
                /*Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener*/
                val messageBuilder = StringBuilder("Please fill in the following fields:\n\n")

                if (mode == "Auto" && (timeValue.isEmpty() || convertToSeconds(timeValue) < 2)) {
                    messageBuilder.append("- Valid Time (minimum 2 seconds)\n")
                }
                if (samplename.text.toString().isEmpty()) {
                    messageBuilder.append("- Sample Name\n")
                }
                if (sampleid.text.toString().isEmpty()) {
                    messageBuilder.append("- Sample ID\n")
                }

                val dialog = AlertDialog.Builder(requireContext())
                    .setTitle("Incomplete Information")
                    .setMessage(messageBuilder.toString().trim())
                    .setCancelable(false)
                    .setPositiveButton("OK", null)
                    .create()

                dialog.setOnShowListener {
                    val messageView = dialog.findViewById<TextView>(android.R.id.message)
                    messageView?.textSize = 25f

                    val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    positiveButton?.apply {
                        textSize = 25f
                        setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
                    }
                }

                dialog.show()
                return@setOnClickListener
            }

            if (currentSampleId != -1L) {
                databaseHelper.updateSampleRpmAndFlow(
                    currentSampleId,
                    sourceRpm.text.toString(),
                    collimatorRpm.text.toString(),
                    heliumFlowRate.text.toString()
                )
                databaseHelper.updateSampleModeAndExposure(
                    currentSampleId,
                    mode,
                    exposuretime.text.toString()
                )
                Log.d("ActionFragment", "Sample data updated on start with ID: $currentSampleId")
            } else {
                Log.e("ActionFragment", "Cannot update sample data. Invalid sample ID.")
            }

            if (isOverride || isCompleted) {
                Log.d("override status","Override status:$isOverride")
                startMonitoring()
                setClicked = true
                setButton.isEnabled = false
                setControlsEnabled(false)
            } else {
                val dialogBuilder = AlertDialog.Builder(requireContext())
                val dialog = dialogBuilder.create()

                dialog.setTitle("Helium Not Completed")
                dialog.setMessage("Helium is not completed. When do you want to start Irradiation?")

                dialog.setButton(DialogInterface.BUTTON_NEGATIVE, "Start Now") { _, _ ->
                    startMonitoring()
                    setClicked = true
                    setButton.isEnabled = false
                    setControlsEnabled(false)
                }

                dialog.setButton(DialogInterface.BUTTON_POSITIVE, "After Helium Filled") { _, _ ->
                    setClicked = true
                    setButton.isEnabled = false
                    setControlsEnabled(false)
                    // ✅ Use handler to poll SharedPreferences
                    val handler = Handler(Looper.getMainLooper())
                    val checkTimerRunnable = object : Runnable {

                        override fun run() {
                            val timerNowCompleted = sharedPreferences2.getBoolean("isTimerCompleted", false)
                            if (timerNowCompleted) {
                                startMonitoring()
                                Log.d("ActionFragment", "Timer completed, monitoring started.")
                            } else {
                                handler.postDelayed(this, 1000) // check again after 1 second
                            }
                        }
                    }
                    handler.post(checkTimerRunnable)
                }

                dialog.setOnShowListener {
                    (dialog.findViewById<TextView>(android.R.id.message))?.textSize = 20f
                    val alertTitleId = requireContext().resources.getIdentifier("alertTitle", "id", "android")
                    (dialog.findViewById<TextView>(alertTitleId))?.textSize = 22f

                    val negativeButton = dialog.getButton(DialogInterface.BUTTON_NEGATIVE)
                    val positiveButton = dialog.getButton(DialogInterface.BUTTON_POSITIVE)

                    negativeButton?.apply {
                        textSize = 25f
                        setTextColor(Color.RED)
                    }
                    positiveButton?.apply {
                        textSize = 25f
                        setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
                    }
                }

                dialog.setCancelable(false)
                dialog.show()
            }
        }

        startButton.setOnClickListener {
            showProceedDialog()
        }

        stopButton.setOnClickListener{
            val stopData = "0001550"
            // Show confirmation dialog
            val dialog = AlertDialog.Builder(requireContext())
                .setTitle("Confirm Action")
                .setMessage("Are you sure you want to stop the system?")
                .setPositiveButton("Yes", null) // We'll override later
                .setNegativeButton("No", null)
                .create()

            dialog.setOnShowListener {
                // Customize title
                val titleId = requireContext().resources.getIdentifier("alertTitle", "id", "android")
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

                positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
                negativeButton.setTextColor(Color.RED)

                // Set positive button click manually
                positiveButton.setOnClickListener {

                    stopsystem()
//                    stopIrradiation()
                    setButtonStates(openButton, closeButton, false, false)
//                    waitForMotorsToStop()
//                    startButton.isEnabled = true
//                    stopButton.isEnabled = false
                    dialog.dismiss()
                }
                // Negative button dismiss already handled
            }
            dialog.show()
        }

        openButton.setOnClickListener {
            val openData = "0001331"
            sendUartDataAsString(openData)
            if (!isTimerRunning) {
                startTimer()
            }
            setButtonStates(openButton, closeButton, false, true)
        }

        closeButton.setOnClickListener {
            setButtonStates(openButton, closeButton, false, false)
            stopIrradiation()
        }
    }

    private fun checkMotorStatus(rpm1Value: Int, rpm2Value: Int) {
        val rpm1SetValue = sourceRpm.text.toString().toIntOrNull() ?: 0
        val rpm2SetValue = collimatorRpm.text.toString().toIntOrNull() ?: 0

        val rpm1Min = (rpm1SetValue * 0.95).toInt()
        val rpm1Max = (rpm1SetValue * 1.05).toInt()
        val rpm2Min = (rpm2SetValue * 0.95).toInt()
        val rpm2Max = (rpm2SetValue * 1.05).toInt()

        if (startButtonClicked) {
            if (rpm1Value in rpm1Min..rpm1Max && rpm2Value in rpm2Min..rpm2Max) {
                motorsReachedRpm = true
                startButtonClicked = false
                startButton.isEnabled = false
                stopButton.isEnabled = true
                setButton.isEnabled = true
            }
        } else {
            if (rpm1Value == 0 && rpm2Value == 0) {
                // Motors are stopped
                startButton.isEnabled = true
                stopButton.isEnabled = false
                setButton.isEnabled = false
                motorsReachedRpm = false
            } else if (rpm1Value in rpm1Min..rpm1Max && rpm2Value in rpm2Min..rpm2Max) {
                stopButton.isEnabled = true
                if(!setClicked){
                    setButton.isEnabled = true
                }
            } else {
                // motors are moving but not at target
                startButton.isEnabled = false
                stopButton.isEnabled = false
                setButton.isEnabled = false
            }
        }
    }

    private fun showProceedDialog() {
        val title = SpannableString("Confirm Action").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }
        val message = SpannableString("Are you sure you want to proceed?").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Yes") { _, _ ->
                experimentIssues.clear()
                activityCallback?.disableButton()
                sendRpmValues(sourceRpm.text.toString(), collimatorRpm.text.toString())

                Handler(Looper.getMainLooper()).postDelayed({
                    val startData = "0001551"
                    sendUartDataAsString(startData)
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

    fun sendUartDataAsString(data: String) {
        val payload = ByteArray(2 + data.length)
        payload[0] = 3 // Activity ID
        payload[1] = 1 // Function ID
        System.arraycopy(data.toByteArray(Charsets.UTF_8), 0, payload, 2, data.length)

        UsbServiceManager.communicator?.send(payload)

        Log.d("UART_SEND", "Sent UART String: $data")
    }


    private fun showHeliumNotFilledDialog() {
        val title = SpannableString("Helium Not Filled").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val message = SpannableString("Helium is not yet filled completely. Do you want to start anyway?").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Yes") { _, _ ->
                showProceedDialog()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                setTextColor(Color.parseColor("#272643")) // Lavender
                textSize = 25f
            }

            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.apply {
                setTextColor(Color.RED)
                textSize = 25f
            }
        }

        dialog.show()
    }
    // Function to show admin password dialog
    private fun showAdminPasswordDialog() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle("Enter Authentication password")

        val input = EditText(requireContext())
        input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        builder.setView(input)

        builder.setPositiveButton("Submit") { _, _ ->
            val enteredPassword = input.text.toString().trim()
//            val storedPassword = SecureAdminPreferences.getAdminPassword(this) // Get stored admin password

            if (enteredPassword == authenticationPassword ) {
                // Correct password, proceed with override
//                isOverride = true
                // Update the override status in SharedPreferences
//                val sharedPreferences = getSharedPreferences("HeliumPrefs", Context.MODE_PRIVATE)
                sharedPreferences3.edit().putBoolean("isOverride", true).apply()
                Toast.makeText(requireContext(), "Override successful", Toast.LENGTH_SHORT).show()
//                Log.d("Helium status", "Helium Overrided - $isOverride")
            } else {
                // Incorrect password, ask again
                Toast.makeText(requireContext(), "Incorrect password! Please try again.", Toast.LENGTH_SHORT).show()
                showAdminPasswordDialog() // Show the dialog again
            }
        }

        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }

        builder.show()
    }
    private fun startTimer() {
        if (!isTimerRunning) {
            isTimerRunning = true

            // On first ever start, begin from 1 second
            if (isFirstStart && elapsedTime == 0L) {
                elapsedTime = 1000L
                updateTimerUI()
                Log.d("OperationalTimer", "Tick: $elapsedTime ms")
                isFirstStart = false
            }

            timerHandler.postDelayed(timerRunnable, 1000)
        }
    }

    private fun pauseTimer() {
        isTimerRunning = false
        timerHandler.removeCallbacks(timerRunnable)
    }

    private fun stopTimer() {
        isTimerRunning = false
        timerHandler.removeCallbacks(timerRunnable)
        elapsedTime = 0L
        isFirstStart = true
    }

    private fun resetTimers() {
        pauseTimer()
        elapsedTime = 0L
        isFirstStart = true
        updateTimerUI()

        countdownTimer2?.cancel()
        isAutoTimerRunning = false
        remainingtime.text = "00:00:00"
    }

    private val timerRunnable = object : Runnable {
        override fun run() {
            if (isTimerRunning) {
                elapsedTime += 1000L
                updateTimerUI()
                timerHandler.postDelayed(this, 1000L)
            }
        }
    }

    private fun updateTimerUI() {
        val totalSeconds = elapsedTime / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        operationaltime.text = String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun autofn() {
 /*       val autoStartData = "0001321"
        (activity as? UserActivity)?.uartManager?.send(autoStartData)*/
        val openData = "0001331"
        sendUartDataAsString(openData)
//        startTimer()

        val rawTime = exposuretime.text?.toString()?.trim()
        if (rawTime.isNullOrEmpty()) {
            Toast.makeText(context, "Exposure time is empty!", Toast.LENGTH_SHORT).show()
            return
        }
        autoCountdown(rawTime, remainingtime,operationaltime)
    }
    private fun autoCountdown(timeText: String, textView: TextView,optextview: TextView) {
        val timeParts = timeText.split(":")
        val hours = timeParts[0].toInt()
        val minutes = timeParts[1].toInt()
        val seconds = timeParts[2].toInt()

        val totalSeconds = hours * 3600 + minutes * 60 + seconds
        val totalMilliseconds = totalSeconds * 1000L

        countdownTimer2?.cancel()

        countdownTimer2 = object : CountDownTimer(totalMilliseconds, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val remainingSeconds = millisUntilFinished / 1000
                val remainingHours = remainingSeconds / 3600
                val remainingMinutes = (remainingSeconds % 3600) / 60
                val remainingSec = remainingSeconds % 60
                val formattedRemaining = String.format("%02d:%02d:%02d", remainingHours, remainingMinutes, remainingSec)

                // Calculate operational time
                val elapsedSeconds = totalSeconds - remainingSeconds
                val elapsedHours = elapsedSeconds / 3600
                val elapsedMinutes = (elapsedSeconds % 3600) / 60
                val elapsedSec = elapsedSeconds % 60
                val formattedOperational = String.format("%02d:%02d:%02d", elapsedHours, elapsedMinutes, elapsedSec)

                if (currentSampleId != -1L) {
                    databaseHelper.updateOperationalTime(currentSampleId, formattedOperational)
                    Log.d("OperationalTime", "Updated to $formattedOperational")
                }

                // Update the countdown display
                textView.text = formattedRemaining
                optextview.text = formattedOperational
            }

            override fun onFinish() {
                Log.d("Countdown", "Timer finished. onFinish called.")
                textView.text = "00:00:00"
                val closeData = "0001330"
                stopIrradiation()
            }
        }

        countdownTimer2?.start()
        isAutoTimerRunning = true
    }

/*    private fun autoCountdown(timeText: String, textView: TextView) {
        // Parse the HH:MM:SS format into hours, minutes, and seconds
        val timeParts = timeText.split(":")
        val hours = timeParts[0].toInt()
        val minutes = timeParts[1].toInt()
        val seconds = timeParts[2].toInt()

        // Convert the total time into milliseconds
        val totalMilliseconds = (hours * 3600 + minutes * 60 + seconds) * 1000L

        // Ensure no existing timer is running
        countdownTimer2?.cancel()

        countdownTimer2 = object : CountDownTimer(totalMilliseconds, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val remainingSeconds = millisUntilFinished / 1000
                val remainingHours = (remainingSeconds / 3600)
                val remainingMinutes = (remainingSeconds % 3600) / 60
                val remainingSec = remainingSeconds % 60

                // Format the time as HH:MM:SS
                val formattedTime = String.format("%02d:%02d:%02d", remainingHours, remainingMinutes, remainingSec)

                if (currentSampleId != -1L) {
                    databaseHelper.updateOperationalTime(currentSampleId, formattedTime)
                    Log.d("OperationalTime", "Updated to $formattedTime seconds")
                }

                // Update the TextView
                textView.text = formattedTime
            }

            override fun onFinish() {
                Log.d("Countdown", "Timer finished. onFinish called.")
                textView.text = "00:00:00"
                val closeData = "0001330"
                *//*                (activity as? UserActivity)?.uartManager?.send(closeData)
                                isAutoTimerRunning = false*//*
//                fbshutterTextView.visibility = View.VISIBLE
                stopIrradiation()
            }

        }
        countdownTimer2?.start()
        isAutoTimerRunning = true
    }*/
    private fun startAutoFnWithDelay() {
        android.os.Handler(Looper.getMainLooper()).postDelayed({
            autofn()
        }, 1000) // 5000ms = 5 seconds
    }
    private fun updateLoadingBar() {
        val sharedPreferences = requireContext().getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)

        val isTimerStarted = sharedPreferences.getBoolean("isTimerRunning", false)
        val isTimerCompleted = sharedPreferences.getBoolean("isTimerCompleted", false)
        val isError = sharedPreferences.getBoolean("isError", false)

        val expectedMfcFlow = heliumFlowRate.text.toString().toIntOrNull() ?: 0
        val mfcFlow = sharedViewModel.uartData.value?.get("04")?.toIntOrNull() ?: 0
        val mfcInRange = mfcFlow in (expectedMfcFlow * 0.8).toInt()..(expectedMfcFlow * 1.2).toInt()


        when {
            isTimerStarted -> {
                progressBar.visibility = View.VISIBLE
                completionBar.visibility = View.GONE
                errorBar.visibility = View.GONE
                noFlowBar.visibility = View.GONE
                progressText.text = "Flushing"
//                sharedPreferences.edit().putBoolean("isTimerRunning", false).apply()
                val time = sharedPreferences.getInt("flushingTime", 0)
                startFillingAnimation(time)
            }

            isTimerCompleted -> {
                progressBar.visibility = View.GONE
                completionBar.visibility = View.VISIBLE
                errorBar.visibility = View.GONE
                noFlowBar.visibility = View.GONE
                progressText.text = "Flushing completed"
            }

            isError -> {
                progressBar.visibility = View.GONE
                completionBar.visibility = View.GONE
                errorBar.visibility = View.VISIBLE
                noFlowBar.visibility = View.GONE
                progressText.text = "Error in flushing"
            }

            !mfcInRange -> {
                progressBar.visibility = View.GONE
                completionBar.visibility = View.GONE
                errorBar.visibility = View.GONE
                noFlowBar.visibility = View.VISIBLE
                progressText.text = "No Helium flow"
            }

            else -> {
                progressBar.visibility = View.GONE
                completionBar.visibility = View.GONE
                errorBar.visibility = View.GONE
                noFlowBar.visibility = View.VISIBLE
//                progressText.visibility = View.VISIBLE
                progressText.text = "No Helium flow"
                /*
                                progressText.setBackgroundColor(Color.WHITE) // Keep textview visible without flat background
                */
            }
        }
    }

    fun startFillingAnimation(totalTimeSeconds: Int) {
        progressBar.visibility = View.VISIBLE
        progressBar.max = totalTimeSeconds
        progressText.text = "Helium is filling..."

        countDownTimer = object : CountDownTimer((totalTimeSeconds * 1000).toLong(), 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsElapsed = totalTimeSeconds - (millisUntilFinished / 1000).toInt()
                progressBar.progress = secondsElapsed
            }
            override fun onFinish() {
                progressBar.progress = totalTimeSeconds
                progressText.text = "Helium filled"
            }
        }.start()
    }

    private fun showSampleEntryDialog() {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_input, null)
        val editTextName = dialogView.findViewById<EditText>(R.id.editTextSampleName)
        val editTextId = dialogView.findViewById<EditText>(R.id.editTextSampleId)

        val currentName = samplename.text.toString().trim()
        val currentId = sampleid.text.toString().trim()

        if (currentName.isNotEmpty() && currentName != "Enter sample name") {
            editTextName.setText(currentName)
        }
        if (currentId.isNotEmpty() && currentId != "Enter sample ID") {
            editTextId.setText(currentId)
        }

        val isUpdating = currentName.isNotEmpty() || currentId.isNotEmpty()
        val buttonText = if (isUpdating) "Update" else "Save"
        val customTitle = TextView(requireContext()).apply {
            text = "Enter Sample Details"
            textSize = 25f // Set title text size to 25sp
            setTextColor(ContextCompat.getColor(context, R.color.black)) // Or any color you prefer
            setPadding(32, 32, 32, 16)
            typeface = Typeface.DEFAULT_BOLD
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setCustomTitle(customTitle) // Set custom title
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton(buttonText, null) // Overriding behavior later
            .setNegativeButton("Cancel") { dialogInterface, _ ->
                val enteredName = editTextName.text.toString().trim()
                val enteredId = editTextId.text.toString().trim()

                if (!isUpdating && enteredName.isEmpty() && enteredId.isEmpty()) {
/*                    val stopData = "0001550"
                    (activity as? UserActivity)?.uartManager?.send(stopData)
                    Handler(Looper.getMainLooper()).postDelayed({
                        activityCallback?.gotoTimer()
                    }, 200)*/
                }
                dialogInterface.dismiss()
            }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            // Set text size to 25sp (convert to pixels)
            positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)

            // Set the color for buttons
            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar)) // Lavender color
            negativeButton.setTextColor(Color.RED) // Red color for negative button

            positiveButton.setOnClickListener {
                val enteredName = editTextName.text.toString().trim()
                val enteredId = editTextId.text.toString().trim()

                if (enteredName.isEmpty()) {
                    editTextName.error = "Sample name required"
                    return@setOnClickListener
                }
                if (enteredId.isEmpty()) {
                    editTextId.error = "Sample ID required"
                    return@setOnClickListener
                }

                samplename.text = enteredName
                sampleid.text = enteredId
                setControlsEnabled(true)
                activityCallback?.setSampleName(enteredName)
                // Log the sample to database
                logSampleToDatabase(enteredName, enteredId, isUpdating)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    // Call this when the Start button is pressed
    private fun startMonitoring() {
        monitoringActive = true
        popupShown = false  // Reset the popup flag when starting
        monitoringStartTime = System.currentTimeMillis() // Record the start time
        // Start observing UART data and update UI
        sharedViewModel.uartData.observe(viewLifecycleOwner) { extractedValues ->
/*            fbrpm1TextView.text = extractedValues["01"] ?: "N/A"
            fbrpm2TextView.text = extractedValues["02"] ?: "N/A"*/
            fbshutterTextView.text = when (extractedValues["03"]) {
                "0" -> "Opened"
                "1" -> "Closed"
                else -> "N/A"
            }
            fbmfcTextview.text = extractedValues["04"] ?: "N/A"

            /* // Only check feedback if enough time has elapsed since monitoring started
             val delayMillis = if (firstRun) 5_000L else 5_000L
             val currentTime = System.currentTimeMillis()
             if (monitoringActive && (currentTime - monitoringStartTime >= delayMillis)) {
                 checkFeedback()
             }*/
            val delayMillis = 2_000L // Always wait 2 seconds
            val currentTime = System.currentTimeMillis()

            if (monitoringActive && (currentTime - monitoringStartTime >= delayMillis)) {
                Log.d("Checkfeedback","checking feedback status")
                checkFeedback()
            }
        }
    }

    private fun setControlsEnabled(enabled: Boolean) {

        manualSpinner.isEnabled = enabled
        exposuretime.isEnabled = enabled
        sampleid.isEnabled = enabled
        samplename.isEnabled = enabled
        modeSwitch.isEnabled = enabled
        val alpha = if (enabled) 1f else 0.5f
        manualSpinner.alpha = alpha
        exposuretime.alpha = alpha

        // Only change alpha for remainingtime — don't disable it
        if (::mode.isInitialized && mode.equals("Manual", ignoreCase = true)) {
            remainingtime.alpha = if (enabled) 1f else 0.5f
        } else {
            remainingtime.alpha = 1f
        }

    }

    private fun setButtonStates(primaryButton: Button, secondaryButton: Button, enablePrimary: Boolean?, enableSecondary: Boolean?) {
        primaryButton.isEnabled = enablePrimary ?: false
        secondaryButton.isEnabled = enableSecondary ?: false
    }

    // Call this when the Stop button is pressed
    private fun stopMonitoring() {
        setClicked = false
        setControlsEnabled(true)
        monitoringActive = false
//        firstRun = true
        hasIrradiationStarted = false
//        sharedViewModel.uartData.removeObservers(viewLifecycleOwner) // This line should NOT be commented out
        irradiationStarted = false // Reset this flag when stopping
    }


    /*private fun checkFeedback() {
        if (!monitoringActive) return

        val expectedRpm1 = sourceRpm.text.toString().toIntOrNull() ?: 0
        val expectedRpm2 = collimatorRpm.text.toString().toIntOrNull() ?: 0
        val expectedMfcFlow = heliumFlowRate.text.toString().toIntOrNull() ?: 0

        val rpm1 = sharedViewModel.uartData.value?.get("01")?.toIntOrNull() ?: 0
        val rpm2 = sharedViewModel.uartData.value?.get("02")?.toIntOrNull() ?: 0
        val shutterState = sharedViewModel.uartData.value?.get("03")?.toIntOrNull() ?: 0
        val mfcFlow = sharedViewModel.uartData.value?.get("04")?.toIntOrNull() ?: 0

        val rpm1InRange = rpm1 in (expectedRpm1 * 0.95).toInt()..(expectedRpm1 * 1.05).toInt()
        val rpm2InRange = rpm2 in (expectedRpm2 * 0.95).toInt()..(expectedRpm2 * 1.05).toInt()
        val mfcInRange = mfcFlow in (expectedMfcFlow * 0.8).toInt()..(expectedMfcFlow * 1.2).toInt()

        val shutterOpened = shutterState == 0 // 0 = open, 1 = closed

        val issues = mutableListOf<String>()
        val issueTypes = mutableListOf<String>()

        if (!rpm1InRange) {
            val issue = "Motor1 not reaching the required RPM level ($rpm1 vs expected $expectedRpm1)"
            issues.add(issue)
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("Motor 1")) issueTypes.add("Motor 1")
        }

        if (!rpm2InRange) {
            val issue = "Motor2 not reaching the required RPM level ($rpm2 vs expected $expectedRpm2)"
            issues.add(issue)
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("Motor 2")) issueTypes.add("Motor 2")
        }

        isOverride = sharedPreferences2.getBoolean("isOverride", false)

        if (!isOverride && !mfcInRange) {
            val issue = "Flow is not reaching the requirement ($mfcFlow vs expected $expectedMfcFlow)"
            issues.add(issue)
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("MFC")) issueTypes.add("MFC")
        }

        // ✅ Only start once when all are in range
        val allInRange = if (isOverride) rpm1InRange && rpm2InRange else rpm1InRange && rpm2InRange && mfcInRange

        if (allInRange && !shutterOpened && !hasIrradiationStarted) {
            hasIrradiationStarted = true
            sendTimeValue(exposuretime.text.toString(), mode)
            startIrradiation()
        }

        // ✅ If shutter is opened but now any issue arises, stop the system
        if (shutterOpened && hasIrradiationStarted && issues.isNotEmpty() && !popupShown) {
            stopsystem()
            popupShown = true
            hasIrradiationStarted = false // Reset state
            val message = issues.joinToString("\n\n") + "\n\nCheck the system."
            showPopup(message)
        }
    }*/

    /*private fun checkFeedback() {
        if (!monitoringActive) return

        val expectedMfcFlow = heliumFlowRate.text.toString().toIntOrNull() ?: 0
        val mfcFlow = sharedViewModel.uartData.value?.get("04")?.toIntOrNull() ?: 0
        val mfcInRange = mfcFlow in (expectedMfcFlow * 0.8).toInt()..(expectedMfcFlow * 1.2).toInt()

        val currentTime = System.currentTimeMillis()
        val elapsedTime = currentTime - lastResetTime

        // Reset count every 60 seconds
        if (elapsedTime >= 60_000L) {
            mfcOutOfRangeCount = 0
            lastResetTime = currentTime
        }

        val issues = mutableListOf<String>()
        val issueTypes = mutableListOf<String>()

        isOverride = sharedPreferences2.getBoolean("isOverride", false)
        Log.d("ActionWoFbFragment", "Override status:$isOverride")

        // Track MFC out-of-range occurrences
        if (!isOverride && !mfcInRange) {
            mfcOutOfRangeCount++
            Log.d("ActionWoFbFragment", "MFC out of range count: $mfcOutOfRangeCount")
        }

        // ✅ Allow irradiation if either MFC is in range or override is enabled
        val allInRange = mfcInRange || isOverride

        if (allInRange && !hasIrradiationStarted) {
            hasIrradiationStarted = true
            sendTimeValue(exposuretime.text.toString(), mode)
            startIrradiation()
        }

        // Only trigger system stop if 10+ times out of range in 1 minute
        if (hasIrradiationStarted && mfcOutOfRangeCount >= 10 && !popupShown) {
            val issue = "Flow is not reaching the requirement ($mfcFlow vs expected $expectedMfcFlow)"
            issues.add(issue)
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("MFC")) issueTypes.add("MFC")

            stopsystem()
            popupShown = true
            hasIrradiationStarted = false
            val message = issues.joinToString("\n\n") + "\n\nCheck the system."
            showPopup(message)
        }
    }*/


/*    private fun checkFeedback() {
        if (!monitoringActive) return

        val expectedMfcFlow = heliumFlowRate.text.toString().toIntOrNull() ?: 0
        val mfcFlow = sharedViewModel.uartData.value?.get("04")?.toIntOrNull() ?: 0
        val mfcInRange = mfcFlow in (expectedMfcFlow * 0.8).toInt()..(expectedMfcFlow * 1.2).toInt()

        val issues = mutableListOf<String>()
        val issueTypes = mutableListOf<String>()

        isOverride = sharedPreferences2.getBoolean("isOverride", false)
        Log.d("ActionWoFbFragment","Override status:$isOverride")

        if (!isOverride && !mfcInRange) {
            val issue = "Flow is not reaching the requirement ($mfcFlow vs expected $expectedMfcFlow)"
            issues.add(issue)
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("MFC")) issueTypes.add("MFC")
        }

        // ✅ Allow irradiation if either MFC is in range or override is enabled
        val allInRange = mfcInRange || isOverride

        if (allInRange && !hasIrradiationStarted) {
            hasIrradiationStarted = true
            sendTimeValue(exposuretime.text.toString(), mode)
            startIrradiation()
        }

        if (hasIrradiationStarted && issues.isNotEmpty() && !popupShown) {
            stopsystem()
            popupShown = true
            hasIrradiationStarted = false
            val message = issues.joinToString("\n\n") + "\n\nCheck the system."
            showPopup(message)
        }
    }*/

    private fun checkFeedback() {
        if (!monitoringActive) return

        val expectedMfcFlow = heliumFlowRate.text.toString().toIntOrNull() ?: 0
        val mfcFlow = sharedViewModel.uartData.value?.get("04")?.toIntOrNull() ?: 0
        val mfcInRange = mfcFlow in (expectedMfcFlow * 0.8).toInt()..(expectedMfcFlow * 1.2).toInt()

        val issues = mutableListOf<String>()
        val issueTypes = mutableListOf<String>()

        isOverride = sharedPreferences2.getBoolean("isOverride", false)
        Log.d("ActionWoFbFragment", "Override status: $isOverride")

        if (!isOverride) {
            // Check if MFC flow is out of the valid range (5–500)
            if (mfcFlow !in 5..500) {
                val issue = "Flow reading ($mfcFlow) is outside valid range"
                issues.add(issue)
                if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
                if (!issueTypes.contains("MFC")) issueTypes.add("MFC")
            }

/*            // Check if flow is not within expected tolerance
            if (!mfcInRange) {
                val issue = "Flow is not reaching the requirement ($mfcFlow vs expected $expectedMfcFlow)"
                issues.add(issue)
                if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
                if (!issueTypes.contains("MFC")) issueTypes.add("MFC")
            }*/
        }

        // ✅ Allow irradiation if either MFC is in range or override is enabled
        val allInRange = mfcInRange || isOverride

        if (allInRange && !hasIrradiationStarted) {
            hasIrradiationStarted = true
            sendTimeValue(exposuretime.text.toString(), mode)
            startIrradiation()
        }

        if (hasIrradiationStarted && issues.isNotEmpty() && !popupShown) {
            stopsystem()
            popupShown = true
            hasIrradiationStarted = false
            val message = issues.joinToString("\n\n") + "\n\nCheck the system."
            showPopup(message)
        }
    }


    private fun startIrradiation(){
        // Start operational time update loop
//        startOperationalTimer()
        // If all conditions are met, check mode and execute the appropriate function
        Log.d("mode","Mode: $mode")
        if (mode.equals("Auto", ignoreCase = true)) {
            startAutoFnWithDelay()
        } else if (mode.equals("Manual", ignoreCase = true)) {
            setButtonStates(openButton, closeButton, true, false)
        }
    }
    private fun startOperationalTimer() {
        if (isOpTimerRunning) return

        opTimeHandler = Handler(Looper.getMainLooper())
        opTimeRunnable = object : Runnable {
            override fun run() {
                operationalSeconds++

                // Convert seconds to HH:mm:ss format
                val hours = operationalSeconds / 3600
                val minutes = (operationalSeconds % 3600) / 60
                val seconds = operationalSeconds % 60
                val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)

                // Store to DB
                if (currentSampleId != -1L) {
                    databaseHelper.updateOperationalTime(currentSampleId, formattedTime)
                    Log.d("OperationalTime", "Updated to $formattedTime")
                }

                opTimeHandler.postDelayed(this, 1000)
            }
        }

        opTimeHandler.post(opTimeRunnable)
        isOpTimerRunning = true
    }


    // Start checking feedback in a separate thread
    private fun startFeedbackChecking() {
        if (isCheckingFeedback) return // Avoid multiple instances
        isCheckingFeedback = true

        feedbackCheckRunnable = object : Runnable {
            override fun run() {
                checkAndUpdateUI() // Call the function to check values and update UI

                // Schedule the next execution after a delay (e.g., every 500ms)
                handler.postDelayed(this, 500)
            }
        }
        handler.post(feedbackCheckRunnable!!)
    }

    // Stop checking feedback when not needed
    private fun stopFeedbackChecking() {
        isCheckingFeedback = false
        feedbackCheckRunnable?.let { handler.removeCallbacks(it) }
    }

    // Function to check feedback and update UI
    private fun checkAndUpdateUI() {
        val expectedRpm1 = sourceRpm.text.toString().toIntOrNull() ?: 0
        val expectedRpm2 = collimatorRpm.text.toString().toIntOrNull() ?: 0
        val expectedMfcFlow = heliumFlowRate.text.toString().toIntOrNull() ?: 0

        val rpm1 = sharedViewModel.uartData.value?.get("01")?.toIntOrNull() ?: 0
        val rpm2 = sharedViewModel.uartData.value?.get("02")?.toIntOrNull() ?: 0
        val mfcFlow = sharedViewModel.uartData.value?.get("04")?.toIntOrNull() ?: 0
        val state = sharedViewModel.uartData.value?.get("03")?.toIntOrNull()?:2

        val rpm1Range = (expectedRpm1 * 0.95).toInt()..(expectedRpm1 * 1.05).toInt()
        val rpm2Range = (expectedRpm2 * 0.95).toInt()..(expectedRpm2 * 1.05).toInt()
        val mfcRange = (expectedMfcFlow * 0.5).toInt()..(expectedMfcFlow * 1.5).toInt()

        fun updateTextViewColor(textView: TextView, value: Int, range: IntRange) {
            val color = if (value in range) Color.GREEN else Color.RED
            handler.post {
//                textView.setBackgroundColor(color)
                textView.backgroundTintList = ColorStateList.valueOf(color)
            }
        }
        // For the shutter case, we need a special function since it's not based on a range
        fun updateShutterTextViewColor(textView: TextView, shutterState: Int) {
            val color = if (shutterState == 1) Color.GREEN else Color.RED
            handler.post {
                textView.backgroundTintList = ColorStateList.valueOf(color)
            }
        }
        fun updateIrradiationTextViewColor(textView: TextView, shutterState: Int) {
            handler.post {
                when (shutterState) {
                    0 -> {
                        // Start blinking red and show "Irradiation"
                        textView.text = "Irradiation"
                        if (blinkAnimator == null) {
                            blinkAnimator = ValueAnimator.ofArgb(Color.RED, Color.TRANSPARENT).apply {
                                duration = 500
                                repeatMode = ValueAnimator.REVERSE
                                repeatCount = ValueAnimator.INFINITE

                                addUpdateListener { animator ->
                                    val color = animator.animatedValue as Int
                                    textView.backgroundTintList = ColorStateList.valueOf(color)
                                }

                                start()
                            }
                        }
                        textView.setTextColor(Color.WHITE)
                    }

                    1 -> {
                        // Stop blinking and show "No Irradiation"
                        blinkAnimator?.cancel()
                        blinkAnimator = null
                        textView.backgroundTintList = ColorStateList.valueOf(Color.WHITE)
                        textView.setTextColor(Color.BLACK)
                        textView.text = "No Irradiation"
                    }

                    else -> {
                        // Stop blinking and show "No Feedback"
                        blinkAnimator?.cancel()
                        blinkAnimator = null
                        textView.backgroundTintList = ColorStateList.valueOf(Color.LTGRAY)
                        textView.setTextColor(Color.DKGRAY)
                        textView.text = "No Feedback"
                    }
                }
            }
        }

/*        updateTextViewColor(fbrpm1TextView, rpm1, rpm1Range)
        updateTextViewColor(fbrpm2TextView, rpm2, rpm2Range)*/
        updateTextViewColor(fbmfcTextview, mfcFlow, mfcRange)
        updateShutterTextViewColor(fbshutterTextView,state)
        updateIrradiationTextViewColor(irradiationState,state)

    }

    private fun showPopup(message: String) {
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("System Alert")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .setCancelable(false)
            .create()

        dialog.setOnShowListener {
            // Set message text size
            val messageView = dialog.findViewById<TextView>(android.R.id.message)
            messageView?.textSize = 25f

            // Set button text size and color
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton?.apply {
                textSize = 25f
                setTextColor(Color.RED)
                setOnClickListener {
                    popupShown = false  // Reset the flag if needed for future checks
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }

    // When manually stopping the system, make sure to stop both timers
    private fun stopsystem() {
        val stopData = "0001550"
//        activityCallback?.enableButton()
        // Determine remarks
        val remarks = if (hasIrradiationStarted && mode == "Auto" ) {
            "Irradiation process was stopped before completion."
        } else {
            getExperimentRemarks()
        }
        firstRun = true
        // Stop UART communication and timers
//        setButton.isEnabled = true
        stopMonitoring()
        stopOperationalTimer()
        sendUartDataAsString(stopData)
        setButton.isEnabled = false
//        val background = fbrpm1TextView.background as GradientDrawable
        fbrpm1TextView.backgroundTintList = ColorStateList.valueOf(Color.RED)
        fbrpm2TextView.backgroundTintList = ColorStateList.valueOf(Color.RED)
//        background.setColor(Color.parseColor("#F44336"))

//        val background2 = fbrpm2TextView.background as GradientDrawable
//        background2.setColor(Color.parseColor("#F44336"))
        startButton.isEnabled = false
        stopButton.isEnabled = false

        // Stop auto-timer if active
        if (isAutoTimerRunning) {
            countdownTimer2?.cancel()
            isAutoTimerRunning = false
        }

        // Get operational time and assess remarks
        val operationalTime = operationaltime.text.toString()
//        val remarks = getExperimentRemarks()
        if (operationalTime != "00:00:00") {
            // Update local database
            if (currentSampleId != -1L) {
                databaseHelper.updateSampleStop(currentSampleId, operationalTime, remarks)
                Log.d("ActionFragment", "Sample data updated on stop with ID: $currentSampleId")
            } else {
                Log.e("ActionFragment", "Invalid sample ID. Cannot update database.")
            }
        }
        // Reset system and timers
        resetsytem()
        resetTimers()

//        showResultDialog(remarks)
        showResultDialog()

        // Enable start button again after delay
        Handler(Looper.getMainLooper()).postDelayed({
            startButton.isEnabled = true
            activityCallback?.enableButton()
        }, 60000) // 60 seconds
    }

    private fun getExperimentRemarks(): String {
        return if (experimentIssues.isEmpty()) {
            "Experiment completed successfully"
        } else {
            val issueTypes = mutableSetOf<String>()

            for (issue in experimentIssues) {
                when {
                    issue.contains("Motor1", true) || issue.contains("Source motor", true) -> issueTypes.add("Motor 1")
                    issue.contains("Motor2", true) || issue.contains("Collimator motor", true) -> issueTypes.add("Motor 2")
                    issue.contains("Flow", true) || issue.contains("MFC", true) -> issueTypes.add("MFC")
                }
            }

            "Experiment incomplete - Issue with ${issueTypes.joinToString(", ")}"
        }
    }

    /*private fun showResultDialog(remarks: String) {
        val titleText = if (remarks.contains("successfully", true)) "Success" else "Incomplete"
        val messageText = remarks

        val title = SpannableString(titleText).apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val message = SpannableString(messageText).apply {
            setSpan(AbsoluteSizeSpan(22, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK", null)
            .create()

        dialog.setOnShowListener {
            val okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            okButton.setTextColor(Color.parseColor("#272643")) // Lavender or your preferred color
            okButton.textSize = 22f

            okButton.setOnClickListener {
                dialog.dismiss()
                activityCallback?.gotoTimer()
            }
        }

        dialog.show()
    }*/

/*    private fun showResultDialog() {
        val title = SpannableString("System Stopped").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage("")
            .setCancelable(false)
            .setPositiveButton("OK", null)
            .create()

        dialog.setOnShowListener {
            val okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            okButton.setTextColor(Color.parseColor("#272643"))
            okButton.textSize = 22f

            val handler = Handler(Looper.getMainLooper())
            val autoDismissRunnable = Runnable {
                if (dialog.isShowing) {
                    dialog.dismiss()
//                    activityCallback?.gotoTimer()
                    waitForMotorsToStop()
                }
            }

            // Auto-dismiss after 5 seconds
            handler.postDelayed(autoDismissRunnable, 5000)

            okButton.setOnClickListener {
                handler.removeCallbacks(autoDismissRunnable) // Cancel auto dismiss if manually clicked
                dialog.dismiss()
//                activityCallback?.gotoTimer()
            }
        }

        dialog.show()
    }*/
    private fun showResultDialog() {
        val title = SpannableString("System Stopped").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage("") // No custom message body
            .setCancelable(false)
            .setPositiveButton("OK", null)
            .create()

        dialog.setOnShowListener {
            val okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val originalText = "OK"
            val buttonTextColor = Color.parseColor("#272643")
            okButton.setTextColor(buttonTextColor)
            okButton.textSize = 22f

            val handler = Handler(Looper.getMainLooper())
            var secondsLeft = 5

            val countdownRunnable = object : Runnable {
                override fun run() {
                    okButton.text = "$originalText ($secondsLeft)"
                    if (secondsLeft > 0) {
                        secondsLeft--
                        handler.postDelayed(this, 1000)
                    } else {
                        if (dialog.isShowing) {
                            dialog.dismiss()
//                            waitForMotorsToStop()
                        }
                    }
                }
            }

            handler.post(countdownRunnable)

            okButton.setOnClickListener {
                handler.removeCallbacks(countdownRunnable)
                dialog.dismiss()
            }
        }

        dialog.show()
    }



    // When manually stopping the system, make sure to stop both timers
    private fun stopIrradiation() {
        val closeData = "0001330"
        stopMonitoring()
        sendUartDataAsString(closeData)
        activityCallback?.removeSampleName()
//        stopButton.isEnabled = false
//        startButton.isEnabled = false

        // Stop both timers
        if (isAutoTimerRunning) {
            countdownTimer2?.cancel()
            isAutoTimerRunning = false
        }

        // Stop operational timer
        stopOperationalTimer()
//        pauseTimer() // Stop the forward-counting operational timer
        // Get the operational time
        val operationalTime = operationaltime.text.toString()

        // Determine remarks based on issues encountered, but simplify the message
        val remarks = if (experimentIssues.isEmpty()) {
            "Experiment completed successfully"
        } else {
            val issueTypes = mutableSetOf<String>()

            // Identify which components had issues
            for (issue in experimentIssues) {
                when {
                    issue.contains("Motor1") || issue.contains("Source motor") -> issueTypes.add("Motor 1")
                    issue.contains("Motor2") || issue.contains("Collimator motor") -> issueTypes.add("Motor 2")
                    issue.contains("Flow") || issue.contains("MFC") -> issueTypes.add("MFC")
                }
            }
            // Create a simplified message
            "Experiment incomplete - Issue with ${issueTypes.joinToString(", ")}"
        }

        // Update the database with stop information
        if (currentSampleId != -1L) {
            databaseHelper.updateSampleStop(
                currentSampleId,
                operationalTime,
                remarks
            )
            Log.d("ActionFragment", "Sample data updated on stop with ID: $currentSampleId")
        } else {
            Log.e("ActionFragment", "Cannot update sample data. Invalid sample ID.")
        }
        resetsytem()
        if (remarks == "Experiment completed successfully"){
            showExperimentCompletedDialog()
        }
        resetTimers()

        // Enable start button after 20 seconds
        Handler(Looper.getMainLooper()).postDelayed({
//            startButton.isEnabled = true
        }, 30000) // 30 seconds
    }
    private fun stopOperationalTimer() {
        if (isOpTimerRunning) {
            opTimeHandler.removeCallbacks(opTimeRunnable)
            isOpTimerRunning = false
        }
    }
    @SuppressLint("SetTextI18n")
    private fun resetsytem(){
        samplename.text = ""
        sampleid.text = ""
        operationaltime.text = "00:00:00"
        remainingtime.text = "N/A"
        exposuretime.text = ""
        manualSpinner.isEnabled = true
        val position = (manualSpinner.adapter as ArrayAdapter<String>).getPosition("Auto")
        manualSpinner.setSelection(position)
    }
    private fun updateExposureTime(mode: String) {
        if (mode == "Auto") {
            exposuretime.setText("")
            remainingtime.setText("N/A")
            exposuretime.isEnabled = true
            remainingtime.isEnabled = true
        } else if (mode == "Manual") {
            exposuretime.setText("N/A")
            remainingtime.setText("N/A")
            exposuretime.isEnabled = false
            remainingtime.isEnabled = false
            exposuretime.error = null // Clears error if input is valid
        }
    }

    /*private fun showCustomTimePickerDialog() {
        val binding = _binding ?: run {
            Log.e("Action Fragment", "Attempt to use uninitialized binding.")
            return
        }

        // Inflate the custom layout
        val dialogBinding = TimePickerDialogBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(requireContext()).setView(dialogBinding.root)

        // Function to set text size of NumberPicker
        fun setNumberPickerTextSize(numberPicker: NumberPicker, textSize: Float) {
            try {
                val field = NumberPicker::class.java.getDeclaredField("mInputText")
                field.isAccessible = true
                val editText = field.get(numberPicker) as EditText
                editText.textSize = textSize
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Configure pickers
        dialogBinding.numberPickerHours.apply {
            maxValue = 23
            minValue = 0
            value = hours
//            setNumberPickerTextSize(this, 24f) // Increase text size
        }
        dialogBinding.numberPickerMinutes.apply {
            maxValue = 59
            minValue = 0
            value = minutes
//            setNumberPickerTextSize(this, 24f)
        }
        dialogBinding.numberPickerSeconds.apply {
            maxValue = 59
            minValue = 0
            value = seconds
//            setNumberPickerTextSize(this, 24f)
        }

        builder.setPositiveButton("Set") { _, _ ->
            hours = dialogBinding.numberPickerHours.value
            minutes = dialogBinding.numberPickerMinutes.value
            seconds = dialogBinding.numberPickerSeconds.value
            formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            exposuretime.text = formattedTime
            remainingtime.text = formattedTime
        }

        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }
        builder.create().show()
    }*/
    /*private fun showCustomTimePickerDialog() {
        val binding = _binding ?: run {
            Log.e("Action Fragment", "Attempt to use uninitialized binding.")
            return
        }

        val dialogBinding = TimePickerDialogBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(requireContext()).setView(dialogBinding.root)

        // Configure pickers
        dialogBinding.numberPickerHours.apply {
            minValue = 0
            maxValue = 23
            value = hours
        }

        dialogBinding.numberPickerMinutes.apply {
            minValue = 0
            maxValue = 59
            value = minutes
        }

        dialogBinding.numberPickerSeconds.apply {
            minValue = 0
            maxValue = 59
            value = seconds
        }

        builder.setPositiveButton("Set", null)
        builder.setNegativeButton("Cancel") { dialog, _ ->
            dialog.dismiss()
        }

        val dialog = builder.create()
        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton?.apply {
                textSize = 25f
                setTextColor(Color.parseColor("#272643")) // Lavender
                setOnClickListener {
                    hours = dialogBinding.numberPickerHours.value
                    minutes = dialogBinding.numberPickerMinutes.value
                    seconds = dialogBinding.numberPickerSeconds.value
                    formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                    exposuretime.text = formattedTime
                    remainingtime.text = formattedTime
                    dialog.dismiss()
                }
            }

            negativeButton?.apply {
                textSize = 25f
                setTextColor(Color.RED)
            }
        }

        dialog.show()
    }*/
    private fun showCustomTimePickerDialog() {
        val binding = _binding ?: run {
            Log.e("Action Fragment", "Attempt to use uninitialized binding.")
            return
        }

        val dialogBinding = TimePickerDialogBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(requireContext()).setView(dialogBinding.root)

        dialogBinding.numberPickerHours.apply {
            minValue = 0
            maxValue = 23
            value = hours
        }

        dialogBinding.numberPickerMinutes.apply {
            minValue = 0
            maxValue = 59
            value = minutes
        }

        dialogBinding.numberPickerSeconds.apply {
            minValue = 0
            maxValue = 59
            value = seconds
        }

        builder.setPositiveButton("Set", null)
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }

        val dialog = builder.create()
        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton?.apply {
                textSize = 25f
                setTextColor(Color.parseColor("#272643")) // Lavender
                setOnClickListener {
                    hours = dialogBinding.numberPickerHours.value
                    minutes = dialogBinding.numberPickerMinutes.value
                    seconds = dialogBinding.numberPickerSeconds.value
                    formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                    exposuretime.text = formattedTime
                    remainingtime.text = formattedTime
                    dialog.dismiss()
                }
            }

            negativeButton?.apply {
                textSize = 25f
                setTextColor(Color.RED)
            }
        }

        dialog.show()
    }

    private fun convertToSeconds(time: String): Int {
        val parts = time.split(":").map { it.toIntOrNull() ?: 0 }
        return when (parts.size) {
            3 -> parts[0] * 3600 + parts[1] * 60 + parts[2] // HH:MM:SS
            2 -> parts[0] * 60 + parts[1] // MM:SS
            1 -> parts[0] // Just seconds
            else -> 0
        }
    }
    private fun validateInputs() {
        val isManualMode = mode == "Manual"
        val isAutoMode = mode == "Auto"
        val isAutoModeValid = isAutoMode && formattedTime.isNotEmpty() && convertToSeconds(formattedTime) >= 3
        val areFieldsFilled = sourceRpm.text.isNotEmpty() && collimatorRpm.text.isNotEmpty()

        // Toggle visibility of autoTurnOff based on mode
        autoTurnOff.isVisible = isAutoMode
//        modeSwitch.isChecked = false
//        startButton.isEnabled = areFieldsFilled && (isManualMode || isAutoModeValid)
    }


    /*private fun sendData(data: Array<String>) {
        val binding = _binding ?: run {
            Log.e("SettingsFragment", "Attempt to use uninitialized binding.")
            return
        }

        try {
            // Define addresses for each field
            val addresses = arrayOf("01", "02", "03")

            // Construct the data string with addresses, size of data, and values
            val dataBuilder = StringBuilder()
            var totalDataLength = 0

            for (i in data.indices) {
                var address = addresses[i]
                var value = data[i]

                if (i == 2) { // Assuming the third value is for time
                    if (mode== "Manual") { // Auto mode
                        value = "0"
                        val sizeOfData = String.format("%02d", value.length)
                        dataBuilder.append(address).append(sizeOfData).append(value)
                    } else { // Manual mode
                        val timeParts = value.split(":")
                        val hours = timeParts[0].toInt()
                        val minutes = timeParts[1].toInt()
                        val seconds = timeParts[2].toInt()
                        val totalSeconds = (hours * 3600) + (minutes * 60) + seconds
                        value = totalSeconds.toString()
                        val sizeOfData = String.format("%02d", value.length)
                        dataBuilder.append(address).append(sizeOfData).append(value)
                    }
                } else {
                    val sizeOfData = String.format("%02d", value.length)
                    dataBuilder.append(address).append(sizeOfData).append(value)
                }

                // Update total data length
                totalDataLength += 4 + value.length // 2 for address + 2 for sizeOfData + length of value
            }

            // Convert the total data length to a string and append
            val totalDataLengthStr = String.format("%04d", totalDataLength)
            val command: String = "82"
            val dataToSend = totalDataLengthStr + command + dataBuilder.toString()

            // Send data via UART
            (activity as? UserActivity)?.uartManager?.send(dataToSend)

        } catch (e: IOException) {
            Log.e("UART", "Error sending data", e)
        }
    }*/

    private fun sendRpmValues(rpm1: String, rpm2: String) {
        val binding = _binding ?: run {
            Log.e("SettingsFragment", "Attempt to use uninitialized binding.")
            return
        }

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
            sendUartDataAsString(dataToSend)
        } catch (e: IOException) {
            Log.e("UART", "Error sending RPM values", e)
        }
    }

    private fun sendTimeValue(time: String, mode: String) {
        val binding = _binding ?: run {
            Log.e("SettingsFragment", "Attempt to use uninitialized binding.")
            return
        }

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

            sendUartDataAsString(dataToSend)

        } catch (e: IOException) {
            Log.e("UART", "Error sending time value", e)
        }
    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @param param1 Parameter 1.
         * @param param2 Parameter 2.
         * @return A new instance of fragment ActionFragment.
         */
        // TODO: Rename and change types and number of parameters
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            ActionFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden) { // Show the dialog only when fragment is visible
//            showSampleEntryDialog()
        }
        updateLoadingBar() // Update UI based on stored values

    }

    override fun onResume() {
        super.onResume()
//        activityCallback?.uartManager?.startReading(requireActivity())
        startFeedbackChecking()
        observeUartData()
        updateUIFromSharedPreferences()
        sharedPreferences2.registerOnSharedPreferenceChangeListener { _, key ->
            if (key == "isTimerCompleted" || key == "isTimerRunning" || key == "isError") {
                updateLoadingBar() // Refresh UI when the value changes
            }
        }
    }
    // Stop checking when fragment is paused (to avoid memory leaks)
    override fun onPause() {
        super.onPause()
        stopFeedbackChecking()
    }
    /*fun showExperimentCompletedDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Success")
            .setMessage("Experiment completed successfully")
            .setPositiveButton("OK") { _, _ ->
                showNextExperimentPrompt()
            }
            .setCancelable(false)
            .show()
    }*/
    fun showExperimentCompletedDialog() {
        val title = SpannableString("Success").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val message = SpannableString("Experiment completed successfully").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("OK", null)
            .create()

        dialog.setOnShowListener {
            val okButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            var secondsRemaining = 5
            val handler = Handler(Looper.getMainLooper())

            okButton.setTextColor(Color.parseColor("#272643")) // Lavender
            okButton.textSize = 25f
            okButton.text = "OK ($secondsRemaining)"

            val countdownRunnable = object : Runnable {
                override fun run() {
                    secondsRemaining--
                    if (secondsRemaining > 0) {
                        okButton.text = "OK ($secondsRemaining)"
                        handler.postDelayed(this, 1000)
                    } else {
                        dialog.dismiss()
                        handlePostExperimentAction()
                    }
                }
            }

            handler.postDelayed(countdownRunnable, 1000)

            okButton.setOnClickListener {
                handler.removeCallbacksAndMessages(null)
                dialog.dismiss()
                handlePostExperimentAction()
            }
        }
        dialog.show()
    }

    private fun handlePostExperimentAction() {
        if (modeSwitch.isChecked) {
            val stopData = "0001550"
            val heliumStopData = "0001440"
//            stopMonitoring()
//            activityCallback?.enableButton()
//            sendUartDataAsString(heliumStopData)
            stopButton.isEnabled = false
            // Send delayedData after 1 second
            Handler(Looper.getMainLooper()).postDelayed({
                sendUartDataAsString(stopData)
            }, 1000)
            // Skip prompt, go to login
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        } else {
            showNextExperimentPrompt()
        }
    }

    private fun showNextExperimentPrompt() {
        val title = SpannableString("Next Experiment").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val message = SpannableString("Do you want to do next experiment?").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val alertDialog = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Yes") { _, _ ->
                setButton.isEnabled = true
                showSampleEntryDialog()
            }
            .setNegativeButton("No") { _, _ ->
//                val stopData = "0001550"
//                stopMonitoring()
//                (activity as? UserActivity)?.uartManager?.send(stopData)
//                stopButton.isEnabled = false
//                setButton.isEnabled = false
                stopsystem()
//                waitForMotorsToStop()
//                activityCallback?.gotoTimer()
            }
            .setCancelable(false)
            .create()

        alertDialog.setOnShowListener {
            val positiveButton = alertDialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = alertDialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            // Set text size for buttons
            positiveButton.textSize = 25f
            negativeButton.textSize = 25f

            // Set colors for buttons
            positiveButton.setTextColor(Color.parseColor("#272643")) // Lavender
            negativeButton.setTextColor(Color.RED) // Red

            // Set text size for title and message
            alertDialog.findViewById<TextView>(android.R.id.title)?.textSize = 25f
            alertDialog.findViewById<TextView>(android.R.id.message)?.textSize = 25f
        }

        alertDialog.show()
    }

    private fun waitForMotorsToStop() {
        val handler = Handler(Looper.getMainLooper())
        val checkInterval = 500L // Check every 500ms
        setButton.isEnabled = false
        experimentCompleted = true  // Block setButton until next Start

        handler.post(object : Runnable {
            override fun run() {
                val rpm1Value = fbrpm1TextView.text.toString().toIntOrNull() ?: 0
                val rpm2Value = fbrpm2TextView.text.toString().toIntOrNull() ?: 0

                if (rpm1Value == 0 && rpm2Value == 0) {
                    // Both motors have stopped
                    activityCallback?.enableButton()
                    setClicked = false
                } else {
                    // Keep checking
                    handler.postDelayed(this, checkInterval)
                }
            }
        })
    }

    private fun updateUIFromSharedPreferences() {
        val sharedPreferences = requireActivity().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        rpm1 = sharedPreferences.getString(KEY_SOURCE_MOTOR,"100")?: "0" // Default value 0
        rpm2 = sharedPreferences.getString(KEY_COLLIMATOR_MOTOR,"100")?: "0"
        mfc = sharedPreferences.getString(KEY_MASS_FLOW_RATE,"0")?: "0"

        Log.e("ActionFragment", "Updated RPM1:$rpm1, RPM2:$rpm2, MFC:$mfc")

        // Set values to UI elements
        sourceRpm.text = rpm1
        collimatorRpm.text = rpm2
        heliumFlowRate.text = mfc
    }
    private fun observeUartData() {
        sharedViewModel.uartData.observe(viewLifecycleOwner) { extractedValues ->
/*            fbrpm1TextView.text = extractedValues["01"] ?: "0"
            fbrpm2TextView.text = extractedValues["02"] ?: "0"*/
            val state = extractedValues["03"] ?: "N/A"
            fbshutterTextView.text = when (state) {
                "0" -> "Opened"
                "1" -> "Closed"
                else -> "N/A"
            }
            fbmfcTextview.text = extractedValues["04"] ?: "0"

//            Log.d("Irradiation fragment", "$fbrpm1TextView.text, $fbrpm2TextView.text, $fbshutterTextView.text, $fbmfcTextview.text")
        }
    }


    //database

    /* private fun logSampleToDatabase(sampleName: String, sampleId: String) {
         // Get the current username from UserActivity
         val username = (activity as? UserActivity)?.getCurrentUsername() ?: "Unknown"

         // Combine sample name and ID
         val sampleNameId = "$sampleName $sampleId"

         // Log the sample entry to the database
         currentSampleId = databaseHelper.logSampleEntry2(username, sampleNameId)

         // Get the latest iteration number for this sample
         val cursor = databaseHelper.getReadableDatabase().rawQuery(
             "SELECT " + DatabaseHelper.SAMPLE_ITERATION_NO + " FROM " + DatabaseHelper.SAMPLE_TABLE +
                     " WHERE " + DatabaseHelper.SAMPLE_SI_NO + "=?",
             arrayOf(currentSampleId.toString())
         )

         if (cursor.moveToFirst()) {
             currentIteration = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_ITERATION_NO))
         }
         cursor.close()

         // Update the UI to show the iteration number
         updateSampleNameWithIteration(sampleName, sampleId)

         Log.d("ActionFragment", "New sample logged with ID: $currentSampleId, Iteration: $currentIteration")
     }*/

    private fun logSampleToDatabase(sampleName: String, sampleId: String, isUpdating: Boolean) {
        val username = (activity as? UserActivity)?.getCurrentUsername() ?: "Unknown"
        val sampleNameId = "$sampleName $sampleId"

        if (isUpdating && currentSampleId != -1L) {
            // Update existing sample entry instead of inserting new one
            databaseHelper.updateSampleEntry(currentSampleId, sampleNameId)
            Log.d("ActionFragment", "Sample updated with ID: $currentSampleId")
        } else {
            // Insert a new sample entry
            currentSampleId = databaseHelper.logSampleEntry2(username, sampleNameId)

            val cursor = databaseHelper.getReadableDatabase().rawQuery(
                "SELECT ${DatabaseHelper.SAMPLE_ITERATION_NO} FROM ${DatabaseHelper.SAMPLE_TABLE} WHERE ${DatabaseHelper.SAMPLE_SI_NO}=?",
                arrayOf(currentSampleId.toString())
            )

            if (cursor.moveToFirst()) {
                currentIteration = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_ITERATION_NO))
            }
            cursor.close()
            Log.d("ActionFragment", "New sample logged with ID: $currentSampleId, Iteration: $currentIteration")
        }

        updateSampleNameWithIteration(sampleName, sampleId)
    }


    // Add this method to update the sample name display with iteration number
    private fun updateSampleNameWithIteration(name: String, id: String) {
        if (currentIteration > 1) {
            // If this is not the first iteration, append the iteration number
            samplename.text = name//"$name (Iteration $currentIteration)"
            sampleid.text = id
        } else {
            // First iteration - just use the original names
            samplename.text = name
            sampleid.text = id
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        val stopData = "0001550"
        sendUartDataAsString(stopData)
        _binding = null
    }
}