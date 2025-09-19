package com.avalansheee.patient_reminder_logger;

import lombok.Getter;

@Getter
public enum AlertType {


        APPROVED("ApprovedAlert.fxml", "approved-alert.mp3"),
        CONFIRMATION("ConfirmationAlert.fxml", "confirmation-alert.mp3"),
        ERROR("ErrorAlert.fxml", "error-alert.mp3"),
        WARNING("WarningAlert.fxml", "warning-alert.mp3"),
        AUTHENTICATION("AuthenticationAlert.fxml","authentication-alert.mp3");

        private final String fxmlFile;
        private final String soundFile;


        AlertType(String fxmlFile, String soundFile) {
            this.fxmlFile = fxmlFile;
            this.soundFile = soundFile;
        }

    }
    


