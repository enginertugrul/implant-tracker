package com.avalansheee.patient_reminder_logger;



import io.github.palexdev.materialfx.controls.MFXButton;

import io.github.palexdev.materialfx.controls.MFXComboBox;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.controlsfx.control.ToggleSwitch;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;


public class UpdatePageController {

    @FXML MFXButton goBackButton;
    @FXML MFXButton updateButton;

    @FXML TextField patientNameField;
    @FXML TextField apptDescriptionField;
    @FXML DatePicker recordDatePicker;
    @FXML TextField phoneNumberField;
    @FXML TextField tcNumberField;
    @FXML TextField patientBirthDateField;
    @FXML MFXComboBox<String> doctorChoiceBox;

    @FXML TextField updateDaysField;

    @FXML MFXComboBox<String> implantBrandChoiceBox;
    @FXML CheckBox statusCheckBox;

    @FXML ToggleSwitch signSwitch;
    @FXML Label signLabel;
    @FXML Label updtSchDate;
    @FXML Label shdwLabel;

    @FXML Label currSchDate;

    @FXML Label tcWarnLabel;
    @FXML Label phoneWarnLabel;

    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML MFXButton toTaskBar;

    @FXML private AnchorPane headerBar;
    private double xOffset = 0;
    private double yOffset = 0;


    private Appointment appointment;


    private final ObservableList<String> doctorOptions = FXCollections.observableArrayList("Doctor1", "Doctor2");
    private final String doctorsFilePath = "src/main/resources/doctors.txt";

    private final ObservableList<String> brandOptions = FXCollections.observableArrayList("Brand1");
    private final String brandsFilePath = "src/main/resources/implantBrands.txt";

    public int getId() {
        return id;
    }

    private int id;


    @FXML
    private void initialize() {


        headerInit();

        // Set initial styles and text
        updateCheckBoxStyle();

        statusCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> {
            updateCheckBoxStyle();
        });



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

        updateDaysField.setTextFormatter(new javafx.scene.control.TextFormatter<>(c -> {
            String newText = c.getControlNewText();
            if (newText.matches("\\d{0,3}")) {
                return c;
            } else {
                return null;
            }
        }));

        updateDaysField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateSchLabel();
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

        recordDatePicker.setEditable(false);
        recordDatePicker.setDisable(true);

        shdwLabel.setOpacity(0.5);
        updtSchDate.setVisible(true);

        tcWarnLabel.setVisible(false);
        phoneWarnLabel.setVisible(false);


        signSwitch.setSelected(true);
        updateSignSwitchText();
        signSwitch.selectedProperty().addListener((observable, oldValue, newValue) -> {
            updateSignSwitchText();
            updateSchLabel();
        });


