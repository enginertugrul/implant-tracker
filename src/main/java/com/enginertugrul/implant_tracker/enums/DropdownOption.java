package com.enginertugrul.implant_tracker.enums;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import lombok.Getter;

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
