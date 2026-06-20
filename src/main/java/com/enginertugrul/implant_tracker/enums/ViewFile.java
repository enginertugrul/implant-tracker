package com.enginertugrul.implant_tracker.enums;

import lombok.Getter;


/**
 * <p>Defines the FXML view descriptors used for scene navigation.
 * Each enum constant stores an absolute classpath resource path returned by {@link ViewFile#getFileName()}, which
 * is consumed by scene-loading code to resolve the corresponding FXML file.
 *
 * <p>Using an enum constrains navigation targets to a closed, compile-time-checked set of views instead of
 * relying on scattered string constants.
 *
 * @see com.enginertugrul.implant_tracker.controller.interactive.InteractiveController
 */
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
