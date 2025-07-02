package com.avalansheee.patient_reminder_logger;

public enum ViewFile {

    ADDITION_PAGE("/com/avalansheee/patient_reminder_logger/view/AppointmentCreation.fxml"),
    DONE_PAGE("/com/avalansheee/patient_reminder_logger/view/PassiveAppointment.fxml"),
    HOME_PAGE("/com/avalansheee/patient_reminder_logger/view/Home.fxml"),
    LOGIN_PAGE("/com/avalansheee/patient_reminder_logger/view/Login.fxml"),
    UPDATE_PAGE("/com/avalansheee/patient_reminder_logger/view/AppointmentEdit.fxml"),
    REGISTER_PAGE("/com/avalansheee/patient_reminder_logger/view/AdminPanel.fxml");

    private final String fileName;

    ViewFile(String fileName) {
        this.fileName = fileName;
    }

    public String getFileName() {
        return fileName;
    }

}
