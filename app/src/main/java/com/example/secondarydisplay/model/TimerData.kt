package com.example.secondarydisplay.model

data class TimerData(
    val hours: Int = 0,
    val minutes: Int = 0,
    val seconds: Int = 0
) {
    fun toMilliseconds(): Long {
        return (hours * 3600L + minutes * 60L + seconds) * 1000L
    }

    companion object {
        fun fromMilliseconds(milliseconds: Long): TimerData {
            val totalSeconds = (milliseconds / 1000).toInt()
            val hours = totalSeconds / 3600
            val minutes = (totalSeconds % 3600) / 60
            val seconds = totalSeconds % 60
            return TimerData(hours, minutes, seconds)
        }
    }
}
