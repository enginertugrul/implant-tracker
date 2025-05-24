package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.beans.property.BooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class DonePageController extends InteractiveController implements AppointmentServiceAware{

    private AppointmentService appointmentService;


    @Override
    public void setApptService(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
        initializeWithService();
    }

    @FXML
    private TableView doneTable;
    @FXML
    private TableColumn<Appointment, String> patientNameColumn;
    @FXML
    private TableColumn<Appointment, String> apptDescriptionColumn;
    @FXML
    private TableColumn<Appointment, LocalDate> recordDateColumn;
    @FXML
    private TableColumn<Appointment, String> patientBirthDateColumn;
    @FXML
    private TableColumn<Appointment, Long> phoneNumberColumn;
    @FXML
    private TableColumn<Appointment, Long> tcNumberColumn;
    @FXML
    private TableColumn<Appointment, String> doctorNameColumn;
    @FXML
    private TableColumn<Appointment, String> implantBrandColumn;
    @FXML
    private TableColumn<Appointment, Boolean> statusCheckColumn;
    @FXML
    private TableColumn<Appointment, LocalDate> scheduledDateColumn;


    @FXML
    TextField searchField;
    @FXML
    MFXButton goBackButton;
    @FXML
    Label doneCount;


    @FXML
    private MFXButton minimizeButton;
    @FXML
    private MFXButton maximizeButton;
    @FXML
    private MFXButton closeButton;
    @FXML
    MFXButton toTaskBar;
    @FXML
    private AnchorPane headerBar;




    @FXML
    public void initialize() {



        super.headerBar = headerBar;
        super.closeButton = closeButton;
        super.minimizeButton = minimizeButton;
        super.maximizeButton = maximizeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();
    }

    public void initializeWithService() {
        setupSearchBar();
        setupDoneTable();
        loadDoneTable();
        loadDoneCount();
    }


    private void loadDoneCount() {

        int count = appointmentService.countTotalAppts("doneappointments");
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

                        Alert alert1 = new Alert(AlertType.CONFIRMATION, "Onay", "Randevu Aktif Listeye Taşınacak", appointment.getPatientNameSurname() + " isimli hastanın randevusu, " +
                                "aktif randevular listesine taşınacak, emin misiniz ?");
                        Boolean doubleCheck = popUpAlert(alert1);

                        if (doubleCheck) {
                            if (appointmentService.switchTables(appointment, "doneappointments", "appointments")) {
                                Alert alert = new Alert(AlertType.APPROVED, "Başarılı !", "Randevu Aktif Listeye Taşındı", appointment.getPatientNameSurname() +
                                        " isimli hastanın randevusu, " + "aktif randevular listesine taşındı.");
                                popUpAlert(alert);

                            }

                        }
                        initializeWithService();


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

        List<Appointment> doneAppointments = appointmentService.getDoneAppts();

        ObservableList<Appointment> appointmentData = FXCollections.observableArrayList(doneAppointments);

        doneTable.setItems(appointmentData);
    }


    @FXML
    private void deleteDoneAppt() {

        Appointment selectedAppointment = (Appointment) doneTable.getSelectionModel().getSelectedItem();


        if (selectedAppointment == null) {
            Alert alert = new Alert(AlertType.ERROR, "Silme İşlemi", "Randevu Seçilmedi", "Lütfen silmek istediğiniz randevuyu seçiniz.");
            popUpAlert(alert);
            return;
        }


        Alert alert1 = new Alert(AlertType.CONFIRMATION, "Onay", "Randevu silinmek üzere...", selectedAppointment.getPatientNameSurname() + " isimli hastanın randevusunu " +
                "silmek istediğinize emin misiniz ?");

        boolean doubleCheck = popUpAlert(alert1);

        if (doubleCheck) {

            boolean isDeleted = appointmentService.deleteAppt(selectedAppointment, "doneappointments");


            if (isDeleted) {

                Alert alert = new Alert(AlertType.APPROVED, "Silme İşlemi", "Randevu Silindi", selectedAppointment.getPatientNameSurname() +
                        " isimli hastanın randevusu başarıyla silindi.");
                popUpAlert(alert);

                initializeWithService();
            } else {
                Alert alert = new Alert(AlertType.ERROR, "Silme İşlemi", "Randevu Silinemedi", "Randevu silinirken bir hata oluştu. Lütfen tekrar deneyiniz.");
                popUpAlert(alert);
            }

        }


    }


    private void setupSearchBar() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                loadDoneTable();
                return;
            }
            searchForAppts(newValue);
        });

    }


    private void searchForAppts(String query) {

        List<Appointment> matchingAppointments = appointmentService.searchAppointments(query, "doneappointments");

        ObservableList<Appointment> results = FXCollections.observableArrayList(matchingAppointments);

        doneTable.setItems(results);

    }


    @FXML
    private void handleGoBack() {

        Stage currentStage = (Stage) headerBar.getScene().getWindow();
        switchScene(currentStage, ViewFile.HOME_PAGE);

    }


}

