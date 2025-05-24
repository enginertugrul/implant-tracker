package com.avalansheee.patient_reminder_logger;

public class Alert {

    private final AlertType alertType;
    private final String alertHeadline;
    private final String alertHeader;
    private final String alertContent;


    Alert(AlertType alertType, String alertHeadline, String alertHeader, String alertContent) {
        this.alertType = alertType;
        this.alertHeadline = alertHeadline;
        this.alertHeader = alertHeader;
        this.alertContent = alertContent;
    }



    public String getAlertHeadline() {
        return alertHeadline;
    }

    public String getAlertHeader() {
        return alertHeader;
    }

    public String getAlertContent() {
        return alertContent;
    }

    public AlertType getAlertType() {
        return alertType;
    }
}

