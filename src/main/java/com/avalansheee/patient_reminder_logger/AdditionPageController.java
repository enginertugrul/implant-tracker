package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

public class AdditionPageController {

    @FXML MFXButton goBackButton;
    @FXML MFXButton addButton;
    @FXML MFXButton configureDoctorsButton;
    @FXML MFXButton configureBrandsButton;

    @FXML TextField patientNameField;
    @FXML TextField apptDescriptionField;
    @FXML DatePicker recordDatePicker;
    @FXML TextField phoneNumberField;
    @FXML Label phoneWarnLabel;
    @FXML TextField tcNumberField;
    @FXML Label tcWarnLabel;
    @FXML TextField patientBirthDateField;
    @FXML MFXComboBox<String> doctorChoiceBox;
    @FXML TextField daysAfterField;
    @FXML MFXComboBox<String> implantBrandChoiceBox;
    @FXML CheckBox statusCheckBox;

    @FXML Label currSchDate;
    @FXML Label updtSchDate;
    @FXML Label shdwLabel;

    @FXML private MFXButton minimizeButton;

    @FXML private MFXButton maximizeButton;

    @FXML private MFXButton closeButton;

    @FXML MFXButton toTaskBar;

    @FXML private AnchorPane headerBar;
    private double xOffset = 0;
    private double yOffset = 0;

    private final ObservableList<String> doctorOptions = FXCollections.observableArrayList("Doctor1", "Doctor2");
    private final String doctorsFilePath = "src/main/resources/doctors.txt";

    private final ObservableList<String> brandOptions = FXCollections.observableArrayList("Brand1");
    private final String brandsFilePath = "src/main/resources/implantBrands.txt";

    private static LocalDate tempDate;



