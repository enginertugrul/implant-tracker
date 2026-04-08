package com.avalansheee.patient_reminder_logger.util;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.DataFile;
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


public class FileUtil {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileUtil.class);


    public static String getExternalFilePath(String relativePath) {
        return Paths.get(System.getProperty("user.home"), "implant-takibi", relativePath).toString();
    }


    public static void loadOptions(DataFile dataFile, Class<?> contextClass, Consumer<Alert> popUpAlert) {
        try {
            Path filePath = Paths.get(getExternalFilePath(dataFile.getRelativePath()));
            List<String> lines;
            if (Files.exists(filePath)) {
                lines = Files.readAllLines(filePath);
            } else {
                InputStream inputStream = contextClass.getResourceAsStream(dataFile.getRelativePath());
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
            dataFile.getObs().setAll(lines);
        } catch (IOException ioe) {
            LOGGER.error("Failed to load {} related data" , dataFile.getTitle() , ioe);
            Alert alert = Alert.Templates.processFailed("Dosya Okuma","Gerekli veri dosyaları okunurken hata meydana geldi. " +
                    "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
            popUpAlert.accept(alert);
        }
    }

    public static void saveOptions(DataFile dataFile) {
        try {
            Path filePath = Paths.get(getExternalFilePath(dataFile.getRelativePath()));
            Files.createDirectories(filePath.getParent());
            Files.write(filePath, dataFile.getObs());
        } catch (IOException ioe) {
            LOGGER.error("Failed to save {} related data" , dataFile.getTitle() , ioe);
            throw new RuntimeException();
        }
    }

    public static void handleConfigureOptions(DataFile dataFile, Consumer<Alert> popUpAlert, String cssFile) {

        ObservableList<String> options = dataFile.getObs();
        Dialog<Void> dialog = new Dialog<>();
        dialog.getDialogPane().getStylesheets().add(popUpAlert.getClass().getResource("/com/avalansheee/patient_reminder_logger/styles/interactive/" + cssFile).toExternalForm());
        dialog.setTitle(dataFile.getTitle()+" Konfigürasyonu");

        VBox dialogContent = new VBox(10);
        dialogContent.setPrefWidth(300);

        TextField newOptionField = new TextField();
        newOptionField.setPromptText(dataFile.getTitle() + " adı giriniz...");

        ListView<String> optionListView = new ListView<>(options);
        optionListView.setPrefHeight(150);

        Button addOptionButton = new Button("Ekle");
        addOptionButton.setOnAction(e -> {
            String newOption = newOptionField.getText().trim();
            if (!newOption.isEmpty() && !options.contains(newOption)) {
                options.add(newOption);

                try {
                    saveOptions(dataFile);
                } catch (Exception ex) {
                    Alert alert = Alert.Templates.processFailed("Dosya Okuma", "Gerekli veri dosyaları okunurken hata meydana geldi. " +
                            "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
                    popUpAlert.accept(alert);
                }

                newOptionField.clear();
            } else {
                Alert alert = Alert.Templates.processFailed(dataFile.getTitle() + " Ekleme", "Lütfen alanı boş bırakmadan tekrar deneyiniz.");
                popUpAlert.accept(alert);
            }
        });

        Button removeOptionButton = new Button("Seçili Olanı Kaldır");
        removeOptionButton.setOnAction(e -> {
            String selectedOption = optionListView.getSelectionModel().getSelectedItem();
            if (selectedOption != null) {
                options.remove(selectedOption);
                saveOptions(dataFile);
            } else {
                Alert alert = Alert.Templates.selectionError("silme", dataFile.getTitle());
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
