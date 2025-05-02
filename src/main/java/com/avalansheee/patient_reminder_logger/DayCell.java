package com.avalansheee.patient_reminder_logger;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;


public class DayCell {
    private final StringProperty dayText;




    public DayCell(String dayText) {
        this.dayText = new SimpleStringProperty(dayText);
    }

    public StringProperty dayTextProperty() {
        return dayText;
    }

    public String getDayText() {
        return dayText.get();
    }



}

