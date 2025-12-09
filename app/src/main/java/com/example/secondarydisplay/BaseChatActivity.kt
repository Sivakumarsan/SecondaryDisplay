package com.example.secondarydisplay  // Use your actual package name

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.secondarydisplay.databinding.ActivityBaseChatBinding
import com.example.secondarydisplay.databinding.ActivityChatBinding

abstract class BaseChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

    protected abstract fun sendString(string: String)

    protected fun printLineToUI(line: String) {
        runOnUiThread {
            binding.contentText.text = binding.contentText.text.toString() + "\n" + line
        }
    }
}
