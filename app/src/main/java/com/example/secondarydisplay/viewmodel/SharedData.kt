package com.example.secondarydisplay.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class SharedData : ViewModel() {

    private val _sourceMotorData = MutableLiveData<String>()
    val sourceMotorData: LiveData<String> get() = _sourceMotorData

    private val _collimatorMotorData = MutableLiveData<String>()
    val collimatorMotorData: LiveData<String> get() = _collimatorMotorData

    private val _massFlowRateData = MutableLiveData<String>()
    val massFlowRateData: LiveData<String> get() = _massFlowRateData

    fun updateData(sourceMotorValue: String, collimatorMotorValue: String, massFlowRateValue: String) {
        _sourceMotorData.value = sourceMotorValue
        _collimatorMotorData.value = collimatorMotorValue
        _massFlowRateData.value = massFlowRateValue
    }
}
