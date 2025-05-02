package com.avalansheee.patient_reminder_logger;


public class Alarm {

    String alarmTitle;
    String alarmHeader;
    String alarmContent;

    Alarm(String alarmTitle, String alarmHeader, String alarmContent) {
        this.alarmTitle = alarmTitle;
        this.alarmHeader = alarmHeader;
        this.alarmContent = alarmContent;
    }



    public String getAlarmTitle() {
        return alarmTitle;
    }

    public String getAlarmHeader() {
        return alarmHeader;
    }

    public String getAlarmContent() {
        return alarmContent;
    }
}

