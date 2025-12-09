package com.example.secondarydisplay.view

import android.app.Activity
import android.app.AlertDialog
import android.content.BroadcastReceiver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.database.sqlite.SQLiteDatabase
import android.graphics.Color
import android.hardware.usb.UsbManager
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.provider.Settings
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.style.AbsoluteSizeSpan
import android.util.Base64
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.example.secondarydisplay.LoginActivity
import com.example.secondarydisplay.SecureAdminPreferences
import com.example.alphasoft.viewmodel.TimerViewModel
import com.example.alphasoft.viewmodel.TimerViewModelFactory
import com.example.secondarydisplay.AccessoryCommunicator
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.example.secondarydisplay.BaseActivity
import com.example.secondarydisplay.DatabaseHelper
import com.example.secondarydisplay.R
import com.example.secondarydisplay.databinding.ActivityUserBinding
import com.example.secondarydisplay.usb.UsbServiceManager
import com.example.secondarydisplay.viewmodel.SharedViewModel
import com.opencsv.CSVReader
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileOutputStream
import java.io.FileReader
import java.io.FileWriter
import java.util.LinkedList

class UserActivity: BaseActivity(),UsbServiceManager.UsbMessageListener {

    var isUsbReceivingMode = false
    var communicator: AccessoryCommunicator? = null
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var binding: ActivityUserBinding // Lateinit property
    private var isInputProvided = false // Flag to track input status
    private var isTimerCompleted = false
    private var isTimerStarted = false
    private var isflowStarted = false
    private var isFlowStopped = false
    private var isSytemSet = false
    private var isError = false
    private var isOverride = false
    private lateinit var timerViewModel: TimerViewModel
    private lateinit var timerSettings :Fragment
    private lateinit var userdb : Fragment
    private lateinit var rpm1 : String
    private lateinit var rpm2 : String
    private lateinit var mfr : String
    private lateinit var ss : String
//    val sampleDetails = SampleFragment()
//    val systemSettings = SystemSettingsFragment()
    val actionSettings = Action2Fragment()//ActionFragment() ActionWoFbFragment()
    val userSettings = UserSettingsFragment()
    private lateinit var irradiationSettings :Fragment
//    lateinit var uartManager: UARTManager
    private lateinit var btnBrightness: FloatingActionButton
    private lateinit var brightnessCard: View
    private lateinit var seekBarBrightness: SeekBar
    private val uiHandler = Handler(Looper.getMainLooper()) // UI Handler for updating UI on the main thread
    lateinit var progressBar: ProgressBar
    lateinit var progressText : TextView
    private lateinit var completionBar: View
    private lateinit var errorBar: View
    lateinit var loadingContainer : FrameLayout
    private var progressStatus = 0
    private lateinit var authenticationPassword: String

    private lateinit var handler: Handler
    private lateinit var handlerThread: HandlerThread

    private lateinit var overlayView: View
    private lateinit var logout: Button
    private lateinit var logoutConfirmationLayout: LinearLayout
    private lateinit var btnConfirmLogout: Button
    private lateinit var btnCancelLogout: Button

    private lateinit var btnUserSettings: Button

    private lateinit var backButton: FrameLayout
    private lateinit var nextButton: FrameLayout

    private lateinit var samplechangeConfirmationLayout : LinearLayout
    private lateinit var sampleChange: ImageButton
    private lateinit var samplenameEditText: EditText
    private lateinit var saveChanges: Button
    private lateinit var newSample: Button
    private lateinit var sampleCancel: Button
    private lateinit var brightnessOverlay : View
    private lateinit var sharedPreferences: SharedPreferences
    private lateinit var sharedViewModel: SharedViewModel

    private lateinit var userImageButton: Button
    private lateinit var fragmentLayout: FrameLayout

    private var currentFileOutputStream: FileOutputStream? = null
    private var currentFileName: String? = null
    private var usbInputBuffer = StringBuilder()
    private var currentFile: File? = null
    private var fileWriter: BufferedWriter? = null
    private var receivingFiles = false
    // Buffer for chunks received before file is created
    private val pendingChunks = LinkedList<String>()

    private val usbStatusLiveData = MutableLiveData<Boolean>()

    fun getUsbStatusLiveData(): LiveData<Boolean> = usbStatusLiveData

    fun onConnected() {
        usbStatusLiveData.postValue(true)
        Log.d("USB_STATUS", "USB Connected")
    }

    fun onDisconnected() {
        usbStatusLiveData.postValue(false)
        Log.d("USB_STATUS", "USB Disconnected")
    }

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    usbStatusLiveData.postValue(true)
                }
                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    usbStatusLiveData.postValue(false)
                }
            }
        }
    }

    companion object {
    fun updateDataStore(rpm1: Int, rpm2: Int, shutterState: Int, mfc: Float) {
        DataStore.updateData(rpm1, rpm2, shutterState, mfc)
    }
    }

    override fun onStart() {
        super.onStart()
        UsbServiceManager.setUsbMessageListener(this)
        UsbServiceManager.enableUartReception()
    }
    override fun onResume() {
        super.onResume()

        // Reinitialize the USB Service Manager
        UsbServiceManager.initialize(this)

        UsbServiceManager.setUartReceivingHandler { data ->
            parseUartData(data, this)
        }

        // Re-enable UART reception if needed
        UsbServiceManager.enableUartReception()

        // Re-set USB listener
        UsbServiceManager.setUsbMessageListener(this)

        Log.d("USB", "UsbServiceManager reinitialized in onResume()")
    }


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityUserBinding.inflate(layoutInflater)
        setContentView(binding.root)
        hideSystemUI()
        authenticationPassword = SecureAdminPreferences.getAuthPassword(this) // Get password safely
        sharedViewModel = ViewModelProvider(this)[SharedViewModel::class.java]

        val filter = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        registerReceiver(usbReceiver, filter)

        /*UsbServiceManager.setUsbMessageListener(object : UsbServiceManager.UsbMessageListener {
            override fun onUsbMessage(message: String) {
                Log.d("USER_ACTIVITY", "Received UART: $message")
                parseUartData(message, this@UserActivity)
            }
        })*/

        UsbServiceManager.initialize(this)

        val formattedData = byteArrayOf(2, 1, 0)
        Log.d("USB_DEBUG", "Sending formatted data: ${formattedData.joinToString()}")
        UsbServiceManager.communicator?.send(formattedData)

        UsbServiceManager.setUartReceivingHandler { data ->
            parseUartData(data, this)
        }

        /*communicator = object : AccessoryCommunicator(this) {
            override fun onReceive(payload: ByteArray, length: Int) {
                val message = String(payload, 0, length)
                runOnUiThread {
                    // Handle USB data here
                    //sendUartData(message)
                    Toast.makeText(this@UserActivity, "USB Receive: $message", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onError(msg: String) {
                runOnUiThread {
                    Toast.makeText(this@UserActivity, "USB Error: $msg", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onConnected() {
                runOnUiThread {
                    Toast.makeText(this@UserActivity, "USB Connected", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onDisconnected() {
                runOnUiThread {
                    Toast.makeText(this@UserActivity, "USB Disconnected", Toast.LENGTH_SHORT).show()
                }
            }
        }*/

        val databaseHelper = DatabaseHelper(this)
        //val systemSetting = SystemSettingsFragment()
        timerSettings = TimerFragment()
        userdb = UserdbFragment()
        // Initialize UARTManager
