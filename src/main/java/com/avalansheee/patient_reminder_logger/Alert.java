package com.avalansheee.patient_reminder_logger;


public class Alert {


    public enum AlertType {

        APPROVED("ApprovedAlert.fxml","approvedAlert.mp3"),
        CONFIRMATION("ConfirmationAlert.fxml","confirmationAlert.mp3"),
        ERROR("ErrorAlert.fxml","errorAlert.mp3"),
        WARNING("WarnAlert.fxml","warnAlert.mp3");

        private final String fxmlFile;
        private final String soundFile;

        AlertType(String fxmlFile, String soundFile) {
            this.fxmlFile = fxmlFile;
            this.soundFile = soundFile;
        }

        public String getFxmlFile() {
            return fxmlFile;
        }
        public String getSoundFile() {
            return soundFile;
        }

    }



    AlertType alertType;
    String alertHeadline;
    String alertHeader;
    String alertContent;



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

