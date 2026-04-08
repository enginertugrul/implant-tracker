package com.avalansheee.patient_reminder_logger;

import lombok.Getter;

@Getter
public enum ViewFile {

    INSERTION_PAGE("/com/avalansheee/patient_reminder_logger/view/interactive/Insertion.fxml"),
    HISTORY_PAGE("/com/avalansheee/patient_reminder_logger/view/interactive/History.fxml"),
    HOME_PAGE("/com/avalansheee/patient_reminder_logger/view/interactive/Home.fxml"),
    LOGIN_PAGE("/com/avalansheee/patient_reminder_logger/view/interactive/Login.fxml"),
    ALTERATION_PAGE("/com/avalansheee/patient_reminder_logger/view/interactive/Alteration.fxml"),
    ADMIN_PANEL_PAGE("/com/avalansheee/patient_reminder_logger/view/interactive/AdminPanel.fxml");

    private final String fileName;

    ViewFile(String fileName) {
        this.fileName = fileName;
    }




}
