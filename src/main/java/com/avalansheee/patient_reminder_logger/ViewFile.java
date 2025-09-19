package com.avalansheee.patient_reminder_logger;

import lombok.Getter;

@Getter
public enum ViewFile {

    INSERTION_PAGE("/com/avalansheee/patient_reminder_logger/view/Insertion.fxml"),
    HISTORY_PAGE("/com/avalansheee/patient_reminder_logger/view/History.fxml"),
    HOME_PAGE("/com/avalansheee/patient_reminder_logger/view/Home.fxml"),
    LOGIN_PAGE("/com/avalansheee/patient_reminder_logger/view/Login.fxml"),
    ALTERATION_PAGE("/com/avalansheee/patient_reminder_logger/view/Alteration.fxml"),
    ADMIN_PANEL_PAGE("/com/avalansheee/patient_reminder_logger/view/AdminPanel.fxml");

    private final String fileName;

    ViewFile(String fileName) {
        this.fileName = fileName;
    }




}
