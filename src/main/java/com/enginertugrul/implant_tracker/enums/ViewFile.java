package com.enginertugrul.implant_tracker.enums;

import lombok.Getter;

@Getter
public enum ViewFile {

    INSERTION_PAGE("/com/enginertugrul/implant_tracker/view/interactive/Insertion.fxml"),
    HISTORY_PAGE("/com/enginertugrul/implant_tracker/view/interactive/History.fxml"),
    HOME_PAGE("/com/enginertugrul/implant_tracker/view/interactive/Home.fxml"),
    LOGIN_PAGE("/com/enginertugrul/implant_tracker/view/interactive/Login.fxml"),
    ALTERATION_PAGE("/com/enginertugrul/implant_tracker/view/interactive/Alteration.fxml"),
    ADMIN_PANEL_PAGE("/com/enginertugrul/implant_tracker/view/interactive/AdminPanel.fxml");

    private final String fileName;

    ViewFile(String fileName) {
        this.fileName = fileName;
    }




}
