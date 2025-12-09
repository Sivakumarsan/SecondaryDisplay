package com.example.secondarydisplay.model;

public class SavedData {
    private int id;
    private String name;
    private String rpm1Value;
    private String rpm2Value;
    private String modeState;
    private String timeValue;

    public SavedData(int id, String name, String rpm1Value, String rpm2Value, String modeState, String timeValue) {
        this.id = id;
        this.name = name;
        this.rpm1Value = rpm1Value;
        this.rpm2Value = rpm2Value;
        this.modeState = modeState;
        this.timeValue = timeValue;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getRpm1Value() {
        return rpm1Value;
    }

    public String getRpm2Value() {
        return rpm2Value;
    }

    public String getModeState() {
        return modeState;
    }

    public String getTimeValue() {
        return timeValue;
    }
}
