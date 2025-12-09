package com.example.secondarydisplay.view

import android.app.Activity.RESULT_OK
import android.app.AlertDialog
import android.app.Dialog
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.provider.Settings
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.SeekBar
import android.widget.TableLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.OptIn
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import com.example.secondarydisplay.DatabaseHelper
import com.example.secondarydisplay.R
import com.example.secondarydisplay.databinding.FragmentUserSettingsBinding
import com.example.secondarydisplay.usb.UsbServiceManager
import com.example.secondarydisplay.view.UserActivity
import java.io.BufferedWriter
import java.io.FileInputStream
import java.io.OutputStreamWriter

private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [UserSettingsFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class UserSettingsFragment : Fragment() {
    private var _binding: FragmentUserSettingsBinding? = null
    private val binding get() = _binding!!
    private var activityCallback: UserActivity? = null

    private lateinit var showSampleLogButton: Button
    private lateinit var changePasswordButton: Button
    private lateinit var exportButton: Button
    private lateinit var logOutButton: Button
    private lateinit var screensaverButton: Button
    private lateinit var brightnessSeekBar: SeekBar
    private lateinit var databaseHelper: DatabaseHelper

    private var param1: String? = null
    private var param2: String? = null

    private val CREATE_FILE_REQUEST_CODE = 1
    private var selectedTable: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            param1 = it.getString(ARG_PARAM1)
            param2 = it.getString(ARG_PARAM2)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onAttach(context: Context) {
        super.onAttach(context)
        if (context is UserActivity) {
            activityCallback = context
        } else {
            throw RuntimeException("$context must be UserActivity")
        }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        databaseHelper = DatabaseHelper(requireContext())

        // Initialize UI components
        showSampleLogButton = binding.showSampleLogButton
        changePasswordButton = binding.changePasswordButton
        logOutButton = binding.logOutButton
        exportButton = binding.exportButton
//        screensaverButton = binding.screensaverButton
//        brightnessSeekBar = binding.brightnessSeekBar

        // Setup brightness slider
//        initializeBrightnessControl()

        // Setup button click listeners
        showSampleLogButton.setOnClickListener { showSampleLogDialog(getCurrentUsername()) }
        changePasswordButton.setOnClickListener { showChangePasswordDialog() }
        logOutButton.setOnClickListener { activityCallback?.openLogout() }//showLogoutConfirmationDialog()
//        exportButton.setOnClickListener{exportDatabaseWithScopedStorage(requireContext())}//showTableSelectionDialog()

        exportButton.setOnClickListener {
            val activity = requireActivity()
            if (activity is UserActivity) {
                UsbServiceManager.setUsbReceivingHandler { message ->
                    activity.handleUsbMessage(message)  // ✅ Add this method from SyncActivity
                }
                UsbServiceManager.communicator?.send(byteArrayOf(1, 2, 0))
                Toast.makeText(requireContext(), "USB receive started", Toast.LENGTH_SHORT).show()
            }
        }



//        screensaverButton.setOnClickListener { activateScreensaver() }
    }

    private fun initializeBrightnessControl() {
        try {
            // Get current brightness level
            val brightness = Settings.System.getInt(
                requireContext().contentResolver,
                Settings.System.SCREEN_BRIGHTNESS
            )
            brightnessSeekBar.progress = brightness

            // Set listener to change brightness
            brightnessSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser) {
                        val minBrightness = 0.01f  // Prevents complete darkness
                        val maxBrightness = 1.0f
                        val brightness = (progress / 255f).coerceIn(minBrightness, maxBrightness)

                        val layoutParams = requireActivity().window.attributes
                        layoutParams.screenBrightness = brightness
                        requireActivity().window.attributes = layoutParams
                    }
                }

                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        } catch (e: Settings.SettingNotFoundException) {
            e.printStackTrace()
        }
    }

