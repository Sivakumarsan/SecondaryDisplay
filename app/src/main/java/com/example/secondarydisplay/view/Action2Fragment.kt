package com.example.secondarydisplay.view

import android.animation.ArgbEvaluator
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.hardware.usb.UsbManager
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
import android.view.Gravity
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ProgressBar
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.getSystemService
import androidx.core.view.isVisible
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.alphasoft.view.ActionFragment
import com.example.alphasoft.viewmodel.TimerViewModel
import com.example.alphasoft.viewmodel.TimerViewModelFactory
import com.example.secondarydisplay.DatabaseHelper
import com.example.secondarydisplay.LoginActivity
import com.example.secondarydisplay.R
import com.example.secondarydisplay.SecureAdminPreferences
import com.example.secondarydisplay.databinding.FragmentAction2Binding
import com.example.secondarydisplay.databinding.TimePickerDialogBinding
import com.example.secondarydisplay.usb.UsbServiceManager
import com.example.secondarydisplay.viewmodel.SharedViewModel
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException
import java.util.LinkedList
import kotlin.system.exitProcess

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [ActionFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class Action2Fragment : Fragment() {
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
    private lateinit var infoButton: ImageButton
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

    private val recentMfcFlows = LinkedList<Int>()
    private val recentRpm1 = ArrayDeque<Int>()
    private val recentRpm2 = ArrayDeque<Int>()

    private var monitoringActive = false  // To track Start and Stop state
    private var warmUpPeriod = true // Flag to track the warm-up period
    private var popupShown = false  // Flag to track if the popup is already shownprivate var irradiationStarted = false  // Global flag to track if startIrradiation has been called
    private var irradiationStarted = false  // Global flag to track if startIrradiation has been called
    private var monitoringStartTime = 0L
    private lateinit var remarks : String

    private val handler = Handler(Looper.getMainLooper())
    private var feedbackCheckRunnable: Runnable? = null
    private var isCheckingFeedback = false
    private var firstRun = true

    private var _binding: FragmentAction2Binding? = null
    private val binding get() = _binding!!
    private var param1: String? = null
    private var param2: String? = null

    private lateinit var authenticationPassword: String
    private var showSampleEntryAfterStop = false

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

    private lateinit var setautotimeset1: TextView
    private lateinit var remainingtimeset1: TextView
    private lateinit var operationaltime1: TextView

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

    private var isStoppedManually = false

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
    private var timerHandler: android.os.Handler = android.os.Handler(Looper.getMainLooper())
    private var elapsedTime: Long = 0 // Stores elapsed time in milliseconds
    private var isTimerRunning = false
    private var countdownTimer: CountDownTimer? = null
    private var setClicked = false
    private var experimentCompleted = false
    private var finalOperationalTime: String = "00:00:00"
    private var finalExposureTime: String = "00:00:00"
    private lateinit var finalmode: String

    private var countdownTimer2: CountDownTimer? = null
    private var isAutoTimerRunning = false
    private var isAutoFnRunning = false
    private var hasIrradiationStarted = false // <-- Track if system has already started
    private var isMotorStoppedTemporarily = false

    private var cycles: List<Cycle> = emptyList()
    private val cycleList = mutableListOf<Pair<String, String>>() // Pair<exposure, timeOff>
    private var currentStageIndex = 0 // 0 → First Exposure, 1 → First TimeOff, 2 → Second Exposure, ...
    // Add these variables at the class level in ActionFragment
    private lateinit var databaseHelper: DatabaseHelper
    private var currentSampleId: Long = -1  // To track the current sample ID
    private var currentIteration: Int = 1   // To track the current iteration number
    private val experimentIssues = mutableListOf<String>()  // To track experiment issues

    private var cycleStatusDialog: AlertDialog? = null
    private var cycleStatusUpdateHandler: Handler? = null
    private var cycleStatusUpdateRunnable: Runnable? = null

    private var popupWindow: PopupWindow? = null
    private var USBState: Boolean = false

    private val usbCheckHandler = Handler(Looper.getMainLooper())
    private var usbDisconnectedPopupShown = false
    private val usbCheckIntervalMs = 2000L // check every 2 seconds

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
        _binding = FragmentAction2Binding.inflate(inflater, container, false)
        return binding.root
    }

    private val usbCheckRunnable = object : Runnable {
        override fun run() {
            val usbManager = requireContext().getSystemService(Context.USB_SERVICE) as UsbManager
            val isAccessoryConnected = usbManager.accessoryList?.isNotEmpty() == true

            if (!isAccessoryConnected && !usbDisconnectedPopupShown) {
                usbDisconnectedPopupShown = true
                showUsbDisconnectedDialog()
            }

            if (!usbDisconnectedPopupShown) {
                usbCheckHandler.postDelayed(this, usbCheckIntervalMs)
            }
        }
    }

    private fun showUsbDisconnectedDialog() {
        val message = if (mode.equals("Manual", ignoreCase = true)) {
            "USB connection lost. System stopped. Do you want to save the experiment?"
        } else {
            "USB connection lost. The experiment will be completed as per last instruction. Do you want to save the experiment?"
        }

        remarks = "USB got disconnected"
        finalOperationalTime = operationaltime.text.toString()
        finalExposureTime = exposuretime.text.toString()
        val dialog = AlertDialog.Builder(requireContext())
            .setTitle("USB Disconnected")
            .setMessage(message)
            .setPositiveButton("Yes", null) // We'll override later
            .setNegativeButton("No", null)
            .setCancelable(false)
            .create()

/*        dialog.setOnShowListener {
            // Change message text size
            dialog.findViewById<TextView>(android.R.id.message)?.apply {
                textSize = 25f // 25sp
            }

            // Change button text color to lavender
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.apply {
                setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar)) // Lavender color
                textSize = 25f
            }
        }*/

        dialog.setOnShowListener {
            dialog.findViewById<TextView>(android.R.id.message)?.apply {
                textSize = 25f // 25sp
            }
            val yesButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val noButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            yesButton.textSize = 25f
            noButton.textSize = 25f
            yesButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            noButton.setTextColor(Color.RED)

            yesButton.setOnClickListener {
                val sampleNameText = samplename.text.toString().trim()
                val sampleIdText = sampleid.text.toString().trim()

                if (sampleNameText.isEmpty() || sampleNameText == "Enter sample name" ||
                    sampleIdText.isEmpty() || sampleIdText == "Enter sample ID"
                ) {
                    dialog.dismiss()
                    showSampleEntryDialog2 {
                        saveExperimentToDatabase2()
//                        handlePostExperimentAction2()
                    }
                } else {
                    saveExperimentToDatabase2()
//                    handlePostExperimentAction2()
                    dialog.dismiss()
                }
            }
            noButton.setOnClickListener{
                handlePostExperimentAction2()
                dialog.dismiss()
            }
        }
        dialog.show()
        Log.e("USB_MONITOR", message)
    }

    private fun closeApp() {
        requireActivity().finishAffinity()
        exitProcess(0)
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
        val userActivity = activity as? UserActivity
        userActivity?.getUsbStatusLiveData()?.observe(viewLifecycleOwner) { isConnected ->
            if (isConnected) {
                USBState = true
                Toast.makeText(requireContext(), "USB is connected", Toast.LENGTH_SHORT).show()
            } else {
                USBState = false
                Toast.makeText(requireContext(), "USB is disconnected", Toast.LENGTH_SHORT).show()
            }
        }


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

        setautotimeset1 = binding.setautotimeset1
        remainingtimeset1 = binding.remainingtimeset1
        operationaltime1 = binding.operationaltime1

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

        infoButton = binding.infoButton

        //declaration elements
        sourceRpm.setText(rpm1)
        collimatorRpm.setText(rpm2)
        heliumFlowRate.setText(mfc)

        // Observe UART data and update UI
        sharedViewModel.uartData.observe(viewLifecycleOwner) { extractedValues ->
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
            checkMotorStatus(rpm1Value, rpm2Value)
        }
        updateLoadingBar() // Update UI based on stored values
        // Disable other controls initially
        setControlsEnabled(true)
        resetCycleInputs()
        // Show dialog when fragment appears
//        showSampleEntryDialog()
        infoButton.setOnClickListener{
            setupInfoButton()
        }

        samplename.setOnClickListener{
            showSampleEntryDialog()
        }
        sampleid.setOnClickListener{
            showSampleEntryDialog()
        }
        // Create Spinner Items
        val items = listOf("Auto", "Manual", "Cyclic") // Replace with actual options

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
                if (mode == "Cyclic") {
//                    setautotimeset1.setText("Cycle details")
                    remainingtimeset1.setText("Exposure status")
                    operationaltime1.setText("Remaining Time")
                    exposuretime.hint = "Set Cycle"
                }
                else { //if(mode == "Auto")
//                    setautotimeset1.setText("Exposure time")
                    remainingtimeset1.setText("Remaining time")
                    operationaltime1.setText("Operational time")
                    exposuretime.hint = "Select Time"
                }
//                Toast.makeText(requireContext(), "Selected Mode: $mode", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: Handle no selection
            }
        }

        remainingtime.setOnClickListener {
            if (hasIrradiationStarted && mode == "Cyclic") {
                val cycles = cycleList.map { (exp, off) ->
                    Cycle(parseTimeToMillis(exp), if (off.isBlank()) 0L else parseTimeToMillis(off))
                }
                showCycleStatusDialog(cycles, currentStageIndex)
            }
        }

        // Show custom time picker dialog
