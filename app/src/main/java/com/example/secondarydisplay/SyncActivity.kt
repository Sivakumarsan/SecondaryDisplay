package com.example.secondarydisplay

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.util.Base64
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.secondarydisplay.databinding.ActivityLoginBinding
import com.example.secondarydisplay.databinding.ActivitySyncBinding
import org.json.JSONObject
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.File
import java.io.FileOutputStream
import java.io.FileReader
import java.io.FileWriter
import java.util.LinkedList

class SyncActivity : AppCompatActivity() {

    private var communicator: AccessoryCommunicator? = null
    private var currentFileOutputStream: FileOutputStream? = null
    private var currentFileName: String? = null
    private var usbInputBuffer = StringBuilder()
    private var currentFile: File? = null
    private var fileWriter: BufferedWriter? = null

    private var totalFilesExpected = 6 // 👈 Set the number of expected files here
    private var filesReceived = 0
    private var receivingFiles = false

    private var importCsvHandler: Handler? = null
    private var importRunnable: Runnable? = null

    private lateinit var binding: ActivitySyncBinding
    private lateinit var loginButton: Button
    private lateinit var syncButton: Button
    private lateinit var usernameText: EditText
    private lateinit var passwordText: EditText
    private lateinit var adminCheckBox: CheckBox

    // Buffer for chunks received before file is created
    private val pendingChunks = LinkedList<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivitySyncBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loginButton = binding.btnLogin
        syncButton = binding.syncData