/*    private fun showSampleLogDialog(username: String) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_sample_log, null)

        val dialog = Dialog(requireContext())
        dialog.setContentView(dialogView)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        val tableLayout = dialogView.findViewById<TableLayout>(R.id.sampleLogTable)
        val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
        val titleTextView = dialogView.findViewById<TextView>(R.id.titleTextView)

        // Update title to show username
        titleTextView.text = "Sample Log Records for $username"

        // Load data from database for specific user
        loadSampleLogDataForUser(username, tableLayout)

        // Setup close button
        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun loadSampleLogDataForUser(username: String, tableLayout: TableLayout) {
        // Create a selection query to filter by username
        val db = databaseHelper.readableDatabase
        val selection = "${DatabaseHelper.SAMPLE_USER_NAME} = ?"
        val selectionArgs = arrayOf(username)

        *//*val cursor = db.query(
            DatabaseHelper.SAMPLE_TABLE,
            null,
            selection,
            selectionArgs,
            null,
            null,
            null
        )*//*
        val cursor = db.query(
            DatabaseHelper.SAMPLE_TABLE,
            null,
            selection,
            selectionArgs,
            null,
            null,
            "${DatabaseHelper.SAMPLE_TIMESTAMP} DESC"  // Assuming SAMPLE_TIMESTAMP holds the datetime
        )


        // Add header row
        val headerRow = TableRow(context)
        headerRow.setBackgroundColor(Color.LTGRAY)

        val headerColumns = listOf(
            "Sample Name & ID", "Iteration",
            "Source RPM", "Collimator RPM", "Helium Flow Rate",
            "Shutter Mode", "Exposure Time", "Operational Time",
            "Remarks", "Timestamp"
        )

        headerColumns.forEach { columnName ->
            val headerTextView = TextView(context)
            headerTextView.text = columnName
            headerTextView.setTypeface(null, Typeface.BOLD)
            headerTextView.setPadding(8, 8, 8, 8)
            headerTextView.setTextColor(Color.BLACK)
            headerRow.addView(headerTextView)
        }

        tableLayout.addView(headerRow)

        if (cursor != null && cursor.moveToFirst()) {
            do {
                addRowFromCursor(cursor, tableLayout)
            } while (cursor.moveToNext())

            cursor.close()
        } else {
            // Add a "No data" row if the cursor is empty
            val row = TableRow(context)
            val textView = TextView(context)
            textView.text = "No sample records found for $username"
            textView.setPadding(8, 8, 8, 8)
            row.addView(textView)
            tableLayout.addView(row)
        }
    }

    @OptIn(UnstableApi::class)
    private fun addRowFromCursor(cursor: Cursor, tableLayout: TableLayout) {
        val row = TableRow(context)

        try {
            // Remove SI No and Username columns, start from Sample Name & ID
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("SAMPLE_NAME_ID")))

            // Handle the iteration column
            try {
                val iterationValue = cursor.getInt(cursor.getColumnIndexOrThrow("ITERATION"))
                addTextViewToRow(row, iterationValue.toString())
            } catch (e: Exception) {
                addTextViewToRow(row, "N/A")
            }

            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("SOURCE_RPM")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("COLLIMATOR_RPM")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("HELIUM_FLOW_RATE")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("SHUTTER_MODE")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("EXPOSURE_TIME")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("OPERATIONAL_TIME")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("REMARKS")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("TIMESTAMP")))

            // Add the row to the table
            tableLayout.addView(row)
        } catch (e: Exception) {
            Log.e("UserSettingsFragment", "Error creating row: ${e.message}")
        }
    }

    private fun addTextViewToRow(row: TableRow, text: String?) {
        val textView = TextView(context)
        textView.text = text ?: "N/A"
        textView.setPadding(8, 8, 8, 8)
        row.addView(textView)
    }*/

