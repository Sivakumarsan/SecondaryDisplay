package com.example.secondarydisplay.view

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.secondarydisplay.DatabaseHelper
import com.example.secondarydisplay.databinding.FragmentUserdbBinding
import com.example.secondarydisplay.model.SampleLog

class UserdbFragment : Fragment() {
    private var _binding: FragmentUserdbBinding? = null
    private val binding get() = _binding!!

private lateinit var sampleLogAdapter: SampleLogAdapter
    private lateinit var sampleLogs: List<SampleLog>
    private lateinit var dbHelper: DatabaseHelper
    private var currentUsername: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Let the system generate the binding
        _binding = FragmentUserdbBinding.inflate(inflater, container, false)

        // Initialize RecyclerView
        binding.recyclerViewSampleLog.layoutManager = LinearLayoutManager(requireContext())

        // Initialize database helper
        dbHelper = DatabaseHelper(requireContext())

        // Get the current username from SharedPreferences
        val sharedPreferences = requireActivity().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        currentUsername = sharedPreferences.getString("USERNAME", "") ?: ""

        // Fetch sample logs from the database
        sampleLogs = getSampleLogsFromDatabase()

        // Set the adapter for RecyclerView
        sampleLogAdapter = SampleLogAdapter(sampleLogs)
        binding.recyclerViewSampleLog.adapter = sampleLogAdapter

        return binding.root
    }

    private fun getSampleLogsFromDatabase(): List<SampleLog> {
        val logs = mutableListOf<SampleLog>()

        // Query to get sample logs for the current user only
        val db = dbHelper.readableDatabase
        val query = "SELECT * FROM ${DatabaseHelper.SAMPLE_LOG_TABLE} " +
                "WHERE ${DatabaseHelper.SAMPLE_USERNAME} = ? " +
                "ORDER BY ${DatabaseHelper.SAMPLE_ID} DESC"

        val cursor = db.rawQuery(query, arrayOf(currentUsername))

        if (cursor.moveToFirst()) {
            do {
                val sampleId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_ID))
                val sampleName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_NAME))
                val iteration = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_ITERATION))
                val inTime = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_IN_TIME))
                val rpm1 = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_RPM1)) ?: "-"
                val rpm2 = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_RPM2)) ?: "-"
                val mfc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_MFC)) ?: "-"
                val mode = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_SHUTTER_MODE)) ?: "-"
                val opTime = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_OP_TIME)) ?: "-"
                val endTime = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.SAMPLE_END_TIME)) ?: "-"

                val sampleLog = SampleLog(
                    sampleId, sampleName, iteration, inTime,
                    rpm1, rpm2, mfc, mode, opTime, endTime
                )
                logs.add(sampleLog)

            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return logs
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null // Avoid memory leaks
    }

    companion object {
        @JvmStatic
        fun newInstance(): UserdbFragment {
            return UserdbFragment()
        }
    }
}