package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DonePageController {


    @FXML TableView doneTable;
    @FXML private TableColumn<Appointment, String> patientNameColumn;
    @FXML private TableColumn<Appointment, String> apptDescriptionColumn;
    @FXML private TableColumn<Appointment, LocalDate> recordDateColumn;
    @FXML private TableColumn<Appointment, String> patientBirthDateColumn;
    @FXML private TableColumn<Appointment, Long> phoneNumberColumn;
    @FXML private TableColumn<Appointment, Long> tcNumberColumn;
    @FXML private TableColumn<Appointment, String> doctorNameColumn;
    @FXML private TableColumn<Appointment, String> implantBrandColumn;
    @FXML private TableColumn<Appointment, Boolean> statusCheckColumn;
    @FXML private TableColumn<Appointment, LocalDate> scheduledDateColumn;


    @FXML TextField searchField;
    @FXML MFXButton goBackButton;
    @FXML Label doneCount;


    @FXML private MFXButton minimizeButton;

    @FXML private MFXButton maximizeButton;

    @FXML private MFXButton closeButton;

    @FXML MFXButton toTaskBar;

    @FXML
    private AnchorPane headerBar;
    private double xOffset = 0;
    private double yOffset = 0;




    @FXML
    public void initialize() {

        setupSearchBar();
        setupDoneTable();
        loadDoneTable();
        loadDoneCount();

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

        Platform.runLater(() -> {
            Stage stage = (Stage) doneTable.getScene().getWindow();
            stage.centerOnScreen();
        });
    }

    private void loadDoneCount() {

        int count = DatabaseConnector.countTotalDoneAppts();
        doneCount.setText("Toplam Tamamlanan Randevu Sayısı: " + count);

    }


    private void setupDoneTable() {

        patientNameColumn.setCellValueFactory(cellData -> cellData.getValue().patientNameSurnameProperty());
        apptDescriptionColumn.setCellValueFactory(cellData -> cellData.getValue().apptDescriptionProperty());

        recordDateColumn.setCellValueFactory(cellData -> cellData.getValue().recordDateProperty());
        recordDateColumn.setCellFactory(column -> new TableCell<Appointment, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(formatter));
                }
            }
        });

        tcNumberColumn.setCellValueFactory(appointmentLongCellDataFeatures -> appointmentLongCellDataFeatures.getValue().tcNumberProperty().asObject());
        phoneNumberColumn.setCellValueFactory(appointmentLongCellDataFeatures -> appointmentLongCellDataFeatures.getValue().phoneNumberProperty().asObject());
        doctorNameColumn.setCellValueFactory(cellData -> cellData.getValue().doctorNameProperty());
        patientBirthDateColumn.setCellValueFactory(cellData -> cellData.getValue().patientBirthDateProperty());
        implantBrandColumn.setCellValueFactory(cellData -> cellData.getValue().implantBrandProperty());



        statusCheckColumn.setCellFactory(tc -> {
            CheckBoxTableCell<Appointment, Boolean> cell = new CheckBoxTableCell<>();
            cell.setSelectedStateCallback(index -> {
                Appointment appointment = (Appointment) doneTable.getItems().get(index);
                BooleanProperty property = appointment.statusCheckProperty();


                property.addListener((obs, wasSelected, isSelected) -> {
                    if (!isSelected) {

                        Boolean doubleCheck = AlarmManager.showConfirmation("Onay", "Randevu Aktif Listeye Taşınacak", appointment.getPatientNameSurname() + " isimli hastanın randevusu, " +
                                "aktif randevular listesine taşınacak, emin misiniz ?", "confirmationAlert.mp3");
                        if (!doubleCheck) {
                            loadDoneTable();
                            return;
                        }else {

                            Boolean success = DatabaseConnector.updateDoneAppointment(appointment, DatabaseConnector.getIDOfChosenRow(appointment));
                            if (success) {
                                AlarmManager.showApproved("Başarılı !", "Randevu Aktif Listeye Taşındı", appointment.getPatientNameSurname() + " isimli hastanın randevusu, " +
                                        "aktif randevular listesine taşındı.", "approvedAlert.mp3");
                            }
                            DatabaseConnector.switchTables(appointment);


                            loadDoneTable();
                            loadDoneCount();
                        }

                    }
                });

                return property;
            });
            return cell;
        });


        scheduledDateColumn.setCellValueFactory(cellData -> cellData.getValue().scheduledDateProperty());
        scheduledDateColumn.setCellFactory(column -> new TableCell<Appointment, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");

            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item.format(formatter));
                }
            }
        });


        doneTable.setEditable(true);

    }


    private void loadDoneTable() {

        List<Appointment> appointmentsDone = DatabaseConnector.getDoneAppts();

        ObservableList<Appointment> appointmentData = FXCollections.observableArrayList(appointmentsDone);

        doneTable.setItems(appointmentData);
    }


    @FXML
    private void deleteDoneAppt() {

        Appointment selectedAppointment = (Appointment) doneTable.getSelectionModel().getSelectedItem();


        if (selectedAppointment == null) {
            AlarmManager.showError("Silme İşlemi", "Randevu Seçilmedi", "Lütfen silmek istediğiniz randevuyu seçiniz.", "errorAlert.mp3");
            return;
        }

        Boolean doubleCheck = AlarmManager.showConfirmation("Silme İşlemi", "Randevu silinmek üzere...", selectedAppointment.getPatientNameSurname() +
                " isimli hastanın randevusunu silmek istediğinize emin misiniz?", "confirmationAlert.mp3");

        if (!doubleCheck) {return;}

        int id = DatabaseConnector.getIDOfChosenRow(selectedAppointment);

        boolean isDeleted = DatabaseConnector.deleteDoneAppointment(id);

        if (isDeleted) {

            AlarmManager.showApproved("Silme İşlemi", "Randevu Silindi", selectedAppointment.getPatientNameSurname()+" isimli hastanın randevusu başarıyla silindi.", "approvedAlert.mp3");
            loadDoneCount();
            loadDoneTable();
        }else {
            AlarmManager.showError("Silme İşlemi", "Randevu Silinemedi", "Randevu silinirken bir hata oluştu. Lütfen tekrar deneyiniz.", "errorAlert.mp3");
        }


    }




    private void setupSearchBar() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                loadDoneTable();
                return;
            }
            searchForEvents(newValue);
        });

    }



    private void searchForEvents(String query) {

        List<Appointment> matchingAppointments = DatabaseConnector.searchDoneAppts(query);

        ObservableList<Appointment> results = FXCollections.observableArrayList(matchingAppointments);

        doneTable.setItems(results);

    }






    @FXML
    private void handleGoBack(ActionEvent event) {

        Stage popupStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        popupStage.close();

    }




}