//        exposuretime.setOnClickListener { showCustomTimePickerDialog() }
        exposuretime.setOnClickListener {
            /*if(mode == "Auto") {
                showCustomTimePickerDialog { selectedTime ->
                    exposuretime.setText(selectedTime) // or .text = ... if it's a TextView
                    remainingtime.text = selectedTime  // if you also want to update this
                }
            }*/
            if (mode == "Auto") {
                showCustomTimePickerDialog(
                    currentValue = exposuretime.text.toString()
                ) { selectedTime ->
                    exposuretime.setText(selectedTime) // ✅ Set the selected time
                    remainingtime.text = selectedTime  // ✅ Optionally update this as well
                }
            }

            else if(mode == "Cyclic"){
                showCyclePopup()
            }
        }
        exposuretime.addTextChangedListener { validateInputs() }

        exposuretime.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                timeValue = s.toString().trim()

                /*if (timeValue.isEmpty()) {
                    exposuretime.error = "Time is required"
                } else {
                    val totalSeconds = convertToSeconds(timeValue)
                    if (totalSeconds < 2) {
                        exposuretime.error = "Time should be at least 2 seconds"
//                        Toast.makeText(requireContext(), "Time should be at least 3 seconds", Toast.LENGTH_SHORT).show()
                    } else {
                        exposuretime.error = null // Clears error if input is valid
                    }
                }*/
                if (mode == "Auto") {
                    if (timeValue.isEmpty()) {
                        exposuretime.error = "Time is required"
                    } else {
                        val totalSeconds = convertToSeconds(timeValue)
                        if (totalSeconds < 2) {
                            exposuretime.error = "Time should be at least 2 seconds"
                        } else {
                            exposuretime.error = null // Clear error
                        }
                    }
                } else if (mode == "Cyclic") {
                    if (timeValue != "Cycle entered") {
                        exposuretime.error = "Please enter cycles"
                    } else {
                        exposuretime.error = null // Clear error
                    }
                } else {
                    // Optional: Clear error in other modes
                    exposuretime.error = null
                }

            }
            override fun afterTextChanged(s: Editable?) {}
        })

        setButton.setOnClickListener {
            isCompleted = sharedPreferences2.getBoolean("isTimerCompleted", false)
            isRunning = sharedPreferences2.getBoolean("isTimerRunning", false)
            isOverride = sharedPreferences2.getBoolean("isOverride", false)

            val exposureText = exposuretime.text.toString()
            val allValid = cycleList.withIndex().all { (index, it) ->
                val isLast = index == cycleList.lastIndex
                it.first.isNotBlank() && (isLast || it.second.isNotBlank())
            }

            /*if ((mode == "Auto" && (timeValue.isEmpty() || convertToSeconds(timeValue) < 2))) //||samplename.text.toString().isEmpty() || sampleid.text.toString().isEmpty()
            {
                Toast.makeText(requireContext(), "Please fill in all fields", Toast.LENGTH_SHORT)
                    .show()
                return@setOnClickListener
            }*/
            val messageBuilder = StringBuilder("Please fill in the following fields:\n\n")
            var hasError = false

            if (mode == "Auto" && (timeValue.isEmpty() || convertToSeconds(timeValue) < 2)) {
                messageBuilder.append("- Enter valid Exposure Time (minimum 2 seconds)\n")
                hasError = true
            }

            if (mode == "Cyclic" && (exposureText != "Cycle entered" || !allValid)) {
                messageBuilder.append("- Incomplete cycle entries found\n")
                hasError = true
            }

            if (hasError) {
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

            /*if (currentSampleId != -1L) {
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
            }*/

            if (isOverride || isCompleted) {
                startMonitoring()
                setClicked = true
                setButton.isEnabled = false
                setControlsEnabled(false)
            } else {
                startMonitoring()
                setClicked = true
                setButton.isEnabled = false
                setControlsEnabled(false)
                /*val dialogBuilder = AlertDialog.Builder(requireContext())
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
                dialog.show()*/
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
                    waitForMotorsToStop()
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
//            sendUartDataAsString(openData)
            sendUartDataAsStringForManual(openData)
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

    private fun showCyclePopup() {
        val inflater = LayoutInflater.from(requireContext())
        val dialogView = inflater.inflate(R.layout.popup_cycle_input, null)

        val cycleContainer = dialogView.findViewById<LinearLayout>(R.id.cycleContainer)
        val enterButton = dialogView.findViewById<Button>(R.id.enterButton)
        val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
        val saveButton = dialogView.findViewById<Button>(R.id.saveButton)
        val loadButton = dialogView.findViewById<Button>(R.id.loadButton)

        cycleContainer.removeAllViews()

        if (cycleList.isEmpty()) {
            addCycleRow(cycleContainer)
            addCycleRow(cycleContainer) // Always start with one ➕ row
        } else {
            loadCyclesIntoContainer(cycleContainer, cycleList)
        }


        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()

        enterButton.setOnClickListener {
            val valid = validateCycleInputs(cycleContainer)
            if (valid) {
                saveCyclesAndDismiss(cycleContainer, dialog)
//                Toast.makeText(requireContext(), "Cyclic Exposure settings Entered", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }

        saveButton.setOnClickListener {
            val valid = validateCycleInputs(cycleContainer)
            if (!valid) {
//                Toast.makeText(requireContext(), "Fill all fields before saving.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val input = EditText(requireContext()).apply {
                hint = "Enter name"
                textSize = 25f
                setPadding(30, 20, 30, 20)
            }

            val nameDialog = AlertDialog.Builder(requireContext())
                .setTitle("Save Cycle")
                .setView(input)
                .setCancelable(false)
                .setPositiveButton("Save") { _, _ ->
                    val name = input.text.toString().trim()
                    if (name.isEmpty()) {
                        Toast.makeText(requireContext(), "Name cannot be empty", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    val existingNames = databaseHelper.getAllCycleNames()

                    if (existingNames.contains(name)) {
                        val confirmDialog = AlertDialog.Builder(requireContext())
                            .setTitle("Overwrite Cycle?")
                            .setMessage("A cycle with the name \"$name\" already exists.\nDo you want to overwrite it?")
                            .setCancelable(false)
                            .setPositiveButton("Yes") { _, _ ->
                                saveCycleWithName(name, cycleContainer)
                            }
                            .setNegativeButton("No", null)
                            .create()

                        confirmDialog.setOnShowListener {
                            styleDialogButtons(confirmDialog)
                            // 🔥 Set message text size
                            val messageView = confirmDialog.findViewById<TextView>(android.R.id.message)
                            messageView?.apply {
                                textSize = 25f
                            }
                        }

                        confirmDialog.show()
                    } else {
                        saveCycleWithName(name, cycleContainer)
                    }
                }
                .setNegativeButton("Cancel", null)
                .create()

            nameDialog.setOnShowListener {
                styleDialogButtons(nameDialog)
            }

            nameDialog.show()
        }

        loadButton.setOnClickListener {
            val names = databaseHelper.getAllCycleNames()
            if (names.isEmpty()) {
                Toast.makeText(requireContext(), "No saved cycles", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val adapter = object : ArrayAdapter<String>(
                requireContext(),
                android.R.layout.simple_list_item_1,
                names
            ) {
                override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                    val view = super.getView(position, convertView, parent) as TextView
                    view.textSize = 25f
                    return view
                }
            }

            val mainDialog = AlertDialog.Builder(requireContext())
                .setTitle("Load Cycle")
                .setAdapter(adapter) { _, which ->
                    val selectedName = names[which]

                    val optionsDialog = AlertDialog.Builder(requireContext())
                        .setTitle("Do you want to select this settings?")
                        .setMessage("Selected cycle: \"$selectedName\"")
                        .setCancelable(false)
                        .setPositiveButton("Load") { _, _ ->
                            val json = databaseHelper.getCycleDataByName(selectedName)
                            if (json != null) {
                                val type = object : TypeToken<List<Pair<String, String>>>() {}.type
                                val loadedList: List<Pair<String, String>> = Gson().fromJson(json, type)

                                cycleList.clear()
                                cycleList.addAll(loadedList)

                                cycleContainer.removeAllViews()
                                loadCyclesIntoContainer(cycleContainer, cycleList)

//                                Toast.makeText(requireContext(), "Loaded $selectedName", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(requireContext(), "Failed to load", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNegativeButton("Delete") { _, _ ->
                            val deleted = databaseHelper.deleteCycleByName(selectedName)
                            if (deleted) {
                                Toast.makeText(requireContext(), "Deleted $selectedName", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(requireContext(), "Delete failed", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .setNeutralButton("Cancel", null)
                        .create()

                    optionsDialog.setOnShowListener {
                        styleDialogButtons(optionsDialog)

                        val messageView = optionsDialog.findViewById<TextView>(android.R.id.message)
                        messageView?.apply {
                            textSize = 25f  // 🔥 Set message text size
                        }
                    }

                    optionsDialog.show()
                }
                .setNegativeButton("Cancel", null)
                .create()

            mainDialog.setOnShowListener {
                styleDialogButtons(mainDialog)
            }

            mainDialog.show()
        }

        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun styleDialogButtons(dialog: AlertDialog) {
        val pos = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
        val neg = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
        val neu = dialog.getButton(AlertDialog.BUTTON_NEUTRAL)

        pos?.apply {
            textSize = 25f
            setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
        }
        neg?.apply {
            textSize = 25f
            setTextColor(Color.RED)
        }
        neu?.apply {
            textSize = 25f
            setTextColor(Color.DKGRAY)
        }

        val titleId = requireContext().resources.getIdentifier("alertTitle", "id", "android")
        val titleView = dialog.findViewById<TextView>(titleId)
        titleView?.apply {
            textSize = 25f
            setTextColor(Color.BLACK)
        }
    }

    data class Cycle(
        public val exposureTimeMillis: Long,
        public val timeOffMillis: Long // 0 for End Cycle
    )

    private fun parseTimeToMillis(time: String): Long {
        val parts = time.split(":").map { it.toIntOrNull() ?: 0 }
        val h = parts.getOrNull(0) ?: 0
        val m = parts.getOrNull(1) ?: 0
        val s = parts.getOrNull(2) ?: 0
        return ((h * 3600) + (m * 60) + s) * 1000L
    }

    private fun validateCycleInputs(container: LinearLayout): Boolean {
        val rowCount = container.childCount

        return (0 until rowCount).all { index ->
            val row = container.getChildAt(index)

            // ➕ Skip the last add row
            val isLastRow = index == rowCount - 1
            val isAddRow = row.findViewById<ImageButton>(R.id.rowActionButton)
                .drawable.constantState == requireContext().getDrawable(android.R.drawable.ic_input_add)?.constantState

            if (isLastRow && isAddRow) {
                return@all true // ✅ Skip the ➕ row from validation
            }

            val exposure = row.findViewById<TextView>(R.id.exposureTimeEdit).text.toString()
            val timeOff = row.findViewById<TextView>(R.id.timeOffEdit)?.text?.toString() ?: ""

            // ✅ Exposure should not be blank
            // ✅ TimeOff should be filled except for the last data row (which you now control separately)
            exposure.isNotBlank() && timeOff.isNotBlank()
        }
    }

    fun saveCycleWithName(name: String, container: LinearLayout) {
        val newCycleList = mutableListOf<Pair<String, String>>()

        for (i in 0 until container.childCount) {
            val row = container.getChildAt(i)
            val exposure = row.findViewById<TextView>(R.id.exposureTimeEdit)?.text.toString()
            val timeOff = row.findViewById<TextView>(R.id.timeOffEdit)?.text?.toString() ?: ""

            newCycleList.add(Pair(exposure, timeOff))
        }

        val json = Gson().toJson(newCycleList)
        val success = databaseHelper.saveOrUpdateCycleConfig(name, json)

        if (success) {
            cycleList.clear()
            cycleList.addAll(newCycleList)
//            Toast.makeText(requireContext(), "Cycle saved as $name", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(requireContext(), "Save failed", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveCyclesAndDismiss(container: LinearLayout, dialog: AlertDialog?) {
        cycleList.clear()
        for (i in 0 until container.childCount) {
            val row = container.getChildAt(i)
            val label = row.findViewById<TextView>(R.id.operationLabel).text.toString()

            val exposure = row.findViewById<TextView>(R.id.exposureTimeEdit).text.toString()
            val timeOffEdit = row.findViewById<TextView>(R.id.timeOffEdit)

            val timeOff = if (label == "End Cycle") "" else timeOffEdit?.text?.toString() ?: ""

            cycleList.add(Pair(exposure, timeOff))
        }

        exposuretime.text = "Cycle entered"
//        Toast.makeText(requireContext(), "All inputs valid. Submitting...", Toast.LENGTH_SHORT).show()
        dialog?.dismiss()
    }

    private fun loadCyclesIntoContainer(container: LinearLayout, cycles: List<Pair<String, String>>) {
        container.removeAllViews()

        for ((index, pair) in cycles.withIndex()) {
            val row = addCycleRow(container)
            val exposureEdit = row.findViewById<TextView>(R.id.exposureTimeEdit)
            val timeOffEdit = row.findViewById<TextView>(R.id.timeOffEdit)

            exposureEdit.setText(pair.first)

            // 🔥 Only set time-off if NOT last row
            if (index != cycles.lastIndex) {
                timeOffEdit.setText(pair.second)
            }
        }

//        addCycleRow(container) // Add ➕ row at end always

        updateCycleLabels(container)
    }

    private fun executeCycles(cycles: List<Cycle>) {
        val openData = "0001331"
        val closeData = "0001330"
        val stopData = "0001550"
        val startData = "0001551"

        isStoppedManually = false
        // Step 1: Build cycle data string
        val cycleCount = cycles.size
        val cycleData = cycles.joinToString(separator = ";") { cycle ->
            val exposureSec = (cycle.exposureTimeMillis / 1000).toInt()
            val restSec = (cycle.timeOffMillis / 1000).toInt()
            "$exposureSec,$restSec"
        }

        val finalCommand = "CYCLE|$cycleCount|$cycleData;"
        sendUartDataAsStringForCycle(finalCommand)


        lifecycleScope.launch {
            for ((index, cycle) in cycles.withIndex()) {
                if (isStoppedManually) break

                val cycleNum = index + 1
                val isLastCycle = index == cycles.lastIndex

                // === EXPOSURE PHASE ===
                currentStageIndex = index * 2
                remainingtime.text = "E$cycleNum:In Exposure"

                if (index == 0) {
                    // 🔥 Add 5 seconds delay before sending the first open command
//                    delay(5000)
                }

//                sendUartDataAsString(openData)

                delayWithCountdown(cycle.exposureTimeMillis)
                if (isStoppedManually) break

                // === CLOSE or STOP ===
                remainingtime.text = if (isLastCycle) "Cycle $cycleNum:STOP" else "Cycle $cycleNum:CLOSE"
                if (isLastCycle) {
                    stopIrradiation()
                } else {
//                    sendUartDataAsString(closeData)
                }
                if (isStoppedManually) break

                // === TIME-OFF ===
                if (!isLastCycle && cycle.timeOffMillis > 0) {
                    currentStageIndex = index * 2 + 1
                    remainingtime.text = "E$cycleNum:In Hibernation"

                    if (cycle.timeOffMillis >= 5 * 60 * 1000) {
                        handleTimeOffWithRestart(cycle.timeOffMillis)
                        monitoringActive = true
                    } else {
                        delayWithCountdown(cycle.timeOffMillis)
                        if (isStoppedManually) break
                    }
                }
            }

            if (isStoppedManually) {
                remainingtime.text = "Stopped by User"
                resetsytem()
                operationaltime.text = "00:00:00"
//                Toast.makeText(requireContext(), "Cycle stopped by user.", Toast.LENGTH_SHORT).show()
                if (cycleStatusDialog?.isShowing == true) {
                    cycleStatusDialog?.dismiss()
                }
            } else {
                remainingtime.text = "Cycle Complete"
                operationaltime.text = "00:00:00"
//                Toast.makeText(requireContext(), "All cycles completed.", Toast.LENGTH_SHORT).show()
                if (cycleStatusDialog?.isShowing == true) {
                    cycleStatusDialog?.dismiss()
                }
            }
        }
    }
    /*private fun executeCycles(cycles: List<Cycle>) {
        isStoppedManually = false

        // Step 1: Build cycle data string
        val cycleCount = cycles.size
        val cycleData = cycles.joinToString(separator = ";") { cycle ->
            val exposureSec = (cycle.exposureTimeMillis / 1000).toInt()
            val restSec = (cycle.timeOffMillis / 1000).toInt()
            "$exposureSec,$restSec"
        }

        val finalCommand = "CYCLE|$cycleCount|$cycleData;"
        sendUartDataAsStringForCycle(finalCommand)

        // Step 2: Show cycle progress locally (optional)
        lifecycleScope.launch {
            for ((index, cycle) in cycles.withIndex()) {
                if (isStoppedManually) break

                val cycleNum = index + 1
                currentStageIndex = index * 2
                remainingtime.text = "E$cycleNum:In Exposure"

                delayWithCountdown(cycle.exposureTimeMillis)
                if (isStoppedManually) break

                if (cycle.timeOffMillis > 0 && index != cycles.lastIndex) {
                    currentStageIndex = index * 2 + 1
                    remainingtime.text = "E$cycleNum:In Hibernation"
                    delayWithCountdown(cycle.timeOffMillis)
                    if (isStoppedManually) break
                }
            }

            if (isStoppedManually) {
                remainingtime.text = "Stopped by User"
                resetsytem()
                operationaltime.text = "00:00:00"
                cycleStatusDialog?.dismiss()
            } else {
                remainingtime.text = "Cycle Complete"
                operationaltime.text = "00:00:00"
                cycleStatusDialog?.dismiss()
            }
        }
    }*/

    private fun resetCycleInputs() {
        cycleList.clear()
    }
    private suspend fun handleTimeOffWithRestart(durationMillis: Long) {
        val stopData = "0001550"
        val startData = "0001551"

        isMotorStoppedTemporarily = true // 🔥 Mark as temporarily stopped
        monitoringActive = false

        sendUartDataAsString(stopData)
        var remaining = durationMillis
        val interval = 1000L

        while (remaining >= 0) {
            if (isStoppedManually) break

            // 🔥 Send start 1 minute before completion
            if (remaining == 60 * 1000L) {
                sendUartDataAsString(startData)
                isMotorStoppedTemporarily = false // 🔥 Back to running
            }

            val seconds = (remaining / 1000) % 60
            val minutes = (remaining / (1000 * 60)) % 60
            val hours = (remaining / (1000 * 60 * 60))

            val formatted = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            withContext(Dispatchers.Main) {
                operationaltime.text = formatted
            }

            delay(interval)
            remaining -= interval
        }
    }

    private suspend fun delayWithCountdown(durationMillis: Long) {
        var remaining = durationMillis
        val interval = 1000L

        while (remaining >= 0) {
            if (isStoppedManually) {
                break  // 🔥 Exit the delay loop if stopped manually
            }

            val seconds = (remaining / 1000) % 60
            val minutes = (remaining / (1000 * 60)) % 60
            val hours = (remaining / (1000 * 60 * 60))

            val formatted = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            withContext(Dispatchers.Main) {
                operationaltime.text = formatted
            }

            delay(interval)
            remaining -= interval
        }
    }
    private suspend fun startCountdown(durationMillis: Long, textView: TextView) {
        var remaining = durationMillis

        while (remaining >= 0) {
            val seconds = (remaining / 1000) % 60
            val minutes = (remaining / (1000 * 60)) % 60
            val hours = (remaining / (1000 * 60 * 60))

            val formatted = String.format("%02d:%02d:%02d", hours, minutes, seconds)
            withContext(Dispatchers.Main) {
                textView.text = formatted
            }

            delay(1000)
            remaining -= 1000
        }
    }

    private fun addCycleRow(container: LinearLayout): View {
        val inflater = LayoutInflater.from(requireContext())
        val row = inflater.inflate(R.layout.cycle_input_row, container, false)

        val label = row.findViewById<TextView>(R.id.operationLabel)
        val exposureEdit = row.findViewById<TextView>(R.id.exposureTimeEdit)
        val timeOffEdit = row.findViewById<TextView>(R.id.timeOffEdit)
        val actionButton = row.findViewById<ImageButton>(R.id.rowActionButton)

        exposureEdit.inputType = InputType.TYPE_NULL
        exposureEdit.showSoftInputOnFocus = false
        exposureEdit.isFocusable = false

        timeOffEdit.inputType = InputType.TYPE_NULL
        timeOffEdit.showSoftInputOnFocus = false
        timeOffEdit.isFocusable = false

        /*exposureEdit.setOnClickListener {
            showCustomTimePickerDialog { selected -> exposureEdit.setText(selected) }
        }
        timeOffEdit.setOnClickListener {
            showCustomTimePickerDialog { selected -> timeOffEdit.setText(selected) }
        }*/

        exposureEdit.setOnClickListener {
            showCustomTimePickerDialog(
                currentValue = exposureEdit.text.toString()
            ) { selected ->
                exposureEdit.setText(selected)
            }
        }

        timeOffEdit.setOnClickListener {
            showCustomTimePickerDialog(
                currentValue = timeOffEdit.text.toString()
            ) { selected ->
                timeOffEdit.setText(selected)
            }
        }

        container.addView(row)
        updateCycleLabels(container) // Always update after adding

        return row
    }


    // 🔍 Find index of End Cycle row if it exists
    private fun findEndCycleIndex(container: LinearLayout): Int {
        for (i in 0 until container.childCount) {
            val row = container.getChildAt(i)
            val label = row.findViewById<TextView>(R.id.operationLabel)
            if (label?.text == "End Cycle") {
                return i
            }
        }
        return -1  // Not found
    }

    // 🔢 Count how many operational cycles exist
    private fun countCycleRows(container: LinearLayout): Int {
        var count = 0
        for (i in 0 until container.childCount) {
            val row = container.getChildAt(i)
            val label = row.findViewById<TextView>(R.id.operationLabel)
            if (label != null && label.text.toString().startsWith("Cycle")) {
                count++
            }
        }
        return count
    }

    /*private fun updateCycleLabels(container: LinearLayout) {
        var cycleNum = 1
        for (i in 0 until container.childCount) {
            val row = container.getChildAt(i)
            val label = row.findViewById<TextView>(R.id.operationLabel)
            val isEndCycle = label.text.toString() == "End Cycle"
            if (!isEndCycle) {
                label.text = "Cycle ${cycleNum++}"
            }
        }
    }*/

    private fun updateCycleLabels(container: LinearLayout) {
        val totalRows = container.childCount

        for (i in 0 until totalRows) {
            val row = container.getChildAt(i)
            val label = row.findViewById<TextView>(R.id.operationLabel)
            val timeOffEdit = row.findViewById<TextView>(R.id.timeOffEdit)
            val actionButton = row.findViewById<ImageButton>(R.id.rowActionButton)

            label.text = "Exposure ${i + 1}"

            if (i == totalRows - 1) {
                // 🔥 Last row -> ➕ Add button
                timeOffEdit.visibility = View.INVISIBLE
                actionButton.setImageResource(android.R.drawable.ic_input_add)
                actionButton.setOnClickListener {
                    addCycleRow(container)
                }
            } else {
                // Other rows -> ❌ Delete button
                timeOffEdit.visibility = View.VISIBLE
                actionButton.setImageResource(android.R.drawable.ic_delete)
                actionButton.setOnClickListener {
                    container.removeView(row)
                    updateCycleLabels(container)
                }
            }
        }
    }

    /*fun checkMotorStatus(rpm1Value: Int, rpm2Value: Int) {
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
    }*/

    fun checkMotorStatus(rpm1Value: Int, rpm2Value: Int) {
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
                if (hasIrradiationStarted && isMotorStoppedTemporarily) {
                    // 🚩 Motor stopped intentionally during time-off
                    startButton.isEnabled = false
                    stopButton.isEnabled = true
                    setButton.isEnabled = false
                    motorsReachedRpm = false
                } else {
                    // 🚩 Motors fully stopped — experiment idle
                    startButton.isEnabled = true
                    stopButton.isEnabled = false
                    setButton.isEnabled = false
                    motorsReachedRpm = false
                }
            } else if (rpm1Value in rpm1Min..rpm1Max && rpm2Value in rpm2Min..rpm2Max) {
                // 🚩 Motors running within target range
                stopButton.isEnabled = true
                if (!setClicked) {
                    setButton.isEnabled = true
                }
                startButton.isEnabled = false
            } else {
                // 🚩 Motors moving but not at target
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

                startButtonTimer?.cancel()
                startButtonTimer = object : CountDownTimer(30000, 1000) {
                    override fun onTick(millisUntilFinished: Long) {
                        // Optional: show timer countdown
                    }

                    override fun onFinish() {
                        if (!motorsReachedRpm) {
                            startButton.isEnabled = true
                            activityCallback?.enableButton()
                            startButtonClicked = false
//                            Toast.makeText(requireContext(), "Motors did not reach optimal RPM. Try again.", Toast.LENGTH_SHORT).show()
                        }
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

    /*private fun autofn() {
        *//*        val autoStartData = "0001321"
                (activity as? UserActivity)?.uartManager?.send(autoStartData)*//*
        val openData = "0001331"
        sendUartDataAsString(openData)
        startTimer()

        val rawTime = exposuretime.text?.toString()?.trim()
        if (rawTime.isNullOrEmpty()) {
            Toast.makeText(context, "Exposure time is empty!", Toast.LENGTH_SHORT).show()
            return
        }
        autoCountdown(rawTime, remainingtime,operationaltime)
    }*/

    private fun autofn() {
        val rawTime = exposuretime.text?.toString()?.trim()
        if (rawTime.isNullOrEmpty()) {
            Toast.makeText(context, "Exposure time is empty!", Toast.LENGTH_SHORT).show()
            return
        }

        // Parse HH:MM:SS to seconds
        val timeParts = rawTime.split(":")
        if (timeParts.size != 3) {
            Toast.makeText(context, "Invalid time format!", Toast.LENGTH_SHORT).show()
            return
        }

        val hours = timeParts[0].toIntOrNull() ?: 0
        val minutes = timeParts[1].toIntOrNull() ?: 0
        val seconds = timeParts[2].toIntOrNull() ?: 0
        val totalSeconds = hours * 3600 + minutes * 60 + seconds

        // Append the time to the open command (delimited by pipe, e.g., "0001331|120")
        val openData = "0001331|$totalSeconds"
        Log.d("openData", "in seconds $openData")
//        sendUartDataAsString(openData)
        sendUartDataAsStringForAuto(openData)
        startTimer()

        autoCountdown(rawTime, remainingtime, operationaltime)
    }

    private fun autoCountdown(timeText: String, textView: TextView, optextview: TextView) {
        // Parse the HH:MM:SS format into hours, minutes, and seconds
        val timeParts = timeText.split(":")
        val hours = timeParts[0].toInt()
        val minutes = timeParts[1].toInt()
        val seconds = timeParts[2].toInt()

        // Convert the total time into milliseconds
        val totalSeconds = hours * 3600 + minutes * 60 + seconds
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
//                val formattedTime = String.format("%02d:%02d:%02d", remainingHours, remainingMinutes, remainingSec)

                /*                if (currentSampleId != -1L) {
                                    databaseHelper.updateOperationalTime(currentSampleId, formattedTime)
                                    Log.d("OperationalTime", "Updated to $formattedTime seconds")
                                }*/

                val formattedRemaining = String.format("%02d:%02d:%02d", remainingHours, remainingMinutes, remainingSec)

                // Calculate operational time
                val elapsedSeconds = totalSeconds - remainingSeconds
                val elapsedHours = elapsedSeconds / 3600
                val elapsedMinutes = (elapsedSeconds % 3600) / 60
                val elapsedSec = elapsedSeconds % 60
                val formattedOperational = String.format("%02d:%02d:%02d", elapsedHours, elapsedMinutes, elapsedSec)

                // Update the TextView
                textView.text = formattedRemaining
                optextview.text = formattedOperational
            }

            override fun onFinish() {
                Log.d("Countdown", "Timer finished. onFinish called.")
                textView.text = "00:00:00"
                val closeData = "0001330"
                /*                (activity as? UserActivity)?.uartManager?.send(closeData)
                                isAutoTimerRunning = false*/
//                fbshutterTextView.visibility = View.VISIBLE
                stopIrradiation()
            }

        }
        countdownTimer2?.start()
        isAutoTimerRunning = true
    }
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

                /*                if (!isUpdating && enteredName.isEmpty() && enteredId.isEmpty()) {
                                    val stopData = "0001550"
                                    (activity as? UserActivity)?.uartManager?.send(stopData)
                                    Handler(Looper.getMainLooper()).postDelayed({
                //                        activityCallback?.gotoTimer()
                                    }, 200)
                                }*/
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
//                activityCallback?.setSampleName(enteredName)
                // Log the sample to database
                logSampleToDatabase(enteredName, enteredId, isUpdating)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    // Call this when the Start button is pressed
    private fun startMonitoring() {
        usbDisconnectedPopupShown = false
        usbCheckHandler.post(usbCheckRunnable)
        monitoringActive = true
        popupShown = false  // Reset the popup flag when starting
        monitoringStartTime = System.currentTimeMillis() // Record the start time
        // Start observing UART data and update UI
        sharedViewModel.uartData.observe(viewLifecycleOwner) { extractedValues ->
            fbrpm1TextView.text = extractedValues["01"] ?: "N/A"
            fbrpm2TextView.text = extractedValues["02"] ?: "N/A"
            fbshutterTextView.text = when (extractedValues["03"]) {
                "0" -> "Opened"
                "1" -> "Closed"
                else -> "N/A"
            }
            fbmfcTextview.text = extractedValues["04"] ?: "N/A"

            val delayMillis = 2_000L // Always wait 2 seconds
            val currentTime = System.currentTimeMillis()

            if (monitoringActive && (currentTime - monitoringStartTime >= delayMillis)) {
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
        usbCheckHandler.removeCallbacks(usbCheckRunnable)
        setClicked = false
        setControlsEnabled(true)
        monitoringActive = false
//        firstRun = true
        hasIrradiationStarted = false
        isMotorStoppedTemporarily = true // 🔥 Mark as temporarily stopped
//        sharedViewModel.uartData.removeObservers(viewLifecycleOwner) // This line should NOT be commented out
        irradiationStarted = false // Reset this flag when stopping
    }

    private fun checkFeedback() {
        if (!monitoringActive) return

        val expectedRpm1 = sourceRpm.text.toString().toIntOrNull() ?: 0
        val expectedRpm2 = collimatorRpm.text.toString().toIntOrNull() ?: 0
        val expectedMfcFlow = heliumFlowRate.text.toString().toIntOrNull() ?: 0

        val rpm1 = sharedViewModel.uartData.value?.get("01")?.toIntOrNull() ?: 0
        val rpm2 = sharedViewModel.uartData.value?.get("02")?.toIntOrNull() ?: 0
        val shutterState = sharedViewModel.uartData.value?.get("03")?.toIntOrNull() ?: 0
        val mfcFlow = sharedViewModel.uartData.value?.get("04")?.toIntOrNull() ?: 0

        val rpm1InRange = rpm1 in (expectedRpm1 * 0.80).toInt()..(expectedRpm1 * 1.20).toInt()
        val rpm2InRange = rpm2 in (expectedRpm2 * 0.80).toInt()..(expectedRpm2 * 1.20).toInt()
//        val mfcInRange = mfcFlow in (expectedMfcFlow * 0.8).toInt()..(expectedMfcFlow * 1.2).toInt()

        val shutterOpened = shutterState == 0 // 0 = open, 1 = closed

        val issues = mutableListOf<String>()
        val issueTypes = mutableListOf<String>()

        /*if (!rpm1InRange) {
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
        }*/

        // ---------- Track and Validate Motor 1 ----------
        recentRpm1.add(rpm1)
        if (recentRpm1.size > 30) recentRpm1.removeFirst()

        val rpm1Lower = (expectedRpm1 * 0.75).toInt()
        val rpm1Upper = (expectedRpm1 * 1.25).toInt()
        val rpm1OutOfRangeCount = recentRpm1.count { it !in rpm1Lower..rpm1Upper }

        if (rpm1OutOfRangeCount >= 5 && !isMotorStoppedTemporarily) {
            val issue = "Motor 1 RPM frequently out of range: $rpm1OutOfRangeCount/10 values outside ($rpm1Lower - $rpm1Upper)"
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("Motor 1")) issueTypes.add("Motor 1")
        }

        // ---------- Track and Validate Motor 2 ----------
        recentRpm2.add(rpm2)
        if (recentRpm2.size > 30) recentRpm2.removeFirst()

        val rpm2Lower = (expectedRpm2 * 0.75).toInt()
        val rpm2Upper = (expectedRpm2 * 1.25).toInt()
        val rpm2OutOfRangeCount = recentRpm2.count { it !in rpm2Lower..rpm2Upper }

        if (rpm2OutOfRangeCount >= 5 && !isMotorStoppedTemporarily) {
            val issue = "Motor 2 RPM frequently out of range: $rpm2OutOfRangeCount/10 values outside ($rpm2Lower - $rpm2Upper)"
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("Motor 2")) issueTypes.add("Motor 2")
        }
        if (isMotorStoppedTemporarily) {
            recentRpm1.clear()
            recentRpm2.clear()
        }

        isOverride = sharedPreferences2.getBoolean("isOverride", false)

        /*        if (!isOverride && !mfcInRange) {
                    val issue = "Flow is not reaching the requirement ($mfcFlow vs expected $expectedMfcFlow)"
                    issues.add(issue)
                    if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
                    if (!issueTypes.contains("MFC")) issueTypes.add("MFC")
                }*/

        // Track last 10 MFC values
        recentMfcFlows.add(mfcFlow)
        if (recentMfcFlows.size > 30) recentMfcFlows.removeFirst()

        val lowerLimit = (expectedMfcFlow * 0.75).toInt()
        val upperLimit = (expectedMfcFlow * 1.25).toInt()

        // Count how many of the last 10 are out of range
        val outOfRangeCount = recentMfcFlows.count { it !in lowerLimit..upperLimit }
        val mfcInRange = outOfRangeCount <= 5 // More than 5 out of range → flag error

        if (!isOverride && outOfRangeCount >= 25) {
            val issue = "Flow frequently out of range: $outOfRangeCount/10 values were outside ($lowerLimit to $upperLimit)"
            issues.add(issue)
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("MFC")) issueTypes.add("MFC")
        }

        /*val usbManager = requireContext().getSystemService(Context.USB_SERVICE) as UsbManager
        val isAccessoryConnected = usbManager.accessoryList?.isNotEmpty() == true

        if (!isAccessoryConnected) {
            Toast.makeText(requireContext(), "USB Disconnected", Toast.LENGTH_SHORT).show()
            val issue = "USB connection got disconnected"
            issues.add(issue)
            if (!experimentIssues.contains(issue)) experimentIssues.add(issue)
            if (!issueTypes.contains("USB Connection")) issueTypes.add("USB")
//            uartSend("0001550") // Send stopData
        } else {
            Toast.makeText(requireContext(), "USB Accessory is connected", Toast.LENGTH_SHORT).show()
            Log.d("USB_CHECK", "USB Accessory is connected")
        }*/

        // ✅ Only start once when all are in range
        val allInRange = if (isOverride) rpm1InRange && rpm2InRange else rpm1InRange && rpm2InRange && mfcInRange

        if (allInRange && !shutterOpened && !hasIrradiationStarted) {
            hasIrradiationStarted = true
//            sendTimeValue(exposuretime.text.toString(), mode)
            startIrradiation()
        }

        // ✅ If shutter is opened but now any issue arises, stop the system
        if (shutterOpened && hasIrradiationStarted && issues.isNotEmpty() && !popupShown) {
            activityCallback?.enableButton()
            stopsystem()
            popupShown = true
            hasIrradiationStarted = false // Reset state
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
        } else if(mode.equals("Cyclic",ignoreCase = true)){
            // Build and execute cycles
            /*            val cycles = cycleList.map { (exp, off) ->
                            Cycle(parseTimeToMillis(exp), if (off.isBlank()) 0L else parseTimeToMillis(off))
                        }*/
            cycles = cycleList.map { (exp, off) ->
                Cycle(
                    parseTimeToMillis(exp),
                    if (off.isBlank()) 0L else parseTimeToMillis(off)
                )
            }
            executeCycles(cycles)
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

                /*                // Update TextView
                                operationaltime.text = formattedTime*/

                // Store to DB
                /*               if (currentSampleId != -1L) {
                                   databaseHelper.updateOperationalTime(currentSampleId, formattedTime)
                                   Log.d("OperationalTime", "Updated to $formattedTime")
                               }*/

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

        val rpm1Range = (expectedRpm1 * 0.80).toInt()..(expectedRpm1 * 1.20).toInt()
        val rpm2Range = (expectedRpm2 * 0.80).toInt()..(expectedRpm2 * 1.20).toInt()
        val mfcRange = (expectedMfcFlow * 0.75).toInt()..(expectedMfcFlow * 1.25).toInt()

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

        updateTextViewColor(fbrpm1TextView, rpm1, rpm1Range)
        updateTextViewColor(fbrpm2TextView, rpm2, rpm2Range)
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
        isStoppedManually = true  // 🔥 Set stop flag
//        activityCallback?.enableButton()
        // Determine remarks
        remarks = if (hasIrradiationStarted && mode == "Auto" || mode == "Cyclic") {
            "Irradiation process was manually stopped before completion."
        } else {
            getExperimentRemarks()
        }
        finalOperationalTime = operationaltime.text.toString()
        finalExposureTime = exposuretime.text.toString()
        finalmode = mode
        firstRun = true
        // Stop UART communication and timers
        //setButton.isEnabled = true
        pauseTimer()
        stopMonitoring()
        stopOperationalTimer()
        sendUartDataAsString(stopData)
        startButton.isEnabled = false
        stopButton.isEnabled = false

        if (operationaltime.text.toString() != "00:00:00") {
            showSampleEntryAfterStop = true

            if (mode == "Cyclic") {
                // 🔥 Prepare summaries
                finalExposureTime = generateExposureSummaryFromCycleList()
                finalOperationalTime = generateOperationalSummaryForCyclic()
            }
            showExperimentCompletedDialog()
        }

        // Stop auto-timer if active
        if (isAutoTimerRunning) {
            countdownTimer2?.cancel()
            isAutoTimerRunning = false
        }

        // Get operational time and assess remarks
        val operationalTime = operationaltime.text.toString()
//        val remarks = getExperimentRemarks()

        // Update local database
        /*        if (currentSampleId != -1L) {
                    databaseHelper.updateSampleStop(currentSampleId, operationalTime, remarks)
                    Log.d("ActionFragment", "Sample data updated on stop with ID: $currentSampleId")
                } else {
                    Log.e("ActionFragment", "Invalid sample ID. Cannot update database.")
                }*/

        // Reset system and timers
        if(operationaltime.text.toString() == "00:00:00") {
            resetsytem()
            resetTimers()
        }

//        showResultDialog(remarks)
        showResultDialog()

        // Enable start button again after delay
        Handler(Looper.getMainLooper()).postDelayed({
            startButton.isEnabled = true
        }, 30000) // 30 seconds
    }

    private fun generateExposureSummaryFromCycleList(): String {
        val builder = StringBuilder()

        cycleList.forEachIndexed { index, (exposure, off) ->
            val exposureStr = "E${index + 1}-$exposure"
            val timeOffStr = if (off.isNotBlank()) ",T${index + 1}-$off" else ""

            builder.append(exposureStr).append(timeOffStr)

            if (index != cycleList.lastIndex) {
                builder.append("\n")
            }
        }

        val result = builder.toString()
        Log.d("StopSystem", "✅ Exposure Summary -> \n$result")
        return result
    }

    private fun generateOperationalSummaryForCyclic(): String {
        val completedTimeMillis = parseTimeToMillis(operationaltime.text.toString())

        val cycles = cycleList.map { (exposure, off) ->
            Cycle(
                parseTimeToMillis(exposure),
                if (off.isBlank()) 0L else parseTimeToMillis(off)
            )
        }

        var accumulatedTime = 0L
        val builder = StringBuilder()

        cycles.forEachIndexed { index, cycle ->
            val exposure = cycle.exposureTimeMillis
            val timeOff = cycle.timeOffMillis

            // Check Exposure
            if (accumulatedTime + exposure <= completedTimeMillis) {
                builder.append("E${index + 1}-${formatMillisToHMS(exposure)}")
                accumulatedTime += exposure
            } else {
                val remaining = completedTimeMillis - accumulatedTime
                if (remaining > 0) {
                    builder.append("E${index + 1}-${formatMillisToHMS(remaining)}")
                    accumulatedTime += remaining
                }
                return@forEachIndexed
            }

            // Check TimeOff
            if (timeOff > 0) {
                if (accumulatedTime + timeOff <= completedTimeMillis) {
                    builder.append(",T${index + 1}-${formatMillisToHMS(timeOff)}")
                    accumulatedTime += timeOff
                } else {
                    val remaining = completedTimeMillis - accumulatedTime
                    if (remaining > 0) {
                        builder.append(",T${index + 1}-${formatMillisToHMS(remaining)}")
                        accumulatedTime += remaining
                    }
                    return@forEachIndexed
                }
            }

            if (index != cycles.lastIndex) builder.append("\n")
        }

        val result = builder.toString()
        Log.d("StopSystem", "✅ Operational Summary -> \n$result")
        return result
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

    private fun showResultDialog() {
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
    }

    // When manually stopping the system, make sure to stop both timers
    private fun stopIrradiation() {
        val closeData = "0001330"
        stopMonitoring()
        sendUartDataAsString(closeData)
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
        finalOperationalTime = operationaltime.text.toString()
        finalExposureTime = exposuretime.text.toString()
        // Determine remarks based on issues encountered, but simplify the message
        remarks = if (experimentIssues.isEmpty()) {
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

        /*// Update the database with stop information
        if (currentSampleId != -1L) {
            databaseHelper.updateSampleStop(
                currentSampleId,
                operationalTime,
                remarks
            )
            Log.d("ActionFragment", "Sample data updated on stop with ID: $currentSampleId")
        } else {
            Log.e("ActionFragment", "Cannot update sample data. Invalid sample ID.")
        }*/

//        if (remarks == "Experiment completed successfully"){
        showExperimentCompletedDialog()
//        }
//        resetsytem()
//        resetTimers()
        pauseTimer()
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
        } else if (mode == "Cyclic"){
            exposuretime.setText("")
            remainingtime.setText("N/A")
            exposuretime.isEnabled = true
            remainingtime.isEnabled = true
        }

    }

    /*private fun showCustomTimePickerDialog() {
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
    }*/
    /*private fun showCustomTimePickerDialog(onTimeSelected: (String) -> Unit) {
        val dialogBinding = TimePickerDialogBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(requireContext()).setView(dialogBinding.root)

        var hours = 0
        var minutes = 0
        var seconds = 0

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
                setTextColor(Color.parseColor("#272643"))
                setOnClickListener {
                    hours = dialogBinding.numberPickerHours.value
                    minutes = dialogBinding.numberPickerMinutes.value
                    seconds = dialogBinding.numberPickerSeconds.value
                    val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)

                    onTimeSelected(formattedTime) // ✅ Return selected time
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

    private fun showCustomTimePickerDialog(
        currentValue: String?, // Pass the existing text from the EditText/TextView
        onTimeSelected: (String) -> Unit
    ) {
        val dialogBinding = TimePickerDialogBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(requireContext()).setView(dialogBinding.root)

        // 🔥 Parse existing time or fallback to 00:00:00
        val (initialHours, initialMinutes, initialSeconds) = try {
            if (!currentValue.isNullOrBlank()) {
                val parts = currentValue.trim().split(":").map { it.toIntOrNull() ?: 0 }
                Triple(parts.getOrElse(0) { 0 }, parts.getOrElse(1) { 0 }, parts.getOrElse(2) { 0 })
            } else {
                Triple(0, 0, 0)
            }
        } catch (e: Exception) {
            Triple(0, 0, 0)
        }

        dialogBinding.numberPickerHours.apply {
            minValue = 0
            maxValue = 23
            value = initialHours
        }

        dialogBinding.numberPickerMinutes.apply {
            minValue = 0
            maxValue = 59
            value = initialMinutes
        }

        dialogBinding.numberPickerSeconds.apply {
            minValue = 0
            maxValue = 59
            value = initialSeconds
        }

        builder.setPositiveButton("Set", null)
        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }

        val dialog = builder.create()
        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton?.apply {
                textSize = 25f
                setTextColor(Color.parseColor("#272643"))
                setOnClickListener {
                    val hours = dialogBinding.numberPickerHours.value
                    val minutes = dialogBinding.numberPickerMinutes.value
                    val seconds = dialogBinding.numberPickerSeconds.value

                    val formattedTime = String.format("%02d:%02d:%02d", hours, minutes, seconds)
                    onTimeSelected(formattedTime)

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
        val isCyclicMode = mode == "Cyclic"
        val isAutoModeValid = isAutoMode && formattedTime.isNotEmpty() && convertToSeconds(formattedTime) >= 3
        val areFieldsFilled = sourceRpm.text.isNotEmpty() && collimatorRpm.text.isNotEmpty()

        // Toggle visibility of autoTurnOff based on mode
        autoTurnOff.isVisible = isAutoMode || isCyclicMode
        //modeSwitch.isChecked = false
        //startButton.isEnabled = areFieldsFilled && (isManualMode || isAutoModeValid)
    }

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

    fun showExperimentCompletedDialog() {
        val title = SpannableString("Experiment report").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val message = SpannableString("$remarks\nDo you want to save the experiment?").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setCancelable(false)
            .setPositiveButton("Yes", null)
            .setNegativeButton("No") { d, _ ->
                d.dismiss()
//                resetCycleInputs()
                handlePostExperimentAction()
            }
            .create()

        dialog.setOnShowListener {
            val yesButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val noButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            yesButton.textSize = 25f
            noButton.textSize = 25f
            yesButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))
            noButton.setTextColor(Color.RED)

            yesButton.setOnClickListener {
                val sampleNameText = samplename.text.toString().trim()
                val sampleIdText = sampleid.text.toString().trim()

                if (sampleNameText.isEmpty() || sampleNameText == "Enter sample name" ||
                    sampleIdText.isEmpty() || sampleIdText == "Enter sample ID") {
                    dialog.dismiss()
                    showSampleEntryDialog {
                        saveExperimentToDatabase()
                        handlePostExperimentAction()
                    }
                } else {
                    saveExperimentToDatabase()
                    dialog.dismiss()
                    handlePostExperimentAction()
                }
            }
        }

        dialog.show()
    }

    /*private fun saveExperimentToDatabase() {
        val operationalTime = operationaltime.text.toString()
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
                finalExposureTime//exposuretime.text.toString()
            )
            databaseHelper.updateSampleStop(
                currentSampleId,
                finalOperationalTime,
                remarks
            )
            Log.d("ActionFragment", "Sample data updated with ID: $currentSampleId")
        } else {
            Log.e("ActionFragment", "Cannot update sample data. Invalid sample ID.")
        }
    }*/

    private fun saveExperimentToDatabase() {
        val operationalTime = operationaltime.text.toString()

        if (currentSampleId != -1L) {
            // Update common info
            databaseHelper.updateSampleRpmAndFlow(
                currentSampleId,
                sourceRpm.text.toString(),
                collimatorRpm.text.toString(),
                heliumFlowRate.text.toString()
            )

            val exposureSummary = if (mode == "Cyclic") {
                if (cycleList.isNotEmpty()) {
                    formatMillisToHMS(parseTimeToMillis(cycleList[0].first))
                } else {
                    "00:00:00"
                }
            } else {
                finalExposureTime
            }

            databaseHelper.updateSampleModeAndExposure(
                currentSampleId,
                mode,
                exposureSummary
            )

            if (mode == "Cyclic") {
                val cycles = cycleList.map { (exposure, off) ->
                    Cycle(
                        parseTimeToMillis(exposure),
                        if (off.isBlank()) 0L else parseTimeToMillis(off)
                    )
                }

                val exposureBuilder = StringBuilder()

                for ((index, cycle) in cycles.withIndex()) {
                    val exposureStr = "E${index + 1}-${formatMillisToHMS(cycle.exposureTimeMillis)}"
                    val timeOffStr = if (cycle.timeOffMillis > 0) {
                        ",T${index + 1}-${formatMillisToHMS(cycle.timeOffMillis)}"
                    } else {
                        ""
                    }

                    exposureBuilder.append(exposureStr).append(timeOffStr)

                    if (index != cycles.lastIndex) {
                        exposureBuilder.append("\n")
                    }
                }

                val finalExposure = exposureBuilder.toString()

                Log.d("SaveDB", "Exposure Column -> \n$finalExposure")

                // ✅ If operational time is 00:00:00 → Means not stopped manually → Use exposure string
                val finalOperational = if (isStoppedManually) {
                    finalOperationalTime
                } else {
                    finalExposure
                }

                // ✅ Save to database
                databaseHelper.updateSampleModeAndExposure(
                    currentSampleId,
                    mode,
                    finalExposure
                )

                databaseHelper.updateSampleStop(
                    currentSampleId,
                    finalOperational,
                    remarks
                )
            } else {
                // 🔥 For Auto or Manual
                databaseHelper.updateSampleStop(
                    currentSampleId,
                    finalOperationalTime,
                    remarks
                )
            }

            Log.d("SaveDB", "Sample saved for ID: $currentSampleId")
            resetCycleInputs()
            handlePostExperimentAction()
        } else {
            Log.e("SaveDB", "Invalid sample ID")
        }
    }
    private fun saveExperimentToDatabase2() {
        val operationalTime = operationaltime.text.toString()

        if (currentSampleId != -1L) {
            // Update common info
            databaseHelper.updateSampleRpmAndFlow(
                currentSampleId,
                sourceRpm.text.toString(),
                collimatorRpm.text.toString(),
                heliumFlowRate.text.toString()
            )

            val exposureSummary = if (mode == "Cyclic") {
                if (cycleList.isNotEmpty()) {
                    formatMillisToHMS(parseTimeToMillis(cycleList[0].first))
                } else {
                    "00:00:00"
                }
            } else {
                finalExposureTime
            }

            databaseHelper.updateSampleModeAndExposure(
                currentSampleId,
                mode,
                exposureSummary
            )

            if (mode == "Cyclic") {
                val cycles = cycleList.map { (exposure, off) ->
                    Cycle(
                        parseTimeToMillis(exposure),
                        if (off.isBlank()) 0L else parseTimeToMillis(off)
                    )
                }

                val exposureBuilder = StringBuilder()

                for ((index, cycle) in cycles.withIndex()) {
                    val exposureStr = "E${index + 1}-${formatMillisToHMS(cycle.exposureTimeMillis)}"
                    val timeOffStr = if (cycle.timeOffMillis > 0) {
                        ",T${index + 1}-${formatMillisToHMS(cycle.timeOffMillis)}"
                    } else {
                        ""
                    }

                    exposureBuilder.append(exposureStr).append(timeOffStr)

                    if (index != cycles.lastIndex) {
                        exposureBuilder.append("\n")
                    }
                }

                val finalExposure = exposureBuilder.toString()

                Log.d("SaveDB", "Exposure Column -> \n$finalExposure")

                // ✅ If operational time is 00:00:00 → Means not stopped manually → Use exposure string
                val finalOperational = if (isStoppedManually) {
                    finalOperationalTime
                } else {
                    finalExposure
                }

                // ✅ Save to database
                databaseHelper.updateSampleModeAndExposure(
                    currentSampleId,
                    mode,
                    finalExposure
                )

                databaseHelper.updateSampleStop(
                    currentSampleId,
                    finalOperational,
                    remarks
                )
            } else {
                // 🔥 For Auto or Manual
                databaseHelper.updateSampleStop(
                    currentSampleId,
                    finalOperationalTime,
                    remarks
                )
            }

            Log.d("SaveDB", "Sample saved for ID: $currentSampleId")
            resetCycleInputs()
            handlePostExperimentAction2()
        } else {
            Log.e("SaveDB", "Invalid sample ID")
        }
    }

    fun formatMillisToHMS(millis: Long): String {
        val hours = millis / (1000 * 60 * 60)
        val minutes = (millis / (1000 * 60)) % 60
        val seconds = (millis / 1000) % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    /*private fun showSampleEntryDialog(onSaveSuccess: () -> Unit) {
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
            textSize = 25f
            setTextColor(ContextCompat.getColor(context, R.color.black))
            setPadding(32, 32, 32, 16)
            typeface = Typeface.DEFAULT_BOLD
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setCustomTitle(customTitle)
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton(buttonText, null)
            .setNegativeButton("Cancel") { d, _ -> d.dismiss() }
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))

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
//                activityCallback?.setSampleName(enteredName)
                logSampleToDatabase(enteredName, enteredId, isUpdating)
                dialog.dismiss()
                onSaveSuccess()
            }
        }

        dialog.show()
    }*/

    private fun showSampleEntryDialog(onSaveSuccess: () -> Unit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_input, null)
        val editTextName = dialogView.findViewById<EditText>(R.id.editTextSampleName)
        val editTextId = dialogView.findViewById<EditText>(R.id.editTextSampleId)

        // Increase EditText text size to 25sp
        editTextName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
        editTextId.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)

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
            textSize = 25f
            setTextColor(ContextCompat.getColor(context, R.color.black))
            setPadding(32, 32, 32, 16)
            typeface = Typeface.DEFAULT_BOLD
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setCustomTitle(customTitle)
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton(buttonText, null)
            .setNegativeButton("Cancel", null) // we override behavior later
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))

            negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            negativeButton.setTextColor(Color.RED)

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
                logSampleToDatabase(enteredName, enteredId, isUpdating)
                dialog.dismiss()
                onSaveSuccess()
            }

            negativeButton.setOnClickListener {
                dialog.dismiss()
                showExperimentCompletedDialog()
            }
        }

        dialog.show()
    }

    private fun showSampleEntryDialog2(onSaveSuccess: () -> Unit) {
        val dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_input, null)
        val editTextName = dialogView.findViewById<EditText>(R.id.editTextSampleName)
        val editTextId = dialogView.findViewById<EditText>(R.id.editTextSampleId)

        // Increase EditText text size to 25sp
        editTextName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
        editTextId.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)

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
            textSize = 25f
            setTextColor(ContextCompat.getColor(context, R.color.black))
            setPadding(32, 32, 32, 16)
            typeface = Typeface.DEFAULT_BOLD
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setCustomTitle(customTitle)
            .setView(dialogView)
            .setCancelable(false)
            .setPositiveButton(buttonText, null)
            .setNegativeButton("Cancel", null) // we override behavior later
            .create()

        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            positiveButton.setTextColor(ContextCompat.getColor(requireContext(), R.color.lavendar))

            negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 25f)
            negativeButton.setTextColor(Color.RED)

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
                logSampleToDatabase(enteredName, enteredId, isUpdating)
                dialog.dismiss()
                onSaveSuccess()
            }

            negativeButton.setOnClickListener {
                dialog.dismiss()
                showUsbDisconnectedDialog()
//                showExperimentCompletedDialog()
            }
        }

        dialog.show()
    }

    private fun handlePostExperimentAction() {
        if (modeSwitch.isChecked) {
            val stopData = "0001550"
            val heliumStopData = "0001440"
//            stopMonitoring()
            activityCallback?.enableButton()
//            (activity as? UserActivity)?.uartManager?.send(heliumStopData)
            stopButton.isEnabled = false
            // Send delayedData after 1 second
            Handler(Looper.getMainLooper()).postDelayed({
                sendUartDataAsString(stopData)
            }, 1000)
            // Skip prompt, go to login
            startActivity(Intent(requireContext(), LoginActivity::class.java))
            requireActivity().finish()
        }
        else if(showSampleEntryAfterStop) {
            showSampleEntryAfterStop = false
        }
        else {
            showNextExperimentPrompt()
        }
        resetTimers()
        resetsytem()
        activityCallback?.removeSampleName()
    }

    private fun handlePostExperimentAction2() {
        resetTimers()
        resetsytem()
        fbrpm1TextView.text = "0"
        fbrpm2TextView.text = "0"
        fbshutterTextView.text = "Closed"
        fbmfcTextview.text = "0"
        activityCallback?.enableButton()
        activityCallback?.removeSampleName()
//        activityCallback?.gotoTimer()
        closeApp()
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
//                showSampleEntryDialog()
            }
            .setNegativeButton("No") { _, _ ->
                val stopData = "0001550"
                stopMonitoring()
                sendUartDataAsString(stopData)
                stopButton.isEnabled = false
                setButton.isEnabled = false
                waitForMotorsToStop()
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
            fbrpm1TextView.text = extractedValues["01"] ?: "0"
            fbrpm2TextView.text = extractedValues["02"] ?: "0"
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

    private fun setupInfoButton() {
        val infoButton = binding.infoButton

        infoButton.setOnClickListener {
            if (popupWindow != null && popupWindow!!.isShowing) {
                popupWindow?.dismiss()
                popupWindow = null
            } else {
                showInfoPopup(infoButton)
            }
        }
    }

    /*private fun showCycleStatusDialog(
        cycles: List<Cycle>,
        currentStageIndex: Int
    ) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_cycle_status, null)

        val statusContainer = dialogView.findViewById<LinearLayout>(R.id.statusContainer)
        val titleText = dialogView.findViewById<TextView>(R.id.dialogTitle)
        val closeButton = dialogView.findViewById<ImageButton>(R.id.closeButton)

        titleText.text = "Cycle Status"

        // Title Row
        val titleRow = createRow(
            "Operation", "Exposure Time", "Time Off",
            isTitle = true
        )
//        statusContainer.addView(titleRow)

        var stageCounter = 0

        val blinkingAnimators = mutableListOf<ValueAnimator>()

        for ((index, cycle) in cycles.withIndex()) {
            val row = LayoutInflater.from(requireContext())
                .inflate(R.layout.cycle_status_row, statusContainer, false)

            val operationLabel = row.findViewById<TextView>(R.id.operationLabel)
            val exposureLabel = row.findViewById<TextView>(R.id.exposureTimeLabel)
            val timeOffLabel = row.findViewById<TextView>(R.id.timeOffLabel)

            operationLabel.text = "Exposure ${index + 1}"
            exposureLabel.text = formatMillisToTime(cycle.exposureTimeMillis)
            timeOffLabel.text = if (index != cycles.lastIndex) formatMillisToTime(cycle.timeOffMillis) else "-"

            // ---- Exposure stage ----
            when {
                stageCounter < currentStageIndex -> {
                    exposureLabel.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), android.R.color.holo_green_light)
                    )
                }
                stageCounter == currentStageIndex -> {
                    val animator = addBackgroundBlinking(exposureLabel)
                    blinkingAnimators.add(animator)
                }
            }
            stageCounter++

            // ---- Time off stage ----
            if (index != cycles.lastIndex) {
                when {
                    stageCounter < currentStageIndex -> {
                        timeOffLabel.setBackgroundColor(
                            ContextCompat.getColor(requireContext(), android.R.color.holo_green_light)
                        )
                    }
                    stageCounter == currentStageIndex -> {
                        val animator = addBackgroundBlinking(timeOffLabel)
                        blinkingAnimators.add(animator)
                    }
                }
                stageCounter++
            }

            statusContainer.addView(row)
        }

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)  // Prevent accidental dismiss
            .create()

        closeButton.setOnClickListener {
            blinkingAnimators.forEach { it.cancel() }  // Stop animations safely
            dialog.dismiss()
        }

        dialog.show()
    }*/
    private fun showCycleStatusDialog(
        cycles: List<Cycle>,
        initialStageIndex: Int
    ) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_cycle_status, null)

        val statusContainer = dialogView.findViewById<LinearLayout>(R.id.statusContainer)
        val titleText = dialogView.findViewById<TextView>(R.id.dialogTitle)
        val closeButton = dialogView.findViewById<ImageButton>(R.id.closeButton)

        titleText.text = "Cycle Status"

        val titleRow = createRow("Operation", "Exposure Time", "Time Off", isTitle = true)
//        statusContainer.addView(titleRow)

        // Function to refresh rows based on currentStageIndex
        fun refreshStatusRows() {
            statusContainer.removeAllViews()
//            statusContainer.addView(titleRow)
            var stageCounter = 0
            val blinkingAnimators = mutableListOf<ValueAnimator>()

            for ((index, cycle) in cycles.withIndex()) {
                val row = LayoutInflater.from(requireContext())
                    .inflate(R.layout.cycle_status_row, statusContainer, false)

                val operationLabel = row.findViewById<TextView>(R.id.operationLabel)
                val exposureLabel = row.findViewById<TextView>(R.id.exposureTimeLabel)
                val timeOffLabel = row.findViewById<TextView>(R.id.timeOffLabel)

                operationLabel.text = "Exposure ${index + 1}"
                exposureLabel.text = formatMillisToTime(cycle.exposureTimeMillis)
                timeOffLabel.text = if (index != cycles.lastIndex)
                    formatMillisToTime(cycle.timeOffMillis) else "-"

                when {
                    stageCounter < currentStageIndex -> exposureLabel.setBackgroundColor(
                        ContextCompat.getColor(requireContext(), android.R.color.holo_green_light)
                    )
                    stageCounter == currentStageIndex -> blinkingAnimators.add(addBackgroundBlinking(exposureLabel))
                }
                stageCounter++

                if (index != cycles.lastIndex) {
                    when {
                        stageCounter < currentStageIndex -> timeOffLabel.setBackgroundColor(
                            ContextCompat.getColor(requireContext(), android.R.color.holo_green_light)
                        )
                        stageCounter == currentStageIndex -> blinkingAnimators.add(addBackgroundBlinking(timeOffLabel))
                    }
                    stageCounter++
                }

                statusContainer.addView(row)
            }
        }

        refreshStatusRows()

        // Periodically refresh dialog
        cycleStatusUpdateHandler = Handler(Looper.getMainLooper())
        cycleStatusUpdateRunnable = object : Runnable {
            override fun run() {
                val totalStages = cycles.size * 2 - 1

                if (cycleStatusDialog?.isShowing == true) {
                    if (currentStageIndex >= totalStages) {
                        cycleStatusUpdateHandler?.removeCallbacks(this)
                        cycleStatusDialog?.dismiss()
                    } else {
                        refreshStatusRows()
                        cycleStatusUpdateHandler?.postDelayed(this, 1000)
                    }
                } else {
                    cycleStatusUpdateHandler?.removeCallbacks(this)
                }
            }
        }


        cycleStatusUpdateHandler?.post(cycleStatusUpdateRunnable!!)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .setCancelable(false)
            .create()

        cycleStatusDialog = dialog

        closeButton.setOnClickListener {
            cycleStatusUpdateHandler?.removeCallbacks(cycleStatusUpdateRunnable!!)
            dialog.dismiss()
        }

        dialog.show()
    }
    private fun createRow(
        operation: String,
        exposure: String,
        timeOff: String,
        isTitle: Boolean = false
    ): View {
        val row = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(8, 8, 8, 8)
            }
        }

        fun createTextView(text: String, weight: Float): TextView {
            return TextView(requireContext()).apply {
                this.text = text
                textSize = if (isTitle) 26f else 25f
                setTypeface(null, if (isTitle) Typeface.BOLD else Typeface.NORMAL)
                gravity = Gravity.CENTER   // 🔥 Center alignment
                setPadding(8, 8, 8, 8)
                setTextColor(Color.BLACK)
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, weight).apply {
                    setMargins(4, 4, 4, 4)
                }
            }
        }

        row.addView(createTextView(operation, 1f))
        row.addView(createTextView(exposure, 1f))
        row.addView(createTextView(timeOff, 1f))

        return row
    }


    private fun TextView.weight() {
        layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
            setMargins(4, 4, 4, 4)
            gravity = Gravity.CENTER
        }
    }

    private fun addBackgroundBlinking(view: View): ValueAnimator {
        val colorFrom = Color.TRANSPARENT
        val colorTo = Color.RED
        val animator = ValueAnimator.ofObject(ArgbEvaluator(), colorFrom, colorTo)
        animator.duration = 500
        animator.repeatCount = ValueAnimator.INFINITE
        animator.repeatMode = ValueAnimator.REVERSE
        animator.addUpdateListener { valueAnimator ->
            view.setBackgroundColor(valueAnimator.animatedValue as Int)
        }
        animator.start()
        return animator
    }

    private fun formatMillisToTime(millis: Long): String {
        val hours = (millis / (1000 * 60 * 60)) % 24
        val minutes = (millis / (1000 * 60)) % 60
        val seconds = (millis / 1000) % 60
        return String.format("%02d:%02d:%02d", hours, minutes, seconds)
    }

    private fun showInfoPopup(anchor: View) {
        val inflater = LayoutInflater.from(requireContext())
        val popupView = inflater.inflate(R.layout.popup_tooltip, null)

        popupWindow = PopupWindow(
            popupView,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            true
        )

        popupWindow?.elevation = 8f
        popupWindow?.isOutsideTouchable = true

        // Show above or below the anchor (adjust as needed)
        popupWindow?.showAsDropDown(anchor, 0, -anchor.height)

        // Optional: Close when clicking anywhere outside
        popupView.setOnClickListener {
            popupWindow?.dismiss()
            popupWindow = null
        }
    }
    fun sendUartDataAsString(data: String) {
        val payload = ByteArray(2 + data.length)
        payload[0] = 3 // Activity ID
        payload[1] = 1 // Function ID
        System.arraycopy(data.toByteArray(Charsets.UTF_8), 0, payload, 2, data.length)

        UsbServiceManager.communicator?.send(payload)

        Log.d("UART_SEND", "Sent UART String: $data")
    }

    fun sendUartDataAsStringForAuto(data: String) {
        val payload = ByteArray(2 + data.length)
        payload[0] = 4 // Activity ID
        payload[1] = 1 // Function ID
        System.arraycopy(data.toByteArray(Charsets.UTF_8), 0, payload, 2, data.length)

        UsbServiceManager.communicator?.send(payload)

        Log.d("UART_SEND", "Sent UART String: $data")
    }

    fun sendUartDataAsStringForCycle(data: String) {
        val payload = ByteArray(2 + data.length)
        payload[0] = 4 // Activity ID
        payload[1] = 2 // Function ID
        System.arraycopy(data.toByteArray(Charsets.UTF_8), 0, payload, 2, data.length)

        UsbServiceManager.communicator?.send(payload)

        Log.d("UART_SEND", "Sent UART String: $data")
    }

    fun sendUartDataAsStringForManual(data: String) {
        val payload = ByteArray(2 + data.length)
        payload[0] = 4 // Activity ID
        payload[1] = 3 // Function ID
        System.arraycopy(data.toByteArray(Charsets.UTF_8), 0, payload, 2, data.length)

        UsbServiceManager.communicator?.send(payload)

        Log.d("UART_SEND", "Sent UART String: $data")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        val stopData = "0001550"
        sendUartDataAsString(stopData)
        _binding = null
    }
}