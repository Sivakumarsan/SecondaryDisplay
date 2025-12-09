package com.example.secondarydisplay.view

object DataStore {
    private var rpm1: Int = 0
    private var rpm2: Int = 0
    private var shutterState: Int = 0
    private var mfc: Float = 0.0f

    fun updateData(rpm1: Int, rpm2: Int, shutterState: Int, mfc: Float) {
        this.rpm1 = rpm1
        this.rpm2 = rpm2
        this.shutterState = shutterState
        this.mfc = mfc
    }

    fun getRpm1(): Int = rpm1
    fun getRpm2(): Int = rpm2
    fun getShutterState(): Int = shutterState
    fun getMfc(): Float = mfc
}

