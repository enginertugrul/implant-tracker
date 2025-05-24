package com.avalansheee.patient_reminder_logger;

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
            return fxmlFile; }
        public String getSoundFile() {
            return soundFile;
        }

    }
    