/*    private fun showSampleLogDialog(username: String) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_sample_log, null)

        val dialog = Dialog(requireContext())
        dialog.setContentView(dialogView)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        val headerLayout = dialogView.findViewById<TableLayout>(R.id.sampleLogHeader)
        val tableLayout = dialogView.findViewById<TableLayout>(R.id.sampleLogTable)
        val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
        val titleTextView = dialogView.findViewById<TextView>(R.id.titleTextView)

        titleTextView.text = "Sample Log Records for $username"
        tableLayout.removeAllViews() // Clear existing rows
        headerLayout.removeAllViews() // Clear existing headers

        loadSampleLogDataForUser(username, headerLayout, tableLayout)

        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
        dialog.show()

// Scroll sync between header and body
        val headerScrollView = dialog.findViewById<HorizontalScrollView>(R.id.headerScrollView)
        val bodyScrollView = dialog.findViewById<HorizontalScrollView>(R.id.bodyScrollView)

        bodyScrollView.viewTreeObserver.addOnScrollChangedListener {
            headerScrollView.scrollTo(bodyScrollView.scrollX, 0)
        }

    }*/
    private fun showSampleLogDialog(username: String) {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_sample_log, null)

        val dialog = Dialog(requireContext())
        dialog.setContentView(dialogView)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        val headerLayout = dialogView.findViewById<TableLayout>(R.id.sampleLogHeader)
        val tableLayout = dialogView.findViewById<TableLayout>(R.id.sampleLogTable)
        val closeButton = dialogView.findViewById<Button>(R.id.closeButton)
        val titleTextView = dialogView.findViewById<TextView>(R.id.titleTextView)

        titleTextView.text = "Sample Log Records for $username"

        val headerScroll = dialogView.findViewById<HorizontalScrollView>(R.id.headerScrollView)
        val bodyScroll = dialogView.findViewById<HorizontalScrollView>(R.id.bodyScrollView)

        bodyScroll.viewTreeObserver.addOnScrollChangedListener {
            headerScroll.scrollTo(bodyScroll.scrollX, 0)
        }

        headerLayout.removeAllViews()
        tableLayout.removeAllViews()

        // 👇 Load from DB
        loadSampleLogDataForUser(username, headerLayout, tableLayout)

        closeButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }



    private fun loadSampleLogDataForUser(username: String, headerLayout: TableLayout, tableLayout: TableLayout) {
        val db = databaseHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.SAMPLE_TABLE,
            null,
            "${DatabaseHelper.SAMPLE_USER_NAME} = ?",
            arrayOf(username),
            null,
            null,
            "${DatabaseHelper.SAMPLE_TIMESTAMP} DESC"
        )

        val headerTitles = listOf(
            "Sample Name & ID", "Iteration", "Source RPM", "Collimator RPM",
            "Helium Flow Rate", "Shutter Mode", "Exposure Time",
            "Operational Time", "Remarks", "Timestamp"
        )

        val columnWidths = IntArray(headerTitles.size) { 300 } // all columns fixed width 300px

        val headerRow = TableRow(context)
        headerTitles.forEachIndexed { i, title ->
            val tv = TextView(context).apply {
                text = title
                setTypeface(null, Typeface.BOLD)
                setPadding(8, 8, 8, 8)
                textSize = 20f
                gravity = Gravity.LEFT
                layoutParams = TableRow.LayoutParams(columnWidths[i], TableRow.LayoutParams.WRAP_CONTENT)
            }
            headerRow.addView(tv)
        }
        headerLayout.addView(headerRow)

        if (cursor != null && cursor.moveToFirst()) {
            do {
                val row = TableRow(context)
                val values = listOf(
                    cursor.getString(cursor.getColumnIndexOrThrow("SAMPLE_NAME_ID")),
                    cursor.getString(cursor.getColumnIndexOrThrow("ITERATION")),
                    cursor.getString(cursor.getColumnIndexOrThrow("SOURCE_RPM")),
                    cursor.getString(cursor.getColumnIndexOrThrow("COLLIMATOR_RPM")),
                    cursor.getString(cursor.getColumnIndexOrThrow("HELIUM_FLOW_RATE")),
                    cursor.getString(cursor.getColumnIndexOrThrow("SHUTTER_MODE")),
                    cursor.getString(cursor.getColumnIndexOrThrow("EXPOSURE_TIME")),
                    cursor.getString(cursor.getColumnIndexOrThrow("OPERATIONAL_TIME")),
                    cursor.getString(cursor.getColumnIndexOrThrow("REMARKS")),
                    cursor.getString(cursor.getColumnIndexOrThrow("TIMESTAMP"))
                )

                values.forEachIndexed { i, value ->
                    val tv = TextView(context).apply {
                        text = value
                        setPadding(8, 8, 8, 8)
                        textSize = 20f
                        layoutParams = TableRow.LayoutParams(columnWidths[i], TableRow.LayoutParams.WRAP_CONTENT)
                    }
                    row.addView(tv)
                }
                tableLayout.addView(row)

            } while (cursor.moveToNext())
            cursor.close()
        } else {
            val row = TableRow(context)
            val textView = TextView(context).apply {
                text = "No records found for $username"
                setPadding(8, 8, 8, 8)
                textSize = 18f
            }
            row.addView(textView)
            tableLayout.addView(row)
        }
    }

    @OptIn(UnstableApi::class)
    private fun addRowFromCursor(cursor: Cursor, tableLayout: TableLayout) {
        val row = TableRow(context)

        try {
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("SAMPLE_NAME_ID")))
            try {
                val iterationValue = cursor.getInt(cursor.getColumnIndexOrThrow("ITERATION"))
                addTextViewToRow(row, iterationValue.toString())
            } catch (e: Exception) {
                addTextViewToRow(row, "N/A")
            }

            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("SOURCE_RPM")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("COLLIMATOR_RPM")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("HELIUM_FLOW_RATE")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("SHUTTER_MODE")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("EXPOSURE_TIME")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("OPERATIONAL_TIME")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("REMARKS")))
            addTextViewToRow(row, cursor.getString(cursor.getColumnIndexOrThrow("TIMESTAMP")))

            tableLayout.addView(row)
        } catch (e: Exception) {
            Log.e("UserSettingsFragment", "Error creating row: ${e.message}")
        }
    }

    private fun addTextViewToRow(row: TableRow, text: String?) {
        val textView = TextView(context)
        textView.text = text ?: "N/A"
        textView.setPadding(8, 8, 8, 8)
        textView.textSize = 25f
        row.addView(textView)
    }

    private fun syncColumnWidths(header: TableLayout, body: TableLayout) {
        header.viewTreeObserver.addOnGlobalLayoutListener {
            if (header.childCount > 0 && body.childCount > 0) {
                val headerRow = header.getChildAt(0) as TableRow
                for (i in 0 until headerRow.childCount) {
                    val headerCell = headerRow.getChildAt(i) as TextView
                    var maxWidth = headerCell.measuredWidth

                    // Check every body row's column for max width
                    for (j in 0 until body.childCount) {
                        val bodyRow = body.getChildAt(j) as TableRow
                        if (i < bodyRow.childCount) {
                            val bodyCell = bodyRow.getChildAt(i) as TextView
                            maxWidth = maxOf(maxWidth, bodyCell.measuredWidth)
                        }
                    }

                    // Apply max width to all header and body cells in that column
                    headerCell.layoutParams.width = maxWidth
                    headerCell.requestLayout()

                    for (j in 0 until body.childCount) {
                        val bodyRow = body.getChildAt(j) as TableRow
                        if (i < bodyRow.childCount) {
                            val bodyCell = bodyRow.getChildAt(i) as TextView
                            bodyCell.layoutParams.width = maxWidth
                            bodyCell.requestLayout()
                        }
                    }
                }
            }
        }
    }

    private fun showChangePasswordDialog() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_change_password, null)

        val currentPasswordEditText = dialogView.findViewById<EditText>(R.id.currentPasswordEditText)
        val newPasswordEditText = dialogView.findViewById<EditText>(R.id.newPasswordEditText)
        val confirmPasswordEditText = dialogView.findViewById<EditText>(R.id.confirmPasswordEditText)
        val submitButton = dialogView.findViewById<Button>(R.id.changePasswordSubmitButton)
        val cancelButton = dialogView.findViewById<Button>(R.id.changePasswordCancelButton)

        val dialog = AlertDialog.Builder(requireContext())
            .setView(dialogView)
            .create()

        dialog.setCancelable(false) // Prevent dismiss by back button
        dialog.setCanceledOnTouchOutside(false) // Prevent dismiss by outside touch
        // Get current username
        val currentUsername = getCurrentUsername()

        submitButton.setOnClickListener {
            val currentPassword = currentPasswordEditText.text.toString()
            val newPassword = newPasswordEditText.text.toString()
            val confirmPassword = confirmPasswordEditText.text.toString()

            when {
                currentPassword.isEmpty() -> {
                    Toast.makeText(requireContext(), "Please enter your current password", Toast.LENGTH_SHORT).show()
                }
                newPassword.isEmpty() -> {
                    Toast.makeText(requireContext(), "Please enter a new password", Toast.LENGTH_SHORT).show()
                }
                newPassword != confirmPassword -> {
                    Toast.makeText(requireContext(), "New passwords do not match", Toast.LENGTH_SHORT).show()
                }
                else -> {
                    // Verify current password and update to new password
                    verifyAndUpdatePassword(currentUsername, currentPassword, newPassword, dialog)
                }
            }
        }

        cancelButton.setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun verifyAndUpdatePassword(username: String, currentPassword: String, newPassword: String, dialog: AlertDialog) {
        // Check if current password is correct
        val cursor = databaseHelper.getUser(username, currentPassword)

        if (cursor != null && cursor.moveToFirst()) {
            // Current password is correct, update to new password
            val success = databaseHelper.updatePassword(username, newPassword)
            cursor.close()

            if (success) {
                Toast.makeText(requireContext(), "Password updated successfully", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                Toast.makeText(requireContext(), "Failed to update password", Toast.LENGTH_SHORT).show()
            }
        } else {
            // Current password is incorrect
            Toast.makeText(requireContext(), "Current password is incorrect", Toast.LENGTH_SHORT).show()
            cursor?.close()
        }
    }

    private fun showLogoutConfirmationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Yes") { _, _ ->
                logout()
            }
            .setNegativeButton("No") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun activateScreensaver() {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_DEFAULT)
            setClassName("com.android.systemui", "com.android.systemui.Somnambulator")
        }
        startActivity(intent)
    }

    private fun getCurrentUsername(): String {
        val activity = activity as? UserActivity
        return activity?.getCurrentUsername() ?: ""
    }

    private fun logout() {
        /*val activity = activity as? UserActivity
        if (activity != null) {
            // Use the activity's logout method if available
            activity.logout()
        } else {
            // Fallback logout implementation
            val intent = Intent(requireActivity(), LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
            requireActivity().startActivity(intent)
            requireActivity().finish()
        }*/
//        activityCallback?.logout()
    }
    @RequiresApi(Build.VERSION_CODES.Q)
    fun exportDatabaseWithScopedStorage(context: Context) {
        try {
            val currentDB = context.getDatabasePath("Users.db")

            val values = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "backup_database.db")
                put(MediaStore.MediaColumns.MIME_TYPE, "application/octet-stream")
                put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }

            val resolver = context.contentResolver
            val uri: Uri? = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)

            uri?.let {
                resolver.openOutputStream(it)?.use { outputStream ->
                    FileInputStream(currentDB).use { inputStream ->
                        val buffer = ByteArray(1024)
                        var length: Int
                        while (inputStream.read(buffer).also { length = it } > 0) {
                            outputStream.write(buffer, 0, length)
                        }
                    }
                }
                Toast.makeText(context, "Database exported successfully!", Toast.LENGTH_SHORT).show()
            } ?: run {
                Toast.makeText(context, "Failed to create file in Downloads", Toast.LENGTH_LONG).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun showTableSelectionDialog() {
        val tables = arrayOf(
            DatabaseHelper.TABLE_NAME,
            DatabaseHelper.LOGIN_LOG_TABLE,
            DatabaseHelper.TEST_TABLE,
            DatabaseHelper.ENTRY_TABLE,
            DatabaseHelper.SAMPLE_LOG_TABLE,
            DatabaseHelper.SAMPLE_TABLE
        )

        AlertDialog.Builder(requireContext())
            .setTitle("Select a table to export")
            .setItems(tables) { _, which ->
                selectedTable = tables[which]
                createCSVFile()
            }
            .show()
    }

    private fun createCSVFile() {
        val intent = Intent(Intent.ACTION_CREATE_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "text/csv"
            putExtra(Intent.EXTRA_TITLE, "$selectedTable.csv")
        }
        startActivityForResult(intent, CREATE_FILE_REQUEST_CODE)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == CREATE_FILE_REQUEST_CODE && resultCode == RESULT_OK) {
            data?.data?.let { uri ->
                exportTableToCSV(uri)
            }
        }
    }

    private fun exportTableToCSV(uri: Uri) {
        try {
            val outputStream = requireContext().contentResolver.openOutputStream(uri)
            val writer = BufferedWriter(OutputStreamWriter(outputStream))

            val cursor = databaseHelper.getAllDataFromTable(selectedTable ?: return)

            if (cursor != null && cursor.moveToFirst()) {
                // Write column headers
                for (i in 0 until cursor.columnCount) {
                    writer.write(cursor.getColumnName(i))
                    if (i < cursor.columnCount - 1) writer.write(",")
                }
                writer.newLine()

                // Write data rows
                do {
                    for (i in 0 until cursor.columnCount) {
                        val value = cursor.getString(i) ?: ""
                        writer.write(value)
                        if (i < cursor.columnCount - 1) writer.write(",")
                    }
                    writer.newLine()
                } while (cursor.moveToNext())

                cursor.close()
                writer.flush()
                writer.close()

                Toast.makeText(requireContext(), "Exported successfully!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(requireContext(), "No data found in table", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(requireContext(), "Error exporting: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        @JvmStatic
        fun newInstance(param1: String, param2: String) =
            UserSettingsFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PARAM1, param1)
                    putString(ARG_PARAM2, param2)
                }
            }
    }
}