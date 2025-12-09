package com.example.secondarydisplay.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedViewModel (application: Application) : AndroidViewModel(application){//: ViewModel()
    val uartData: MutableLiveData<Map<String, String>> = MutableLiveData()
    val _uartData: MutableLiveData<Map<String, String>> = MutableLiveData()

    fun updateData(data: Map<String, String>) {
        uartData.postValue(data)
    }
    fun updateUartData(data: Map<String, String>) {
        _uartData.value = data
    }

}