    @FXML
    private void initialize() {



        headerInit();

        addTextFieldListeners(patientNameField);
        addTextFieldListeners(apptDescriptionField);
        addTextFieldListeners(phoneNumberField);
        addTextFieldListeners(tcNumberField);
        addTextFieldListeners(patientBirthDateField);
        addCBoxListeners(doctorChoiceBox);
        addCBoxListeners(implantBrandChoiceBox);
        addTextFieldListeners(recordDatePicker.getEditor());




        updateCheckBoxStyle();


        statusCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            updateCheckBoxStyle();
        });


        loadDoctorOptions();
        doctorChoiceBox.setItems(doctorOptions);
        if (!doctorOptions.isEmpty()) {
            doctorChoiceBox.setValue(doctorOptions.get(0));
        }

        loadBrandOptions();
        implantBrandChoiceBox.setItems(brandOptions);
        if (!brandOptions.isEmpty()) {
            implantBrandChoiceBox.setValue(brandOptions.get(0));
        }




        phoneNumberField.setTextFormatter(new javafx.scene.control.TextFormatter<>(c -> {
            String newText = c.getControlNewText();
            if (newText.matches("\\d{0,10}")) {
                return c;
            } else {
                return null;
            }
        }));

        tcNumberField.setTextFormatter(new javafx.scene.control.TextFormatter<>(c -> {
            String newText = c.getControlNewText();
            if (newText.matches("\\d{0,11}")) {
                return c;
            } else {
                return null;
            }
        }));

        daysAfterField.setTextFormatter(new javafx.scene.control.TextFormatter<>(c -> {
            String newText = c.getControlNewText();
            if (newText.matches("\\d{0,3}")) {
                return c;
            } else {
                return null;
            }
        }));

        daysAfterField.setText("105");

        daysAfterField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateSchLabel();
        });

        daysAfterField.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case ENTER:
                    submitNewDate();
                    currSchDate.setText(tempDate.format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                    currSchDate.setStyle("-fx-text-fill: green; -fx-font-size:15px;");
                    daysAfterField.setStyle("-fx-effect: dropshadow(three-pass-box, green, 10, 0, 0, 0);");
                    break;
                default:
                    updateSchLabel();
                    daysAfterField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
                    break;
            }
        });


        recordDatePicker.setValue(LocalDate.now());
        shdwLabel.setOpacity(0.5);
        updtSchDate.setVisible(false);
        tcWarnLabel.setVisible(true);
        phoneWarnLabel.setVisible(true);
        clearFields();


    }





    @FXML
    public void handleConfigureDoctors(ActionEvent event) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Doktor Yapılandır");

        VBox dialogContent = new VBox(10);
        dialogContent.setPrefWidth(300);

        TextField newDoctorField = new TextField();
        newDoctorField.setPromptText("Doktor Adı Giriniz ...");

        ListView<String> doctorListView = new ListView<>(doctorOptions);
        doctorListView.setPrefHeight(150);

        Button addDoctorButton = new Button("Doktor Ekle");
        addDoctorButton.setOnAction(e -> {
            String newDoctor = newDoctorField.getText().trim();
            if (!newDoctor.isEmpty() && !doctorOptions.contains(newDoctor)) {
                doctorOptions.add(newDoctor);
                saveDoctorOptions();
                newDoctorField.clear();
            } else {
                AlarmManager.showError("Eklemede Hata", "Eksik Bilgi", "Lütfen boş alan bırakmayınız ...", "errorAlert.mp3");
            }
        });

        Button removeDoctorButton = new Button("Seçili Doktoru Kaldır");
        removeDoctorButton.setOnAction(e -> {
            String selectedDoctor = doctorListView.getSelectionModel().getSelectedItem();
            if (selectedDoctor != null) {
                doctorOptions.remove(selectedDoctor);
                saveDoctorOptions();
            }
        });

        dialogContent.getChildren().addAll(newDoctorField, addDoctorButton, doctorListView, removeDoctorButton);

        dialog.getDialogPane().setContent(dialogContent);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }

    @FXML
    public void handleConfigureBrands(ActionEvent event) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Markaları Yapılandır");

        VBox dialogContent = new VBox(10);
        dialogContent.setPrefWidth(300);

        TextField newBrandField = new TextField();
        newBrandField.setPromptText("Marka adı giriniz ...");

        ListView<String> brandListView = new ListView<>(brandOptions);
        brandListView.setPrefHeight(150);

        Button addBrandButton = new Button("Marka Ekle");
        addBrandButton.setOnAction(e -> {
            String newBrand = newBrandField.getText().trim();
            if (!newBrand.isEmpty() && !brandOptions.contains(newBrand)) {
                brandOptions.add(newBrand);
                saveBrandOptions();
                newBrandField.clear();
            } else {
                AlarmManager.showError("Eklemede Hata", "Eksik Bilgi", "Lütfen boş alan bırakmayınız ...", "errorAlert.mp3");
            }
        });

        Button removeBrandButton = new Button("Seçili Markayı Kaldır");
        removeBrandButton.setOnAction(e -> {
            String selectedBrand = brandListView.getSelectionModel().getSelectedItem();
            if (selectedBrand != null) {
                brandOptions.remove(selectedBrand);
                saveBrandOptions();
            }
        });

        dialogContent.getChildren().addAll(newBrandField, addBrandButton, brandListView, removeBrandButton);

        dialog.getDialogPane().setContent(dialogContent);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }



    @FXML
    public void handleAddition(ActionEvent event) {

        LocalDate recordDate = recordDatePicker.getValue();
        String patientName = patientNameField.getText();
        String apptDescription = apptDescriptionField.getText();
        String patientBirthDate = patientBirthDateField.getText();

        String phoneNumberString = phoneNumberField.getText();
        String tcNumberString = tcNumberField.getText();

        long phoneNumber = 0;
        long tcNumber = 0;
        try{
            tcNumber = Long.parseLong(tcNumberString);
            phoneNumber = Long.parseLong(phoneNumberString);
        }catch(Exception e){e.printStackTrace();}


        String doctorName = doctorChoiceBox.getValue();
        String implantBrand = implantBrandChoiceBox.getValue();

        boolean statusCheck = statusCheckBox.isSelected();

        LocalDate scheduledDate = tempDate;


        Appointment newAppointment = new Appointment(recordDate, patientName, apptDescription ,patientBirthDate, phoneNumber, tcNumber, doctorName, implantBrand, statusCheck, scheduledDate);

        if (!isValidEntry(patientName,apptDescription,recordDate,patientBirthDate,doctorName,implantBrand)) {

            AlarmManager.showError("Eklemede Hata", "Eksik Bilgi", "Lütfen tüm alanları doldurunuz.", "errorAlert.mp3");
            return;
        }
        if (DatabaseConnector.isLoggedThatDay(newAppointment)) {

            AlarmManager.showError("Eklemede Hata", "Aynı Randevu", "Bu hastaya aynı gün randevu verilmiş. Lütfen başka bir tarih seçiniz.", "errorAlert.mp3");
            return;
        }



        if (!((phoneNumberString != null) && (phoneNumberString.matches("\\d{10}"))) ) {
            AlarmManager.showError("Eklemede Hata", "Eksik Bilgi", "Lütfen telefon numarasını 10 haneli giriniz", "errorAlert.mp3");
            return;
        }
        if (!((tcNumberString != null) && (tcNumberString.matches("\\d{11}"))) ) {
            AlarmManager.showError("Eklemede Hata", "Eksik Bilgi", "Lütfen TC kimlik numarasını 11 haneli giriniz", "errorAlert.mp3");
            return;
        }



        DatabaseConnector.addAppointment(newAppointment);

        AlarmManager.showApproved("Ekleme Başarılı", "Yeni Randevu Eklendi", newAppointment.getPatientNameSurname() + " isimli hastanın randevusu başarıyla eklendi.", "approvedAlert.mp3");

        if (newAppointment.getStatusCheck()){
            DatabaseConnector.switchTables(newAppointment);
            AlarmManager.showApproved("Tablo Değişimi", "Başarılı", "Yeni randevu başarıyla biten randevular tablosuna eklendi.", "approvedAlert.mp3");
        }


        clearFields();



    }






    public static boolean isValidEntry(String patientName, String apptDescription, LocalDate recordDate , String patientBirthDate, String doctorName,
                                       String implantBrand) {

        return !patientName.isEmpty() && !apptDescription.isEmpty() && recordDate != null && !patientBirthDate.isEmpty() && !doctorName.isEmpty() && !implantBrand.isEmpty() ;
    }








    private void manageDoctorOptions(boolean save) {
        try {
            String filePath = getExternalFilePath(doctorsFilePath);
            Files.createDirectories(Paths.get(filePath).getParent());

            if (save) {
                Files.write(Paths.get(filePath), doctorOptions);
            } else {
                List<String> lines;
                if (Files.exists(Paths.get(filePath))) {
                    lines = Files.readAllLines(Paths.get(filePath));
                } else {
                    try (InputStream inputStream = getClass().getResourceAsStream("/doctors.txt");
                         BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                        lines = reader.lines().collect(Collectors.toList());
                    }
                }
                doctorOptions.setAll(lines);
            }
        } catch (IOException e) {
            e.printStackTrace();
            AlarmManager.showError("Hata", save ? "Doktor Eklenemedi" : "", save ? "Doktor eklenirken hata oluştu." : "Doktor seçenekleri yüklenirken hata oluştu.", "errorAlert.mp3");
        }
    }

    private void saveDoctorOptions() {
        manageDoctorOptions(true);
    }

    private void loadDoctorOptions() {
        manageDoctorOptions(false);
    }



    private void manageBrandOptions(boolean save) {
        try {
            String filePath = getExternalFilePath(brandsFilePath);
            Files.createDirectories(Paths.get(filePath).getParent());

            if (save) {
                Files.write(Paths.get(filePath), brandOptions);
            } else {
                List<String> lines;
                if (Files.exists(Paths.get(filePath))) {
                    lines = Files.readAllLines(Paths.get(filePath));
                } else {
                    try (InputStream inputStream = getClass().getResourceAsStream("/implantBrands.txt");
                         BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                        lines = reader.lines().collect(Collectors.toList());
                    }
                }
                brandOptions.setAll(lines);
            }
        } catch (IOException e) {
            e.printStackTrace();
            AlarmManager.showError("Hata", save ? "Marka Eklenemedi" : "", save ? "Marka eklenirken hata oluştu." : "Marka seçenekleri yüklenirken hata oluştu.", "errorAlert.mp3");
        }
    }

    private void saveBrandOptions() {
        manageBrandOptions(true);
    }

    private void loadBrandOptions() {
        manageBrandOptions(false);
    }


    private String getExternalFilePath(String relativePath) {
        return Paths.get(System.getProperty("user.home"), "prl_app", relativePath).toString();
    }


    private void updateCheckBoxStyle() {
        if (statusCheckBox.isSelected()) {
            statusCheckBox.setText("Verildi.");
            statusCheckBox.setStyle("-fx-text-fill: green; -fx-mark-color: green;");
        } else {
            statusCheckBox.setText("Verilmedi.");
            statusCheckBox.setStyle("-fx-text-fill: red; -fx-mark-color: red;");
        }
    }


    private void updateSchLabel() {
        String newDays = daysAfterField.getText();

        if (newDays.matches("\\d+") && !newDays.equals("0")) {
            int newDaysInt = Integer.parseInt(newDays);
            LocalDate newDate = recordDatePicker.getValue().plusDays(newDaysInt);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            updtSchDate.setText(newDate.format(formatter));
            updtSchDate.setVisible(true);
            updtSchDate.setStyle("-fx-text-fill: red;");
            shdwLabel.setOpacity(1);
        } else {
            updtSchDate.setVisible(false);
            shdwLabel.setOpacity(0.5);
        }
    }


    private void submitNewDate() {
        String newDays = daysAfterField.getText();

        if (recordDatePicker.getValue() == null) {
            updtSchDate.setText("Tarih Seçilmedi");
            updtSchDate.setStyle("-fx-text-fill: black;");
            updtSchDate.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
        }
        if (newDays.matches("\\d+") && !newDays.equals("0")) {
            int newDaysInt = Integer.parseInt(newDays);
            LocalDate newDate = recordDatePicker.getValue().plusDays(newDaysInt);
            tempDate = newDate;
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            updtSchDate.setText(newDate.format(formatter));
            updtSchDate.setVisible(true);
            updtSchDate.setStyle("-fx-text-fill: green;");
            shdwLabel.setOpacity(1);
        }
    }


    private void headerInit() {
        toTaskBar.setOnAction(event -> {
            Stage stage = (Stage) toTaskBar.getScene().getWindow();
            stage.setIconified(true);
        });

        maximizeButton.setOnAction(event -> {
            Stage stage = (Stage) maximizeButton.getScene().getWindow();

            if (!stage.isMaximized()) {
                stage.setMaximized(true);
                minimizeButton.setVisible(true);
                maximizeButton.setVisible(false);

            }
        });


        minimizeButton.setOnAction(event -> {
            Stage stage = (Stage) minimizeButton.getScene().getWindow();
            stage.setMaximized(false);
            minimizeButton.setVisible(false);
            maximizeButton.setVisible(true);
        });

        closeButton.setOnAction(event -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });

        headerBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        headerBar.setOnMouseDragged(event -> {
            Stage stage = (Stage) ((AnchorPane) event.getSource()).getScene().getWindow();
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });
    }


    private void addTextFieldListeners(TextField textField) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");

            } else if (textField == phoneNumberField && !newValue.matches("\\d{10}")) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
                phoneWarnLabel.setVisible(true);
            } else if (textField == tcNumberField && !newValue.matches("\\d{11}")) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
                tcWarnLabel.setVisible(true);
            } else {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, green, 10, 0, 0, 0);");

                if (textField == phoneNumberField && newValue.matches("\\d{10}")) {
                    phoneWarnLabel.setVisible(false);
                } else if (textField == tcNumberField && newValue.matches("\\d{11}")) {
                    tcWarnLabel.setVisible(false);
                }
            }
        });
    }

    private void addCBoxListeners(MFXComboBox<String> cBox) {
        cBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null) {
                cBox.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);-fx-focus-color: transparent;");
            } else {
                cBox.setStyle("-fx-effect: dropshadow(three-pass-box, green, 10, 0, 0, 0);-fx-focus-color: transparent;");
            }
        });
    }




    public void clearFields() {
        patientNameField.clear();
        apptDescriptionField.clear();
        recordDatePicker.setValue(LocalDate.now());
        phoneNumberField.clear();
        tcNumberField.clear();
        patientBirthDateField.clear();
        doctorChoiceBox.setValue(null);
        daysAfterField.setText("105");
        implantBrandChoiceBox.setValue(null);
        statusCheckBox.setSelected(false);
    }





    @FXML
    private void handleGoBack(ActionEvent event) {

        Stage popupStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        popupStage.close();

    }






}