//        uartManager = UARTManager(this)
        /* {
            override fun onDataReceived(data: String) {
                // Handle data here
            }
        })*/

        nextButton = binding.nextButton
        backButton = binding.backButton

        handlerThread = HandlerThread("UART_Thread").apply { start() }
        handler = Handler(handlerThread.looper)

/*        handler.post {
            uartManager.startReading(this@UserActivity)
        }*/

        val systemSettingsBtn: ImageButton = binding.iconSystemSettings
        val actionSettingsBtn: ImageButton =binding.iconActionSettings
        val heliumSettingsBtn: ImageButton = binding.iconHeliumSettings
        val irradiationSettingsBtn : ImageButton = binding.iconIrradiationSettings
//        val userName:TextView = binding.username
        val sampleName:TextView = binding.samplenameTextview
        fragmentLayout = binding.fragment

        userImageButton = binding.userButton //userImageButton
        btnUserSettings = binding.settingsButton
//        logoutButton = binding.logoutButton

        loadingContainer = binding.loadingContainer
        progressBar = binding.loadingProgressBar
        progressText = binding.progressText
        completionBar = binding.completionBar
        errorBar = binding.errorBar
        overlayView = binding.overlay
        btnBrightness = binding.btnBrightness
        brightnessCard = binding.brightnessCard
        seekBarBrightness = binding.brightnessSeekBar
        brightnessOverlay = binding.brightnessOverlay
        val screenSaver: ImageButton = binding.screensaverButton

        // Get current brightness level
        try {
            val brightness = Settings.System.getInt(contentResolver, Settings.System.SCREEN_BRIGHTNESS)
            seekBarBrightness.progress = brightness
        } catch (e: Settings.SettingNotFoundException) {
            e.printStackTrace()
        }
    updateUsername()

    // Toggle Visibility of Settings & Logout Buttons
        /*userImageButton.setOnClickListener {
            if (logout.visibility == View.GONE) {
//                btnUserSettings.visibility = View.VISIBLE
                logout.visibility = View.VISIBLE
            } else {
//                btnUserSettings.visibility = View.GONE
                logout.visibility = View.GONE
            }
        }*/
        // FAB Click - Show/Hide Brightness Bar
       /* btnBrightness.setOnClickListener {
            // Toggle visibility of brightnessCard
            brightnessCard.visibility = if (brightnessCard.visibility == View.VISIBLE) {
                // Set the icon for "hidden" state
//                btnBrightness.setImageResource(R.drawable.baseline_radio_button_unchecked_24)  // Replace with your off icon
                View.GONE
            } else {
                // Set the icon for "visible" state
//                btnBrightness.setImageResource(R.drawable.baseline_radio_button_checked_24)  // Replace with your on icon
                View.VISIBLE
            }
        }*/
    btnBrightness.setOnClickListener {
        if (brightnessCard.visibility == View.VISIBLE) {
            hideBrightnessCard()
        } else {
            showBrightnessCard()
        }
    }

    brightnessOverlay.setOnClickListener {
        hideBrightnessCard() // Hide when clicking outside
    }
        // SeekBar Change Listener - Adjust Brightness in Real-time
        seekBarBrightness.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    val minBrightness = 0.01f  // Prevents complete darkness
                    val maxBrightness = 1.0f
                    val brightness = (progress / 255f).coerceIn(minBrightness, maxBrightness)

                    val layoutParams = window.attributes
                    layoutParams.screenBrightness = brightness
                    window.attributes = layoutParams
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        screenSaver.setOnClickListener {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                setClassName("com.android.systemui", "com.android.systemui.Somnambulator")
            }
            startActivity(intent)
        }
        // Start updating date and time
        startUpdatingDateTime(binding.dateTimeTextView)

        // Initialize ViewModel with factory
        val factory = TimerViewModelFactory(application)
        timerViewModel = ViewModelProvider(this, factory)[TimerViewModel::class.java]

        gotoTimer()
        backButton.setOnClickListener{//heliumSettingsBtn
            gotoTimer()
        }


        /*nextButton.setOnClickListener { // actionSettingsBtn
            val sharedPreferences2 = getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
            val isflowStarted = sharedPreferences2.getBoolean("isflowStarted", false)
            val isFlowValid = sharedPreferences2.getBoolean("isFlowValid", false)
            val isOverride = sharedPreferences2.getBoolean("isOverride", false)
            if (isflowStarted && isFlowValid) {
                gotoAction()
                Log.d("Helium status", "Helium Flow started - $isflowStarted , Flow Valid - $isFlowValid , Helium Overrided - $isOverride")
            } else {
                val dialog = AlertDialog.Builder(this)
                    .setTitle(SpannableString("Override Helium Flow").apply {
                        setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    })
                    .setMessage(SpannableString("Do you want to override the Helium flow?").apply {
                        setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                    })
                    .setPositiveButton("Override") { _, _ ->
                        showAdminPasswordDialog()
                    }
                    .setNegativeButton("No") { dialogInterface, _ ->
                        dialogInterface.dismiss()
                    }
                    .create()

                dialog.setOnShowListener {
                    // Access the title, message, and button views
                    val titleTextView = dialog.findViewById<TextView>(android.R.id.title)
                    val messageTextView = dialog.findViewById<TextView>(android.R.id.message)
                    val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

                    // Set text size for title, message, and buttons
                    titleTextView?.textSize = 25f
                    messageTextView?.textSize = 25f
                    positiveButton.textSize = 25f
                    negativeButton.textSize = 25f

                    // Set the color for buttons
                    positiveButton.setTextColor(ContextCompat.getColor(this, R.color.lavendar)) // Assuming you have lavendar color defined
                    negativeButton.setTextColor(Color.RED) // Red
                }

                dialog.show()
            }
        }*/

        nextButton.setOnClickListener {
            val sharedPreferences2 = getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
            val isflowStarted = sharedPreferences2.getBoolean("isflowStarted", false)
            val isFlowValid = sharedPreferences2.getBoolean("isFlowValid", false)
            val isOverride = sharedPreferences2.getBoolean("isOverride", false)

            if (isflowStarted && isFlowValid) {
                gotoAction()
                Log.d("Helium status", "Helium Flow started - $isflowStarted , Flow Valid - $isFlowValid , Helium Overrided - $isOverride")
            } else {
                val dialog = AlertDialog.Builder(this)
                    .setTitle(SpannableString("Override Helium Flow").apply {
                        setSpan(
                            AbsoluteSizeSpan(resources.getDimensionPixelSize(R.dimen.next_button_override)),
                            0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    })
                    .setMessage(SpannableString("Do you want to override the Helium flow?").apply {
                        setSpan(
                            AbsoluteSizeSpan(resources.getDimensionPixelSize(R.dimen.next_button_override)),
                            0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                        )
                    })
                    .setPositiveButton("Override") { _, _ ->
                        showAdminPasswordDialog()
                    }
                    .setNegativeButton("No") { dialogInterface, _ ->
                        dialogInterface.dismiss()
                    }
                    .create()

                dialog.setOnShowListener {
                    val titleTextView = dialog.findViewById<TextView>(android.R.id.title)
                    val messageTextView = dialog.findViewById<TextView>(android.R.id.message)
                    val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                    val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

                    val overrideSize = resources.getDimension(R.dimen.next_button_override) / resources.displayMetrics.density

                    titleTextView?.textSize = overrideSize
                    messageTextView?.textSize = overrideSize
                    positiveButton.textSize = overrideSize
                    negativeButton.textSize = overrideSize

                    positiveButton.setTextColor(ContextCompat.getColor(this, R.color.lavendar))
                    negativeButton.setTextColor(Color.RED)
                }

                dialog.show()
            }
        }

        userImageButton.setOnClickListener{
//            gotoUserdb()
            backButton.isVisible = true
            nextButton.isVisible = false
            gotoUserSettings()
        }

        logout = binding.logOutButton
        logoutConfirmationLayout = binding.logoutConfirmationLayout
        btnConfirmLogout = binding.confirm
        btnCancelLogout = binding.cancel

        samplechangeConfirmationLayout = binding.SamplechangeConfirmationLayout
        sampleChange = binding.sampleImageButton
        samplenameEditText = binding.samplenameEditText
        saveChanges = binding.btnUpdate
        newSample = binding.btnnewSample
        sampleCancel = binding.btnSampleLogout
        btnConfirmLogout.setOnClickListener{
            logout()
        }
        // Cancel logout
        btnCancelLogout.setOnClickListener {
            logoutConfirmationLayout.visibility = View.GONE
            overlayView.visibility = View.GONE
            fragmentLayout.isEnabled = true
        }
        // Show the logout confirmation layout when the TextView is clicked
        logout.setOnClickListener {
            logoutConfirmationLayout.visibility = View.VISIBLE
            overlayView.visibility = View.VISIBLE
            fragmentLayout.isEnabled = false
        }
        sampleChange.isEnabled = false
        sampleChange.setOnClickListener{
            samplechangeConfirmationLayout.visibility = View.VISIBLE
            overlayView.visibility = View.VISIBLE
            samplenameEditText.setText(sampleName.text.toString())
            fragmentLayout.isEnabled = false
        }
        saveChanges.setOnClickListener{
            samplechangeConfirmationLayout.visibility = View.GONE
            sampleName.setText(samplenameEditText.text.toString())
            overlayView.visibility = View.GONE
            fragmentLayout.isEnabled = true
        }
        newSample.setOnClickListener{
            samplechangeConfirmationLayout.visibility = View.GONE
            overlayView.visibility = View.GONE
            sampleName.setText("Sample name")
//            gotoSample(SampleFragment())
        }
        sampleCancel.setOnClickListener{
            samplechangeConfirmationLayout.visibility = View.GONE
            overlayView.visibility = View.GONE
            fragmentLayout.isEnabled = true
        }
        binding.pageTitle.setOnClickListener{
//            updateLoadingBar()
        }
    }
    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            val v = currentFocus
            if (v != null) {
                val location = intArrayOf(0, 0)
                brightnessCard.getLocationOnScreen(location) // Get brightness card position
                val x = event.rawX
                val y = event.rawY

                // Check if touch is outside brightnessCard
                if (x < location[0] || x > location[0] + brightnessCard.width ||
                    y < location[1] || y > location[1] + brightnessCard.height) {
                    hideBrightnessCard()
                }
            }
        }
        return super.dispatchTouchEvent(event)
    }

    fun openLogout(){
        logoutConfirmationLayout.visibility = View.VISIBLE
        overlayView.visibility = View.VISIBLE
        fragmentLayout.isEnabled = false
    }

    // Hide the brightness card
   /* private fun hideBrightnessCard() {
        if (brightnessCard.visibility == View.VISIBLE) {
            brightnessCard.visibility = View.GONE
        }
    }*/
