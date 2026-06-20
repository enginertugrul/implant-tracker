package com.enginertugrul.implant_tracker.ui.util;

import com.enginertugrul.implant_tracker.ui.alert.Alert;
import com.enginertugrul.implant_tracker.enums.DropdownOption;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.function.Consumer;



/**
 * <p>Utility methods for loading, saving, and configuring
 * {@link com.enginertugrul.implant_tracker.enums.DropdownOption} values from external text files and classpath resources.
 *
 * <p> File-backed options are stored under {@code ${user.home}/implant-takibi} using the per-option relative path,
 * and missing files are initialized from the packaged resource when available.
 *
 * @implNote This utility creates directories and reads or writes plain text files via {@code java.nio.file.Files} to persist option values on demand.
 *
 * @see com.enginertugrul.implant_tracker.enums.DropdownOption
 */
public class DropdownOptionUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(DropdownOptionUtil.class);


    public static String getExternalFilePath(String relativePath) {
        return Paths.get(System.getProperty("user.home"), "implant-takibi", relativePath).toString();
    }


    public static void loadOptions(DropdownOption dropdownOption, Class<?> contextClass, Consumer<Alert> popUpAlert) {
        try {
            Path filePath = Paths.get(getExternalFilePath(dropdownOption.getRelativePath()));
            List<String> lines;
            if (Files.exists(filePath)) {
                lines = Files.readAllLines(filePath);
            } else {
                InputStream inputStream = contextClass.getResourceAsStream(dropdownOption.getRelativePath());
                if (inputStream != null) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                        lines = reader.lines().toList();
                    }
                } else {
                    // Resource not found, initialize with empty list
                    lines = List.of();
                }
                Files.createDirectories(filePath.getParent());
                Files.write(filePath, lines);
            }
            dropdownOption.getObs().setAll(lines);
        } catch (IOException ioe) {
            LOGGER.error("Failed to load {} related data" , dropdownOption.getTitle() , ioe);
            Alert alert = Alert.Templates.processFailed("Dosya Okuma","Gerekli veri dosyaları okunurken hata meydana geldi. " +
                    "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
            popUpAlert.accept(alert);
        }
    }

    public static void saveOptions(DropdownOption dropdownOption) {
        try {
            Path filePath = Paths.get(getExternalFilePath(dropdownOption.getRelativePath()));
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, dropdownOption.getObs());
        } catch (IOException ioe) {
            LOGGER.error("Failed to save {} related data" , dropdownOption.getTitle() , ioe);
            throw new RuntimeException();
        }
    }

    public static void handleConfigureOptions(DropdownOption dropdownOption, Consumer<Alert> popUpAlert, String cssFile) {

        ObservableList<String> options = dropdownOption.getObs();
        Dialog<Void> dialog = new Dialog<>();
        dialog.getDialogPane().getStylesheets().add(popUpAlert.getClass().getResource("/com/enginertugrul/implant_tracker/styles/interactive/" + cssFile).toExternalForm());
        dialog.setTitle(dropdownOption.getTitle()+" Konfigürasyonu");

        VBox dialogContent = new VBox(10);
        dialogContent.setPrefWidth(300);

        TextField newOptionField = new TextField();
        newOptionField.setPromptText(dropdownOption.getTitle() + " adı giriniz...");

        ListView<String> optionListView = new ListView<>(options);
        optionListView.setPrefHeight(150);

        Button addOptionButton = new Button("Ekle");
        addOptionButton.setOnAction(e -> {
            String newOption = newOptionField.getText().trim();
            if (!newOption.isEmpty() && !options.contains(newOption)) {
                options.add(newOption);

                try {
                    saveOptions(dropdownOption);
                } catch (Exception ex) {
                    Alert alert = Alert.Templates.processFailed("Dosya Okuma", "Gerekli veri dosyaları okunurken hata meydana geldi. " +
                            "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
                    popUpAlert.accept(alert);
                }

                newOptionField.clear();
            } else {
                Alert alert = Alert.Templates.processFailed(dropdownOption.getTitle() + " Ekleme", "Lütfen alanı boş bırakmadan tekrar deneyiniz.");
                popUpAlert.accept(alert);
            }
        });

        Button removeOptionButton = new Button("Seçili Olanı Kaldır");
        removeOptionButton.setOnAction(e -> {
            String selectedOption = optionListView.getSelectionModel().getSelectedItem();
            if (selectedOption != null) {
                options.remove(selectedOption);
                saveOptions(dropdownOption);
            } else {
                Alert alert = Alert.Templates.selectionError("silme", dropdownOption.getTitle());
                popUpAlert.accept(alert);
            }
        });

        dialogContent.getChildren().addAll(newOptionField, addOptionButton, optionListView, removeOptionButton);

        dialog.getDialogPane().setContent(dialogContent);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        Button closeButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.CLOSE);
        closeButton.setText("Kapat");
        dialog.showAndWait();
    }

}
