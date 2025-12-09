package com.example.alphasoft.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class TimerViewModel(application: Application) : AndroidViewModel(application) {

    private val _remainingTime = MutableLiveData<Long?>()
    val remainingTime: LiveData<Long?> get() = _remainingTime

    val _isRunning = MutableLiveData<Boolean>()
    val isRunning: LiveData<Boolean> get() = _isRunning

    private val _isComplete = MutableLiveData<Boolean>()
    val isComplete: LiveData<Boolean> get() = _isComplete

    private var timerJob: Job? = null
    private var totalTimeInMillis: Long = 0L

    init {
        _isRunning.value = false
        _remainingTime.value = null
        _isComplete.value = false
    }

    fun startTimer(timeInMillis: Long) {
        totalTimeInMillis = timeInMillis
        _isRunning.value = true
        _remainingTime.value = timeInMillis
        _isComplete.value = false

        timerJob?.cancel()
        timerJob = viewModelScope.launch(Dispatchers.IO) {
            var millisRemaining = timeInMillis
            while (millisRemaining > 0 && _isRunning.value == true) {
                delay(1000)
                millisRemaining -= 1000
                launch(Dispatchers.Main) {
                    _remainingTime.value = millisRemaining
                }
                /*Log.d("TimerViewModel", "_isComplete = ${_isComplete.value}")
                Log.d("TimerViewModel", "isComplete = ${isComplete.value}")
                Log.d("TimerViewModel", "_isRun = ${_isRunning.value}")
                Log.d("TimerViewModel", "isRun = ${isRunning.value}")
                Log.d("TimerViewModel", "isComplete = ${isComplete.value}")*/
            }

            // Countdown has finished
            launch(Dispatchers.Main) {
                millisRemaining = 0
                _remainingTime.value = millisRemaining // Update the UI to show "00:00:00"
                _isRunning.value = false // Ensure the state reflects that the timer is no longer running
                _isComplete.value = true // Mark timer as complete
                /*Log.d("TimerViewModel", "_isComplete = ${_isComplete.value}")
                Log.d("TimerViewModel", "_isRun = ${_isRunning.value}")*/
                Log.d("TimerViewModel", "isRun = ${isRunning.value}")
                Log.d("TimerViewModel", "isComplete = ${isComplete.value}")
            }
        }
    }
    fun isTimerCompleted(): Boolean {
        return _isComplete.value == true
        Log.d("TimerViewModel", "timerCompleted = ${isComplete.value}")
    }

    fun stopTimer() {
        _isRunning.value = false
        timerJob?.cancel()
    }
    fun setTimerRunning(running: Boolean) {
        _isRunning.value = running
    }


    fun getTotalTimeInMillis(): Long = totalTimeInMillis

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