// Show Brightness Card
    private fun showBrightnessCard() {
        brightnessCard.visibility = View.VISIBLE
        brightnessOverlay.visibility = View.VISIBLE // Enable overlay
    }

    // Hide Brightness Card
    private fun hideBrightnessCard() {
        brightnessCard.visibility = View.GONE
        brightnessOverlay.visibility = View.GONE // Disable overlay
    }
    fun onDataReceived(data: String) {
        // Handle the received data, e.g., update the UI
        parseUartData(data)
        Log.d("UARTActivity", data)
    }

    // Function to replace the fragment
    fun replaceFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment, fragment)
//            .addToBackStack(null) // Optional: adds the transaction to the back stack
            .commit()
    }
    fun setInputProvidedStatus(status: Boolean) {
        isInputProvided = status
    }
    fun setFlowStatus(status:Boolean){
        isflowStarted = status
    }
    fun setSystemSettingsStatus(status: Boolean){
        isSytemSet = status
    }
    fun setOverride(status: Boolean){
        isOverride = status
    }
    fun setTimerStatus(status: Boolean) {
        isTimerCompleted = status
    }
    fun setTimerStart(status: Boolean) {
        isTimerStarted = status
    }

    fun setHeliumStopped(status: Boolean){
        isFlowStopped = status
    }

    private fun setTimerSettings(){
        binding.pageTitle.text = "Helium Settings"
//        binding.iconSystemSettings.setImageResource(R.drawable.device_configuration)
        binding.iconHeliumSettings.setImageResource(R.drawable.helium_settings_on)
//        binding.iconIrradiationSettings.setImageResource(R.drawable.exposure_settings)
        binding.iconHeliumSettings.setBackgroundResource(R.drawable.helium_settings_hlbg)
//        binding.iconSystemSettings.setBackgroundColor(Color.TRANSPARENT)
//        binding.iconActionSettings.setBackgroundColor(Color.TRANSPARENT)
//        binding.iconIrradiationSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconActionSettings.setImageResource(R.drawable.irradation2)
        binding.iconActionSettings.setBackgroundColor(Color.TRANSPARENT)

    }
    private fun setIrradiationSettings(){
        binding.iconSystemSettings.setImageResource(R.drawable.device_configuration)
        binding.iconHeliumSettings.setImageResource(R.drawable.helium_settings)
        binding.iconIrradiationSettings.setImageResource(R.drawable.exposure_settings_on)
        binding.pageTitle.text = "Irradiation"
        binding.iconIrradiationSettings.setBackgroundResource(R.drawable.helium_settings_hlbg)
        binding.iconHeliumSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconSystemSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconActionSettings.setBackgroundColor(Color.TRANSPARENT)
    }

    private fun setHomeSettings(){
        binding.samplenameTextview.text = "Enter Sample name"
        binding.pageTitle.text = "Home"
        setInputProvidedStatus(false)
        binding.iconHeliumSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconSystemSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconActionSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconIrradiationSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconSystemSettings.setImageResource(R.drawable.device_configuration)
        binding.iconHeliumSettings.setImageResource(R.drawable.helium_settings)
        binding.iconIrradiationSettings.setImageResource(R.drawable.exposure_settings)
    }
    private fun setUserSettings(){
        binding.pageTitle.text = "User Settings"
        binding.iconActionSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconHeliumSettings.setImageResource(R.drawable.helium_settings)
//        binding.iconSystemSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconHeliumSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconActionSettings.setImageResource(R.drawable.irradation2)
//        binding.iconIrradiationSettings.setBackgroundColor(Color.TRANSPARENT)
    }
    private fun setActionSettings(){
        binding.pageTitle.text = "Irradiation"
        binding.iconActionSettings.setImageResource(R.drawable.irradiation2_on)
        binding.iconActionSettings.setBackgroundResource(R.drawable.circular_background)
//        binding.iconSystemSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconHeliumSettings.setImageResource(R.drawable.helium_settings)
        binding.iconHeliumSettings.setBackgroundColor(Color.TRANSPARENT)
//        binding.iconIrradiationSettings.setBackgroundColor(Color.TRANSPARENT)
    }

    private fun setSystemSettings(){
        binding.iconSystemSettings.setImageResource(R.drawable.device_configuration_on)
        binding.iconHeliumSettings.setImageResource(R.drawable.helium_settings)
        binding.iconIrradiationSettings.setImageResource(R.drawable.exposure_settings)
        binding.pageTitle.text = "System Settings"
        binding.iconSystemSettings.setBackgroundResource(R.drawable.helium_settings_hlbg)
        binding.iconActionSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconHeliumSettings.setBackgroundColor(Color.TRANSPARENT)
        binding.iconIrradiationSettings.setBackgroundColor(Color.TRANSPARENT)
    }
    private fun updateUsername() {
        val dbHelper = DatabaseHelper(this) // Replace with your SQLite helper class name
        val cursor = dbHelper.lastUser
        if (cursor != null && cursor.moveToFirst()) {
//            val userName: TextView = binding.username
            val column2Value = cursor.getString(cursor.getColumnIndexOrThrow("USERNAME"))
//            userName.text = column2Value
            userImageButton.text = column2Value
            sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val editor = sharedPreferences.edit()
            editor.putString("USERNAME", column2Value)
            editor.apply()
            Log.d("Database", "Last Entry, Column2: $column2Value")
        } else {
            Log.d("Database", "No entries found in the database.")
            // If no user is found, check SharedPreferences for a previously stored username
            val sharedPreferences = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            val savedUsername = sharedPreferences.getString("USERNAME", "Unknown User")
        }
        cursor?.close()
    }

    private fun showFragment(fragment: Fragment) {
        val transaction = supportFragmentManager.beginTransaction()

        // Hide all other fragments
        for (frag in supportFragmentManager.fragments) {
            if (frag != fragment) {
                transaction.hide(frag) // Hide instead of detach
            }
        }

        // Check if the fragment is already added
        if (!fragment.isAdded) {
            transaction.add(R.id.fragment, fragment)
        } else {
            transaction.show(fragment) // Show instead of attach
        }

        transaction.commit()
    }

    // Call this method on button clicks
    private fun gotoAction(){
        backButton.isVisible = true
        nextButton.isVisible = false
        setActionSettings()
        showFragment(actionSettings)
//        loadingContainer.visibility = View.VISIBLE
    }

    fun gotoTimer(){
        backButton.isVisible = false
        nextButton.isVisible = true
        sampleUichange(false)
        setTimerSettings()
        showFragment(timerSettings)
//        loadingContainer.visibility = View.GONE
    }
    fun gotoUserdb(){
        setUserSettings()
        showFragment(userdb)
    }
    fun gotoUserSettings(){
//        binding.logOutButton.visibility = View.VISIBLE
        setUserSettings()
        showFragment(userSettings)
    }

    fun setSampleName(inputText: String) {
        sampleUichange(true)
        val sampleName: TextView = binding.samplenameTextview
        sampleName.visibility = View.VISIBLE
        sampleName.text = inputText // Set the text of the TextView
    }

    fun removeSampleName(){
        sampleUichange(false)
    }

    private fun sampleUichange(status: Boolean){
        binding.sampleImageButton.visibility = if(status) View.VISIBLE else View.GONE
        binding.samplenameTextview.visibility = if(status) View.VISIBLE else View.GONE
    }
    fun parseUartData(data: String): Map<String, Any> {
        val result = mutableMapOf<String, Any>()

        try {
            val regex = """01(\d)(\d+)02(\d)(\d+)03(\d)(\d+)04(\d)([\d.]+)""".toRegex()
            val matchResult = regex.find(data)

            if (matchResult != null) {
                val groups = matchResult.groupValues

                result["RPM1"] = groups[2].toInt()  // RPM1 value
                result["RPM2"] = groups[4].toInt()  // RPM2 value
                result["ShutterState"] = groups[6].toInt()  // Shutter state
                result["MFC"] = groups[8].toFloat()  // MFC value
            } else {
                Log.e("UART", "Invalid data format: $data")
            }
        } catch (e: Exception) {
            Log.e("UART", "Error parsing UART data: ${e.message}")
        }

        return result
    }


    /**
     * Safe substring function to prevent crashes.
     */
    private fun String.safeSubstring(start: Int, end: Int): String? {
        return if (start in 0..this.length && end in 0..this.length && start < end) {
            this.substring(start, end)
        } else {
            Log.e("UART", "Substring out of bounds: start=$start, end=$end, length=${this.length}")
            null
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
    private fun logout() {
//        uartManager.send("0001440")
        sendUartDataAsString("0001440")
        sendUartDataAsString("0001550")
        sendUartDataAsString("0001130")
        val formattedData = byteArrayOf(2, 2, 0)
        Log.d("USB_DEBUG", "Sending formatted data: ${formattedData.joinToString()}")
        UsbServiceManager.communicator?.send(formattedData)
//        uartManager.send("0001550")
//        uartManager.send("0001130")
//        uartManager.stopReading()
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)//this.
        finish()//this.
    }

    fun hideProgressbar(){
        binding.loadingContainer.visibility = View.GONE
    }

    // Call these methods when status changes
    fun startLoading() {
        isTimerStarted = true
        isTimerCompleted = false
        isError = false
//        updateLoadingBar()
    }

    fun markCompleted() {
        isTimerStarted = false
        isTimerCompleted = true
        isError = false
//        updateLoadingBar()
    }

    fun markError() {
        isTimerStarted = false
        isTimerCompleted = false
        isError = true
//        updateLoadingBar()
    }

    fun startFillingAnimation(totalTimeSeconds: Int) {
        progressBar.visibility = View.VISIBLE
        progressBar.max = totalTimeSeconds // Set max progress to total time
        progressText.text = "Helium is filling..."
        val timer = object : CountDownTimer((totalTimeSeconds * 1000).toLong(), 1000) { // Update every second
            override fun onTick(millisUntilFinished: Long) {
                val secondsElapsed = totalTimeSeconds - (millisUntilFinished / 1000).toInt()
                progressBar.progress = secondsElapsed
            }

            override fun onFinish() {
                progressBar.progress = totalTimeSeconds // Ensure full progress when finished
                progressText.text = "Helium filled"
            }
        }
        timer.start()
    }

    fun disableButton(){
//        binding.iconHeliumSettings.isEnabled = false
//        binding.iconSystemSettings.isEnabled = false
        binding.backButton.isEnabled = false
        binding.userButton.isEnabled = false
        binding.backButton.isClickable = false
        binding.backButton.alpha = 0.4f
//        binding.sampleImageButton.isEnabled = false
//        Toast.makeText(this,"Irradiation is in progress",Toast.LENGTH_SHORT).show()
    }
    fun enableButton(){
//        binding.iconHeliumSettings.isEnabled = true
//        binding.iconSystemSettings.isEnabled = true
        binding.backButton.isEnabled = true
        binding.userButton.isEnabled = true
        binding.backButton.isClickable = true
        binding.backButton.alpha = 1.0f
//        binding.sampleImageButton.isEnabled = true
    }
    override fun onDestroy() {
        super.onDestroy()
        val stopData = "0001550"
//        (this as? UserActivity)?.uartManager?.send(stopData)
        communicator?.send(stopData.toByteArray())
//        uartManager.stopReading() // Stop UART reception when activity is destroyed
        handlerThread.quitSafely()
    }
    private fun hideSystemUI(){
        window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        or View.SYSTEM_UI_FLAG_FULLSCREEN
                )
    }
    /*private fun showAdminPasswordDialog() {
        val builder = AlertDialog.Builder(this)
        builder.setTitle(SpannableString("Enter Authentication password").apply {
            setSpan(AbsoluteSizeSpan(25, true), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        })

        // Create a horizontal LinearLayout
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(40, 20, 40, 20)
        }

        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            textSize = 25f // Set the text size of the EditText to 25sp
        }

        val toggleView = ImageView(this).apply {
            setImageResource(R.drawable.ic_eye_closed) // Use your drawable
            setPadding(20, 0, 0, 0)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            // Toggle password visibility
            setOnClickListener {
                if (input.inputType == (InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                    input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
                    setImageResource(R.drawable.ic_eye_open) // Eye open icon
                } else {
                    input.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
                    setImageResource(R.drawable.ic_eye_closed) // Eye closed icon
                }
                input.setSelection(input.text.length) // Keep cursor at end
            }
        }

        layout.addView(input)
        layout.addView(toggleView)
        builder.setView(layout)

        builder.setPositiveButton("Submit") { _, _ ->
            val enteredPassword = input.text.toString().trim()

            if (enteredPassword == authenticationPassword) {
                isOverride = true
                val sharedPreferences = getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
                sharedPreferences.edit()
                    .putBoolean("isOverride", true)
                    .putBoolean("isTimerCompleted",false)
                    .apply()
                gotoAction()
                Toast.makeText(this, "Override successful", Toast.LENGTH_SHORT).show()
                Log.d("Helium status", "Helium Overrided - $isOverride")
            } else {
                Toast.makeText(this, "Incorrect password! Please try again.", Toast.LENGTH_SHORT).show()
                showAdminPasswordDialog()
            }
        }

        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }

        val dialog = builder.create()
        dialog.setOnShowListener {
            // Set the text size of the buttons
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.textSize = 25f
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.textSize = 25f

            // Set the color of the buttons
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(ContextCompat.getColor(this, R.color.lavendar)) // Lavender color
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(Color.RED) // Red color for negative button
        }
        dialog.show()
    }*/

    private fun showAdminPasswordDialog() {
        val textSizePx = resources.getDimension(R.dimen.authentication_password)
        val textSizeSp = textSizePx / resources.displayMetrics.scaledDensity

        val builder = AlertDialog.Builder(this)
        builder.setTitle(SpannableString("Enter Authentication password").apply {
            setSpan(
                AbsoluteSizeSpan(resources.getDimensionPixelSize(R.dimen.authentication_password)),
                0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
        })

        // Horizontal LinearLayout
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(40, 20, 40, 20)
        }

        val input = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            textSize = textSizeSp  // adaptive text size
        }

        val toggleView = ImageView(this).apply {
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

        layout.addView(input)
        layout.addView(toggleView)
        builder.setView(layout)

        builder.setPositiveButton("Submit") { _, _ ->
            val enteredPassword = input.text.toString().trim()
            if (enteredPassword == authenticationPassword) {
                isOverride = true
                val sharedPreferences = getSharedPreferences("AppPreferences", Context.MODE_PRIVATE)
                sharedPreferences.edit()
                    .putBoolean("isOverride", true)
                    .putBoolean("isTimerCompleted", false)
                    .apply()
                gotoAction()
                Toast.makeText(this, "Override successful", Toast.LENGTH_SHORT).show()
                Log.d("Helium status", "Helium Overrided - $isOverride")
            } else {
                Toast.makeText(this, "Incorrect password! Please try again.", Toast.LENGTH_SHORT).show()
                showAdminPasswordDialog()
            }
        }

        builder.setNegativeButton("Cancel") { dialog, _ -> dialog.dismiss() }

        val dialog = builder.create()
        dialog.setOnShowListener {
            val positiveButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            val negativeButton = dialog.getButton(AlertDialog.BUTTON_NEGATIVE)

            positiveButton?.textSize = textSizeSp
            negativeButton?.textSize = textSizeSp

            positiveButton?.setTextColor(ContextCompat.getColor(this, R.color.lavendar))
            negativeButton?.setTextColor(Color.RED)
        }
        dialog.show()
    }


    // Helper method to get current username from SharedPreferences
    fun getCurrentUsername(): String {
        val sharedPrefs = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        return sharedPrefs.getString("USERNAME", "") ?: ""
    }

    /*fun sendUartData(data: String) {
        val dataBytes = data.toByteArray()
        val payload = ByteArray(2 + dataBytes.size)
        payload[0] = 3 // Activity ID
        payload[1] = 1 // Function ID
        System.arraycopy(dataBytes, 0, payload, 2, dataBytes.size)

        communicator?.send(payload)
        Log.d("UART_SEND", "UART Payload sent: $data")
    }*/
    fun sendUartData(data: String) {
        val payload = data.toByteArray()
//        communicator?.send(payload)
        UsbServiceManager.communicator?.send(payload)
        Log.d("UART_SEND", "Sent raw UART data: $data")
    }

    override fun onUsbMessage(message: String) {
        runOnUiThread {
            if (message.startsWith(UsbServiceManager.UART_TAG)) {
                val uartData = message.removePrefix(UsbServiceManager.UART_TAG)
                Log.d("USB_UART_RECEIVED", "UART received: $uartData")
//                printLineToUI("UART> $uartData")
            } else {
                Log.w("USB_UART_RECEIVED", "Non-UART data ignored in UserActivity")
            }
        }
    }



    // Make sure the logout function is properly defined
    /*fun logout() {
        // Stop any ongoing processes
        uartManager.stopReading()
//        // Clear any shared preferences that should be reset on logout
//        val editor = getSharedPreferences("UserPrefs", Context.MODE_PRIVATE).edit()
//        editor.remove("isTimerStarted")
//        editor.remove("isTimerCompleted")
//        editor.apply()

        // Navigate to the login activity
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        this.startActivity(intent)
        this.finish()
    }*/
    fun parseUartData(data: String, activity: Activity) {
        try {
            var index = 0
            val extractedValues = mutableMapOf<String, String>()

            while (index < data.length) {
                if (index + 3 > data.length) {
                    Log.e("UARTParser", "Unexpected end of data at index $index")
                    break
                }

                val identifier = data.substring(index, index + 2)

                val length = data.substring(index + 2, index + 3).toIntOrNull()
                if (length == null) {
                    Log.e("UARTParser", "Invalid length format at index $index")
                    break
                }

                if (index + 3 + length > data.length) {
                    Log.e("UARTParser", "Data too short at index $index. Expected $length chars")
                    break
                }

                val value = data.substring(index + 3, index + 3 + length)
                extractedValues[identifier] = value

                index += 3 + length
            }

            /*val sharedViewModel = ViewModelProvider(activity as ViewModelStoreOwner)
                .get(SharedViewModel::class.java)*/

            sharedViewModel.updateData(extractedValues)
//            sharedViewModel.updateUartData(extractedValues)

            Log.d("UARTParser", "Parsed: $extractedValues")

        } catch (e: Exception) {
            Log.e("UARTParser", "Exception parsing UART: ${e.message}")
        }
    }

    fun startUsbReceivingAndImporting() {
        isUsbReceivingMode = true
        val formattedData = byteArrayOf(1, 2, 0) // or your trigger packet
        communicator?.send(formattedData)
//        Toast.makeText(this, "USB Receive Started", Toast.LENGTH_SHORT).show()
        Handler(Looper.getMainLooper()).post {
            Toast.makeText(this, "USB Receive Started", Toast.LENGTH_SHORT).show()
        }

    }
    object Base64Util {
        fun isBase64Encoded(str: String): Boolean {
            return try {
                val decoded = Base64.decode(str, Base64.DEFAULT)
                val reEncoded = Base64.encodeToString(decoded, Base64.NO_WRAP).trim()
                reEncoded == str.trim()
            } catch (e: Exception) {
                false
            }
        }
    }

    fun handleUsbMessage(message: String) {
        usbInputBuffer.append(message)

        while (usbInputBuffer.contains("\n")) {
            val index = usbInputBuffer.indexOf("\n")
            val fullLine = usbInputBuffer.substring(0, index).trim()
            usbInputBuffer.delete(0, index + 1)

            Log.d("USB_RECEIVE", "Processing line: $fullLine")

            when {
                fullLine.startsWith("FILE_START:") -> {
                    val fileName = fullLine.removePrefix("FILE_START:").trim()
                    currentFile = File(getExternalFilesDir(null), fileName)
                    fileWriter = BufferedWriter(FileWriter(currentFile!!))
//                    Toast.makeText(this, "Receiving file: $fileName", Toast.LENGTH_SHORT).show()
                    Handler(Looper.getMainLooper()).post {
                        Toast.makeText(this, "Receiving file: $fileName", Toast.LENGTH_SHORT).show()
                    }

                    receivingFiles = true // ✅ Start flag

                    // Flush any pending chunks that arrived before FILE_START
                    for (chunk in pendingChunks) {
                        if (Base64Util.isBase64Encoded(chunk)) {
                            writeChunkToFile(chunk)
                        } else {
                            Log.w("USB_RECEIVE", "Skipped non-base64 pre-header chunk: $chunk")
                        }
                    }
                    pendingChunks.clear()
                }
                fullLine.startsWith("FILE_END:") -> {
                    val fileName = fullLine.removePrefix("FILE_END:").trim()
                    if (currentFile != null && currentFile!!.name == fileName) {
                        try {
                            fileWriter?.close()
                            fileWriter = null
//                            Toast.makeText(this, "File received: $fileName", Toast.LENGTH_SHORT).show()
                            Handler(Looper.getMainLooper()).post {
                                Toast.makeText(this, "File Received: $fileName", Toast.LENGTH_SHORT).show()
                            }

                            // ✅ Import the just-received CSV file into DB
                            val dbHelper = DatabaseHelper(this)
                            importCSVToDatabase(this, currentFile!!, dbHelper)//mergeCSVIntoDatabase
                            Log.d("USB_RECEIVE", "Imported to DB: $fileName")

                        } catch (e: Exception) {
                            Log.e("USB_RECEIVE", "Error during file close or import: ${e.message}", e)
                            Toast.makeText(this, "Error during file close or import: ${e.message}", Toast.LENGTH_SHORT).show()
                            Handler(Looper.getMainLooper()).post {
                                Toast.makeText(this, "Error during file close or import: ${e.message}", Toast.LENGTH_SHORT).show()
                            }

                        } finally {
                            currentFile = null
                            Handler(Looper.getMainLooper()).postDelayed({
                                UsbServiceManager.clearUsbReceivingHandler()
                            }, 2000) // Delay in ms (enough to get all files)
                        }
                    }
                }
                else -> {
                    if (fileWriter == null) {
                        // No file open yet - buffer this chunk
                        pendingChunks.add(fullLine)
                        Log.w("USB_RECEIVE", "No file open yet, chunk buffered. Pending: ${pendingChunks.size}")
                    } else {
                        writeChunkToFile(fullLine)
                    }
                }
            }
        }
    }

    private fun writeChunkToFile(base64Chunk: String) {
        try {
            val decodedBytes = Base64.decode(base64Chunk, Base64.DEFAULT)
            val decodedString = String(decodedBytes, Charsets.UTF_8)

            Log.d("DECODE_LOG", "Decoded chunk:\n$decodedString")  // 👈 Add this line

            fileWriter?.write(decodedString)
            fileWriter?.newLine()
            fileWriter?.flush()
        } catch (e: Exception) {
            Log.e("USB_RECEIVE", "Error writing chunk to file", e)
        }
    }

    /*fun importCSVToDatabase(context: Context, csvFile: File, databaseHelper: DatabaseHelper) {
        var reader: BufferedReader? = null
        val db = databaseHelper.writableDatabase

        try {
            reader = BufferedReader(FileReader(csvFile))
            db.beginTransaction()

            val tableName = csvFile.name.substringBeforeLast(".")
            val headers = reader.readLine()?.split(",")?.map { it.trim() } ?: throw Exception("CSV is empty")

            // Fetch actual DB table columns
            val cursor = db.rawQuery("PRAGMA table_info($tableName)", null)
            val dbColumns = mutableListOf<String>()
            while (cursor.moveToNext()) {
                dbColumns.add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
            }
            cursor.close()

            Log.d("IMPORT_CSV", "CSV Headers: $headers")
            Log.d("IMPORT_CSV", "DB Columns: $dbColumns")

            if (!dbColumns.all { headers.contains(it) }) {
                throw Exception("CSV header does not match DB schema.")
            }

            val currentRow = StringBuilder()
            var line: String?

            while (reader.readLine().also { line = it } != null) {
                if (line.isNullOrBlank()) continue

                currentRow.append(line)
                val values = currentRow.toString().split(",").map { it.trim() }

                // Wait until row has at least expected number of columns
                if (values.size < dbColumns.size) {
                    currentRow.append("\n")
                    continue
                }

                // Skip malformed rows
                if (values.size > headers.size) {
                    Log.w("IMPORT_CSV", "Too many columns, skipping row: ${currentRow.toString()}")
                    currentRow.clear()
                    continue
                }

                try {
                    val contentValues = ContentValues()
                    for (column in dbColumns) {
                        val index = headers.indexOf(column)
                        if (index >= 0 && index < values.size) {
                            contentValues.put(column, values[index])
                        }
                    }
                    db.insertWithOnConflict(tableName, null, contentValues, SQLiteDatabase.CONFLICT_REPLACE)
                } catch (e: Exception) {
                    Log.e("IMPORT_CSV", "Error inserting row: ${currentRow.toString()} | ${e.message}")
                }
                currentRow.clear()
            }

            db.setTransactionSuccessful()
//            Toast.makeText(context, "CSV imported to $tableName", Toast.LENGTH_SHORT).show()

            Handler(Looper.getMainLooper()).post {
                Toast.makeText(this, "CSV imported to $tableName", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Log.e("IMPORT_CSV", "Import failed: ${e.message}", e)
//            Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(this, "Import failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }

        } finally {
            db.endTransaction()
            reader?.close()
        }
    }*/

    fun importCSVToDatabase(context: Context, csvFile: File, databaseHelper: DatabaseHelper) {
        val db = databaseHelper.writableDatabase
        var reader: CSVReader? = null

        try {
            val tableName = csvFile.name.substringBeforeLast(".")
            reader = CSVReader(FileReader(csvFile))
            db.beginTransaction()

            val headers = reader.readNext()?.map { it.trim() } ?: throw Exception("CSV is empty")

            // Fetch DB table columns
            val cursor = db.rawQuery("PRAGMA table_info($tableName)", null)
            val dbColumns = mutableListOf<String>()
            while (cursor.moveToNext()) {
                dbColumns.add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
            }
            cursor.close()

            Log.d("IMPORT_CSV", "CSV Headers: $headers")
            Log.d("IMPORT_CSV", "DB Columns: $dbColumns")

            if (!dbColumns.all { headers.contains(it) }) {
                throw Exception("CSV header does not match DB schema.")
            }

            var row: Array<String>?
            while (reader.readNext().also { row = it } != null) {
                if (row!!.size != headers.size) {
                    Log.w("IMPORT_CSV", "Skipping malformed row: ${row!!.joinToString(",")}")
                    continue
                }

                try {
                    val contentValues = ContentValues()
                    for (i in headers.indices) {
                        val column = headers[i]
                        if (dbColumns.contains(column)) {
                            contentValues.put(column, row!![i])
                        }
                    }
                    db.insertWithOnConflict(tableName, null, contentValues, SQLiteDatabase.CONFLICT_REPLACE)
                } catch (e: Exception) {
                    Log.e("IMPORT_CSV", "Error inserting row: ${row!!.joinToString(",")} | ${e.message}")
                }
            }

            db.setTransactionSuccessful()
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, "CSV imported to $tableName", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Log.e("IMPORT_CSV", "Import failed: ${e.message}", e)
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } finally {
            db.endTransaction()
            reader?.close()
        }
    }

    fun mergeCSVIntoDatabase(context: Context, csvFile: File, databaseHelper: DatabaseHelper) {
        val db = databaseHelper.writableDatabase
        var reader: CSVReader? = null

        try {
            val tableName = csvFile.name.substringBeforeLast(".")
            reader = CSVReader(FileReader(csvFile))
            db.beginTransaction()

            val headers = reader.readNext()?.map { it.trim() } ?: throw Exception("CSV is empty")

            // Get column list from DB
            val cursor = db.rawQuery("PRAGMA table_info($tableName)", null)
            val dbColumns = mutableListOf<String>()
            var primaryKeyColumn: String? = null

            while (cursor.moveToNext()) {
                val colName = cursor.getString(cursor.getColumnIndexOrThrow("name"))
                dbColumns.add(colName)
                if (cursor.getInt(cursor.getColumnIndexOrThrow("pk")) == 1) {
                    primaryKeyColumn = colName
                }
            }
            cursor.close()

            if (primaryKeyColumn == null) throw Exception("No primary key found for $tableName")

            Log.d("MERGE_CSV", "Primary key: $primaryKeyColumn")

            var row: Array<String>?
            while (reader.readNext().also { row = it } != null) {
                if (row!!.size != headers.size) {
                    Log.w("MERGE_CSV", "Skipping malformed row: ${row!!.joinToString(",")}")
                    continue
                }

                val valuesMap = headers.zip(row!!.toList()).toMap()

                // Check for existing entry based on primary key
                val primaryKeyValue = valuesMap[primaryKeyColumn]
                if (primaryKeyValue == null) {
                    Log.w("MERGE_CSV", "No primary key in row: ${row!!.joinToString(",")}")
                    continue
                }

                val existsCursor = db.rawQuery(
                    "SELECT COUNT(*) FROM $tableName WHERE $primaryKeyColumn = ?",
                    arrayOf(primaryKeyValue)
                )
                existsCursor.moveToFirst()
                val exists = existsCursor.getInt(0) > 0
                existsCursor.close()

                if (!exists) {
                    // Insert new row
                    val contentValues = ContentValues()
                    for ((key, value) in valuesMap) {
                        if (dbColumns.contains(key)) {
                            contentValues.put(key, value)
                        }
                    }
                    db.insertWithOnConflict(tableName, null, contentValues, SQLiteDatabase.CONFLICT_IGNORE)
                    Log.d("MERGE_CSV", "Inserted new row with $primaryKeyColumn = $primaryKeyValue")
                } else {
                    Log.d("MERGE_CSV", "Skipped existing row with $primaryKeyColumn = $primaryKeyValue")
                }
            }

            db.setTransactionSuccessful()
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, "Merged CSV into $tableName", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Log.e("MERGE_CSV", "Merge failed: ${e.message}", e)
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(context, "Merge failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        } finally {
            db.endTransaction()
            reader?.close()
        }
    }

}