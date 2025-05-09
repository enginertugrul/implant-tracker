package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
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

public class DonePageController extends BaseController{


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





    @FXML
    public void initialize() {

        setupSearchBar();
        setupDoneTable();
        loadDoneTable();
        loadDoneCount();

        super.headerBar = headerBar;
        super.closeButton = closeButton;
        super.minimizeButton = minimizeButton;
        super.maximizeButton = maximizeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();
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

                        Alert alert1 = new Alert(Alert.AlertType.CONFIRMATION, "Onay", "Randevu Aktif Listeye Taşınacak", appointment.getPatientNameSurname() + " isimli hastanın randevusu, " +
                                "aktif randevular listesine taşınacak, emin misiniz ?");
                        Boolean doubleCheck = AlertManager.popUpAlert(alert1);

                        if (!doubleCheck) {
                            loadDoneTable();
                            return;
                        }else {

                            Boolean success = DatabaseConnector.updateDoneAppointment(appointment, DatabaseConnector.getIDOfChosenRow(appointment));
                            if (success) {
                                Alert alert = new Alert(Alert.AlertType.APPROVED, "Başarılı !", "Randevu Aktif Listeye Taşındı", appointment.getPatientNameSurname() + " isimli hastanın randevusu, " +
                                        "aktif randevular listesine taşındı.");
                                AlertManager.popUpAlert(alert);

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
            Alert alert = new Alert(Alert.AlertType.ERROR, "Silme İşlemi", "Randevu Seçilmedi", "Lütfen silmek istediğiniz randevuyu seçiniz.");
            AlertManager.popUpAlert(alert);
            return;
        }


        Alert alert1 = new Alert(Alert.AlertType.CONFIRMATION, "Onay", "Randevu silinmek üzere...", selectedAppointment.getPatientNameSurname() + " isimli hastanın randevusunu " +
                "silmek istediğinize emin misiniz ?");
        Boolean doubleCheck = AlertManager.popUpAlert(alert1);

        if (!doubleCheck) {return;}

        int id = DatabaseConnector.getIDOfChosenRow(selectedAppointment);

        boolean isDeleted = DatabaseConnector.deleteDoneAppointment(id);

        if (isDeleted) {

            Alert alert = new Alert(Alert.AlertType.APPROVED, "Silme İşlemi", "Randevu Silindi", selectedAppointment.getPatientNameSurname() +
                    " isimli hastanın randevusu başarıyla silindi.");
            AlertManager.popUpAlert(alert);

            loadDoneCount();
            loadDoneTable();
        }else {
            Alert alert = new Alert(Alert.AlertType.ERROR, "Silme İşlemi", "Randevu Silinemedi", "Randevu silinirken bir hata oluştu. Lütfen tekrar deneyiniz.");
            AlertManager.popUpAlert(alert);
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

