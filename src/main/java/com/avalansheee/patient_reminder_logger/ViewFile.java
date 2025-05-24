package com.avalansheee.patient_reminder_logger;

public enum ViewFile {

    ADDITION_PAGE("/com/avalansheee/patient_reminder_logger/view/AdditionPage.fxml"),
    DONE_PAGE("/com/avalansheee/patient_reminder_logger/view/DonePage.fxml"),
    HOME_PAGE("/com/avalansheee/patient_reminder_logger/view/HomePage.fxml"),
    LOGIN_PAGE("/com/avalansheee/patient_reminder_logger/view/LoginPage.fxml"),
    UPDATE_PAGE("/com/avalansheee/patient_reminder_logger/view/UpdatePage.fxml");


    private final String fileName;

    ViewFile(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }

}
