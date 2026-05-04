package com.enginertugrul.implant_tracker.enums;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;


/**
 * Enumeration of dropdown option descriptors that bind a UI title, observable values, and a resource-backed storage path.
 *
 * <p>Each constant pairs a {@code title}, an {@code obs} list, and a {@code relativePath} consumed by configuration utilities.
 *
 * @see com.enginertugrul.implant_tracker.ui.util.DropdownOptionUtil
 */
@Getter
public enum DropdownOption {



    IMPLANT_BRANDS("Marka",
            FXCollections.observableArrayList("Brand 1"),
            "resources/implant-brands.txt"),


    DOCTOR_NAMES("Doktor",
            FXCollections.observableArrayList("Doctor 1"),
            "resources/doctors.txt");



    private final String title;
    private final ObservableList<String> obs;
    private final String relativePath;

    DropdownOption(String title , ObservableList<String> obs, String relativePath) {
        this.title = title;
        this.obs = obs;
        this.relativePath = relativePath;
    }

}
