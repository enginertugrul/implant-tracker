package com.avalansheee.patient_reminder_logger.controller;


import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.Alert;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class HistoryController extends InteractiveController implements AppointmentServiceAware {

    private AppointmentService appointmentService;


    @Override
    public void setApptService(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
        initializeWithService();
    }

    @FXML
    private TableView<Appointment> doneTable;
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
    private TableColumn<Appointment, LocalDate> scheduledDateColumn;


    @FXML
    TextField searchField;
    @FXML
    MFXButton goBackButton;
    @FXML
    Label doneCount;


    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML MFXButton toTaskBar;
    @FXML private HBox windowControls;




    @FXML
    public void initialize() {



        super.windowControls = windowControls;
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

        patientNameColumn.setCellValueFactory(new PropertyValueFactory<>("patientNameSurname"));
        apptDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("apptDescription"));
        recordDateColumn.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        recordDateColumn.setCellFactory(column -> new TableCell<Appointment, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(formatter));
            }
        });
        tcNumberColumn.setCellValueFactory(new PropertyValueFactory<>("tcNumber"));
        phoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        doctorNameColumn.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        patientBirthDateColumn.setCellValueFactory(new PropertyValueFactory<>("patientBirthDate"));
        implantBrandColumn.setCellValueFactory(new PropertyValueFactory<>("implantBrand"));
        scheduledDateColumn.setCellValueFactory(new PropertyValueFactory<>("scheduledDate"));
        scheduledDateColumn.setCellFactory(column -> new TableCell<Appointment, LocalDate>() {
            private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.format(formatter));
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

        Appointment selectedAppointment = doneTable.getSelectionModel().getSelectedItem();


        if (selectedAppointment == null) {
            Alert alert = Alert.Templates.selectionError("silme","Randevu");
            popUpAlert(alert);
            return;
        }


//        Alert alert = Alert.Templates.deleteConfirmation(selectedAppointment.getPatientNameSurname());

//        boolean doubleCheck = popUpAlert(alert);

//        if (doubleCheck) {
//
//            boolean isDeleted = appointmentService.deleteAppt(selectedAppointment, "doneappointments");
//
//
//            if (isDeleted) {
//
//                Alert alertSucceed = Alert.Templates.processSucceed("Silme", selectedAppointment.getPatientNameSurname());
//                popUpAlert(alertSucceed);
//
//                initializeWithService();
//            } else {
//                Alert alertError = new Alert.Builder(AlertType.ERROR)
//                  .headline("Silme İşlemi")
//                  .header("Randevu Silinemedi")
//                  .content("Randevu silinirken bir hata oluştu. Lütfen tekrar deneyiniz.")
//                  .build();
//                popUpAlert(alertError);
//            }
//
//        }


    }

    @FXML
    private void onUpdateClick() {

    Appointment selectedAppointment = doneTable.getSelectionModel().getSelectedItem();

        if (selectedAppointment == null) {
            Alert alert = Alert.Templates.selectionError("güncelleme","Randevu");
            popUpAlert(alert);
            return;
        }

        appointmentService.setAppointment(selectedAppointment);
        Stage currentStage = (Stage) doneTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.ALTERATION_PAGE);
    }

    @FXML
    private void onAdditionClick() {

        Stage currentStage = (Stage) doneTable.getScene().getWindow();
        switchScene(currentStage,ViewFile.INSERTION_PAGE);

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

        Stage currentStage = (Stage) doneTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.HOME_PAGE);

    }


}