        updateDaysField.setOnKeyPressed(event -> {
            switch (event.getCode()) {
                case ENTER:
                    submitNewDate();
                    currSchDate.setText(appointment.getScheduledDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));
                    currSchDate.setStyle("-fx-text-fill: green;");
                    break;
                default:
                    updateSchLabel();
                    break;
            }
        });



    }

    private void updateSignSwitchText() {


        if (signSwitch.isSelected()) {
            signLabel.setText("+");
            signLabel.setStyle("-fx-text-fill: green; -fx-font-size: 20;");
            signLabel.setAlignment(Pos.CENTER);
            updateDaysField.setStyle("-fx-effect: dropshadow(three-pass-box, mediumspringgreen, 10, 0, 0, 0);");


        } else {
            signLabel.setText("-");
            signLabel.setStyle("-fx-text-fill: red; -fx-font-size: 20;");
            signSwitch.setStyle("-fx-fill: red;");
            updateDaysField.setStyle("-fx-effect: dropshadow(three-pass-box, hotpink, 10, 0, 0, 0);");

        }

    }


    public void setApptID(Appointment appointment, int id) {
        this.appointment = appointment;
        this.id = id;


        recordDatePicker.setValue(appointment.getRecordDate());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        String formattedDate = appointment.getScheduledDate().format(formatter);
        currSchDate.setText(formattedDate);
        patientNameField.setText(appointment.getPatientNameSurname());
        apptDescriptionField.setText(appointment.getApptDescription());
        patientBirthDateField.setText(appointment.getPatientBirthDate());


        phoneNumberField.setText(appointment.getPhoneNumber().toString());
        tcNumberField.setText(appointment.getTcNumber().toString());
        updateDaysField.setText("0");


        doctorChoiceBox.setText(appointment.getDoctorName());
        implantBrandChoiceBox.setText(appointment.getImplantBrand());

        statusCheckBox.setSelected(appointment.getStatusCheck());

        addTextFieldListeners(patientNameField, appointment);
        addTextFieldListeners(tcNumberField, appointment);
        addTextFieldListeners(phoneNumberField, appointment);
        addTextFieldListeners(patientBirthDateField, appointment);
        addTextFieldListeners(apptDescriptionField, appointment);
        addCBoxListeners(doctorChoiceBox, appointment);
        addCBoxListeners(implantBrandChoiceBox, appointment);


    }





    @FXML
    private void onUpdateChanges(ActionEvent event) {

        int idValue = getId();


        LocalDate recordDate = appointment.getRecordDate();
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


        LocalDate newSchDate = appointment.getScheduledDate();


        String doctorName = doctorChoiceBox.getValue();
        String implantBrand = implantBrandChoiceBox.getValue();

        boolean statusCheck = statusCheckBox.isSelected();

        Appointment updatedAppointment = new Appointment(recordDate ,patientName, apptDescription ,patientBirthDate, phoneNumber, tcNumber, doctorName, implantBrand, statusCheck, newSchDate);



        if (!((phoneNumberString != null) && (phoneNumberString.matches("\\d{10}"))) ) {
            AlarmManager.showError("Güncellemede Hata", "Eksik Bilgi", "Lütfen telefon numarasını 10 haneli giriniz", "errorAlert.mp3");
            return;
        }
        if (!((tcNumberString != null) && (tcNumberString.matches("\\d{11}"))) ) {
            AlarmManager.showError("Güncellemede Hata", "Eksik Bilgi", "Lütfen TC numarasını 11 haneli giriniz", "errorAlert.mp3");
            return;
        }

        if (!isValidEntry(patientName,apptDescription,patientBirthDate,doctorName,implantBrand)) {

            AlarmManager.showError("Güncellemede Hata", "Eksik Bilgi", "Lütfen tüm alanları doldurunuz", "errorAlert.mp3");
            return;

        }

        if (statusCheckBox.isSelected() == false) {


            Boolean success = DatabaseConnector.updateAppointment(updatedAppointment, idValue);
            if (success) {
                AlarmManager.showApproved("Başarılı", "Güncelleme Başarılı", "Randevu başarıyla güncellendi", "approvedAlert.mp3");
            } else {
                AlarmManager.showError("Güncellemede Hata", "Hata", "Randevu güncellenirken hata oluştu", "errorAlert.mp3");
            }



        } else if (statusCheckBox.isSelected() == true) {

            Boolean success = false;
            success = DatabaseConnector.updateAppointment(updatedAppointment, idValue);

            if (success) {
                AlarmManager.showApproved("Başarılı", "Güncelleme Başarılı", "Randevu başarıyla güncellendi", "approvedAlert.mp3");
            } else {
                AlarmManager.showError("Güncellemede Hata", "Hata", "Randevu güncellenirken hata oluştu", "errorAlert.mp3");
            }

            DatabaseConnector.switchTables(updatedAppointment);
            AlarmManager.showApproved("Tablo Değişimi", "Başarılı", "Randevu biten tablosuna geçirildi.", "approvedAlert.mp3");
        }


        closeStage();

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
                AlarmManager.showError("Hata","","Lütfen Boş Alan Bırakmayınız...","errorAlert.mp3");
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
                AlarmManager.showError("Hata","","Lütfen Boş Alan Bırakmayınız...","errorAlert.mp3");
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




    private boolean isValidEntry(String patientName, String apptDescription, String patientBirthDate, String doctorName, String implantBrand) {

        return !patientName.isEmpty() && !apptDescription.isEmpty()&& !patientBirthDate.isEmpty() && !doctorName.isEmpty() && !implantBrand.isEmpty() ;
    }






    private void updateSchLabel() {
        String newDays = updateDaysField.getText();

        if (newDays.matches("\\d+") && !newDays.equals("0")) {
            int newDaysInt = Integer.parseInt(newDays);
            LocalDate newDate = signSwitch.isSelected() ?
                    appointment.getScheduledDate().plusDays(newDaysInt) :
                    appointment.getScheduledDate().minusDays(newDaysInt);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            updtSchDate.setText(newDate.format(formatter));
            updtSchDate.setVisible(true);
            updtSchDate.setStyle("-fx-text-fill: red;");
            shdwLabel.setOpacity(1);
        } else {
            shdwLabel.setOpacity(0.5);
            updtSchDate.setText("Kaydetmek için Enter'a basmalısınız ...");
        }
    }




    private void submitNewDate() {
        String newDays = updateDaysField.getText();

        if (newDays.matches("\\d+") && !newDays.equals("0")) {
            int newDaysInt = Integer.parseInt(newDays);
            LocalDate newDate = signSwitch.isSelected() ?
                    appointment.getScheduledDate().plusDays(newDaysInt) :
                    appointment.getScheduledDate().minusDays(newDaysInt);
            this.appointment.setScheduledDate(newDate);
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            updtSchDate.setText(newDate.format(formatter));
            updtSchDate.setVisible(true);
            updtSchDate.setStyle("-fx-text-fill: green;");
            shdwLabel.setOpacity(1);
        }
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




    private void addTextFieldListeners(TextField textField, Appointment appointment) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
            } else if (textField == phoneNumberField && !newValue.matches("\\d{10}")) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
                phoneWarnLabel.setVisible(true);
            } else if (textField == tcNumberField && !newValue.matches("\\d{11}")) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
                tcWarnLabel.setVisible(true);
            } else if (!newValue.equals(oldValue) && !newValue.equals(getOriginalValue(textField, appointment))) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, purple, 10, 0, 0, 0);");
                if (textField == phoneNumberField) {
                    phoneWarnLabel.setVisible(false);
                } else if (textField == tcNumberField) {
                    tcWarnLabel.setVisible(false);
                }
            } else {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, green, 10, 0, 0, 0);");
                if (textField == phoneNumberField) {
                    phoneWarnLabel.setVisible(false);
                } else if (textField == tcNumberField) {
                    tcWarnLabel.setVisible(false);
                }
            }
        });

    }

    private String getOriginalValue(TextField textField, Appointment appointment) {
        if (textField == patientNameField) {
            return appointment.getPatientNameSurname();
        } else if (textField == apptDescriptionField) {
            return appointment.getApptDescription();
        } else if (textField == patientBirthDateField) {
            return appointment.getPatientBirthDate();
        } else if (textField == tcNumberField) {
            return appointment.getTcNumber().toString();
        } else if (textField == phoneNumberField) {
            return appointment.getPhoneNumber().toString();
        }
        return "";
    }

    private String getOriginalValue(MFXComboBox<String> cBox, Appointment appointment) {
        if (cBox == doctorChoiceBox) {
            return appointment.getDoctorName();
        } else if (cBox == implantBrandChoiceBox) {
            return appointment.getImplantBrand();
        }
        return "";
    }

    private void addCBoxListeners(MFXComboBox<String> cBox, Appointment appointment) {
        cBox.valueProperty().addListener((observable, oldValue, newValue) -> {

            if (newValue.isEmpty()) {
                cBox.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
            } else if (!newValue.equals(oldValue) && !newValue.equals(getOriginalValue(cBox, appointment))) {
                cBox.setStyle("-fx-effect: dropshadow(three-pass-box, purple, 10, 0, 0, 0);");
            } else {
                cBox.setStyle("-fx-effect: dropshadow(three-pass-box, green, 10, 0, 0, 0);");
            }

        });
    }




    private void closeStage() {
        Stage stage = (Stage) updateButton.getScene().getWindow();
        stage.close();
    }


    @FXML
    private void handleGoBack(ActionEvent event) {

        Stage popupStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        popupStage.close();

    }



}

