package com.enginertugrul.implant_tracker.ui.alert;

import lombok.Getter;

@Getter
public enum AlertType {


        APPROVED("ApprovedAlert.fxml", "sound/approved-alert.mp3"),
        CONFIRMATION("ConfirmationAlert.fxml", "sound/confirmation-alert.mp3"),
        ERROR("ErrorAlert.fxml", "sound/error-alert.mp3"),
        WARNING("WarningAlert.fxml", "sound/warning-alert.mp3"),
        AUTHENTICATION("AuthenticationAlert.fxml", "sound/authentication-alert.mp3");

        private final String fxmlFile;
        private final String soundFile;


        AlertType(String fxmlFile, String soundFile) {
            this.fxmlFile = fxmlFile;
            this.soundFile = soundFile;
        }

    }
    