        communicator = object : AccessoryCommunicator(this@SyncActivity) {
            override fun onReceive(payload: ByteArray, length: Int) {
                val message = String(payload, 0, length)
                Log.d("USB_RAW", "Received USB: $message") // <-- Add this line

                runOnUiThread {
                    handleUsbMessage(message)
//                    importAllCSVs()
                }
            }

            override fun onError(msg: String) {
                runOnUiThread {
                    Toast.makeText(this@SyncActivity, "Error: $msg", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onConnected() {
                runOnUiThread {
                    Toast.makeText(this@SyncActivity, "USB Connected", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onDisconnected() {
                runOnUiThread {
                    Toast.makeText(this@SyncActivity, "USB Disconnected", Toast.LENGTH_SHORT).show()
                }
            }
        }

        loginButton.setOnClickListener {
            switchToActivity(LoginActivity::class.java)
        }
        syncButton.setOnClickListener{
            /*            val username = usernameText.text.toString()
            val password = passwordText.text.toString()
            val isAdmin = adminCheckBox.isChecked

            sendLoginRequest(username, password, isAdmin)*/
//                importCSV()
//                importAllCSVs()
            val formattedData = byteArrayOf(1, 2, 0)
            communicator?.send(formattedData)
        }
    }

    private fun importAllCSVs() {
        val databaseHelper = DatabaseHelper(this)
        val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val exportDir = this.getExternalFilesDir(null) // ✅ Use internal app-specific directory

        if (exportDir != null) {
            if (!exportDir.exists()) {
                Toast.makeText(this, "Downloads folder not found", Toast.LENGTH_SHORT).show()
                return
            }
        }

        val csvFiles = exportDir?.listFiles { file -> file.extension.equals("csv", ignoreCase = true) }

        if (csvFiles.isNullOrEmpty()) {
            Toast.makeText(this, "No CSV files found", Toast.LENGTH_SHORT).show()
            return
        }

        for (file in csvFiles) {
            try {
                importCSVToDatabase(this, file, databaseHelper)
                Toast.makeText(this, "Imported: ${file.name}", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this, "Failed to import ${file.name}: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }
    fun Context.switchToActivity(targetActivity: Class<*>) {
        val intent = Intent(this, targetActivity)
        startActivity(intent)
    }

    private fun handleUsbMessage(message: String) {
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
                    Toast.makeText(this, "Receiving file: $fileName", Toast.LENGTH_SHORT).show()

                    receivingFiles = true // ✅ Start flag

                    // Flush any pending chunks that arrived before FILE_START
                    for (chunk in pendingChunks) {
                        writeChunkToFile(chunk)
                    }
                    pendingChunks.clear()
                }

                /*
                                fullLine.startsWith("FILE_END:") -> {
                                    val fileName = fullLine.removePrefix("FILE_END:").trim()
                                    if (currentFile != null && currentFile!!.name == fileName) {
                                        fileWriter?.close()
                                        fileWriter = null
                                        Toast.makeText(this, "File received: $fileName", Toast.LENGTH_SHORT).show()
                                        currentFile = null
                                        filesReceived++ // ✅ One file finished
                //
                //                        if (filesReceived == totalFilesExpected) {
                //                            receivingFiles = false
                //                            filesReceived = 0
                //
                //                            Handler(Looper.getMainLooper()).postDelayed({
                //                                importAllCSVs() // ✅ Trigger import once all expected files are received
                //                            }, 300)
                //                        }
                                    }
                                }
                */
                fullLine.startsWith("FILE_END:") -> {
                    val fileName = fullLine.removePrefix("FILE_END:").trim()
                    if (currentFile != null && currentFile!!.name == fileName) {
                        try {
                            fileWriter?.close()
                            fileWriter = null
                            Toast.makeText(this, "File received: $fileName", Toast.LENGTH_SHORT).show()

                            // ✅ Import the just-received CSV file into DB
                            val dbHelper = DatabaseHelper(this)
                            importCSVToDatabase(this, currentFile!!, dbHelper)
                            Log.d("USB_RECEIVE", "Imported to DB: $fileName")

                        } catch (e: Exception) {
                            Log.e("USB_RECEIVE", "Error during file close or import: ${e.message}", e)
                            Toast.makeText(this, "Error during file close or import: ${e.message}", Toast.LENGTH_SHORT).show()

                        } finally {
                            currentFile = null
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

    /*private fun writeChunkToFile(base64Chunk: String) {
        try {
            val decodedBytes = Base64.decode(base64Chunk, Base64.DEFAULT)
            val decodedString = String(decodedBytes, Charsets.UTF_8)
            fileWriter?.write(decodedString)
            fileWriter?.newLine() // if lines are separated
            fileWriter?.flush()
        } catch (e: Exception) {
            Log.e("USB_RECEIVE", "Error writing chunk to file", e)
        }
    }*/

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

    override fun onDestroy() {
        super.onDestroy()
        communicator?.closeAccessory()
        Log.d("USB Close","USB got closed")
    }

    /*fun importCSVToDatabase(context: Context, csvFile: File, databaseHelper: DatabaseHelper) {
        var reader: BufferedReader? = null
        val db = databaseHelper.writableDatabase

        try {
            reader = BufferedReader(FileReader(csvFile))
            db.beginTransaction()

            val tableName = csvFile.name.substringBeforeLast(".")
            val headers = reader.readLine()?.split(",")?.map { it.trim() } ?: throw Exception("CSV is empty")

            // Get actual table schema
            val cursor = db.rawQuery("PRAGMA table_info($tableName)", null)
            val dbColumns = mutableListOf<String>()
            while (cursor.moveToNext()) {
                dbColumns.add(cursor.getString(cursor.getColumnIndexOrThrow("name")))
            }
            cursor.close()

            Log.d("IMPORT_CSV", "CSV Headers: $headers")
            Log.d("IMPORT_CSV", "DB Columns: $dbColumns")

            if (!dbColumns.all { headers.contains(it) }) { //{(headers.size != dbColumns.size || !headers.containsAll(dbColumns))
                throw Exception("CSV header does not match DB schema.")
            }

            var line: String?
            *//*while (reader.readLine().also { line = it } != null) {
                val values = line?.split(",")?.map { it.trim() } ?: continue

                if (values.size != headers.size) {
                    Log.w("IMPORT_CSV", "Skipping row due to column mismatch: $line")
                    continue
                }

                try {
                    val contentValues = ContentValues()
                    for (i in headers.indices) {
                        contentValues.put(headers[i], values[i])
                    }

                    db.insertWithOnConflict(tableName, null, contentValues, SQLiteDatabase.CONFLICT_REPLACE)
                } catch (e: Exception) {
                    Log.e("IMPORT_CSV", "Error inserting row: $line | ${e.message}")
                }
            }*//*
            val currentRow = StringBuilder()
            while (reader.readLine().also { line = it } != null) {
                if (line.isNullOrBlank()) continue

                currentRow.append(line)
                val values = currentRow.toString().split(",").map { it.trim() }

                if (values.size < dbColumns.size) {
                    // Incomplete row; wait for next line
                    currentRow.append("\n")
                    continue
                }

                if (values.size > headers.size) {
                    Log.w("IMPORT_CSV", "Too many columns, skipping: ${currentRow.toString()}")
                    currentRow.clear()
                    continue
                }

                try {
                    val contentValues = ContentValues()
                    for (col in dbColumns) {
                        val index = headers.indexOf(col)
                        if (index >= 0 && index < values.size) {
                            contentValues.put(col, values[index])
                        }
                    }
                    db.insertWithOnConflict(tableName, null, contentValues, SQLiteDatabase.CONFLICT_REPLACE)
                } catch (e: Exception) {
                    Log.e("IMPORT_CSV", "Error inserting row: ${currentRow.toString()} | ${e.message}")
                }
                currentRow.clear()
            }

            db.setTransactionSuccessful()
            Toast.makeText(context, "CSV imported to $tableName", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Log.e("IMPORT_CSV", "Import failed: ${e.message}", e)
            Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            db.endTransaction()
            reader?.close()
        }
    }*/

    fun importCSVToDatabase(context: Context, csvFile: File, databaseHelper: DatabaseHelper) {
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
            Toast.makeText(context, "CSV imported to $tableName", Toast.LENGTH_SHORT).show()

        } catch (e: Exception) {
            Log.e("IMPORT_CSV", "Import failed: ${e.message}", e)
            Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
        } finally {
            db.endTransaction()
            reader?.close()
        }
    }

    private fun flushBufferedChunks() {
        Log.d("USB_RECEIVE", "Flushing ${pendingChunks.size} buffered chunks")
        while (pendingChunks.isNotEmpty()) {
            val chunk = pendingChunks.removeFirst()
            appendChunkToCurrentFile(chunk)
        }
    }

    private fun startNewFile(fileName: String) {
        try {
            val downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!downloadsDir.exists()) downloadsDir.mkdirs()

            val file = File(downloadsDir, fileName)
            currentFileOutputStream?.close()
            currentFileOutputStream = FileOutputStream(file)
            currentFileName = fileName
        } catch (e: Exception) {
            Log.e("USB_RECEIVE", "Failed to start file $fileName: ${e.message}")
            Toast.makeText(this, "Failed to start file $fileName", Toast.LENGTH_SHORT).show()
        }
    }

    private fun appendChunkToCurrentFile(base64Chunk: String) {
        try {
            val decodedBytes = Base64.decode(base64Chunk, Base64.NO_WRAP)
            currentFileOutputStream?.write(decodedBytes)
        } catch (e: Exception) {
            Log.e("USB_RECEIVE", "Failed to write chunk: ${e.message}")
        }
    }

    private fun finishCurrentFile() {
        try {
            currentFileOutputStream?.flush()
            currentFileOutputStream?.close()
            Log.d("USB_RECEIVE", "Finished receiving file: $currentFileName")
        } catch (e: Exception) {
            Log.e("USB_RECEIVE", "Failed to close file: ${e.message}")
        } finally {
            currentFileOutputStream = null
            currentFileName = null
        }
    }

    private fun sendLoginRequest(username: String, password: String, isAdmin: Boolean) {
        val loginJson = JSONObject().apply {
            put("username", username)
            put("password", password)
            put("isAdmin", isAdmin)
        }

        val jsonData = loginJson.toString().toByteArray()
        val formattedData = ByteArray(2 + jsonData.size).apply {
            this[0] = 1 // Activity ID: Login
            this[1] = 1 // Function ID: loginRequest
            System.arraycopy(jsonData, 0, this, 2, jsonData.size)
        }
        communicator?.send(formattedData)
    }
}
