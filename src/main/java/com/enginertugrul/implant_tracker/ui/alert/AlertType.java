package com.enginertugrul.implant_tracker.ui.alert;

import lombok.Getter;

/**
 * Enum constants mapping alert UI variants to their FXML and sound resources.
 * Each constant supplies an {@code fxmlFile} name under {@code /com/enginertugrul/implant_tracker/view/alert/} and
 * a {@code soundFile} path under {@code /sound/}
 *
 * @see com.enginertugrul.implant_tracker.ui.alert.Alert
 * @see com.enginertugrul.implant_tracker.controller.interactive.InteractiveController
 */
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
    


