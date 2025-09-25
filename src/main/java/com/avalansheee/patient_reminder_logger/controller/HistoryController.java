package com.avalansheee.patient_reminder_logger.controller;


import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.aware.AppointmentServiceAware;
import com.avalansheee.patient_reminder_logger.di.aware.PatientServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentViewDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.utils.DateUtil;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXRectangleToggleNode;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.List;

public class HistoryController extends InteractiveController implements AppointmentServiceAware, PatientServiceAware {

    private IAppointmentService appointmentService;
    private IPatientService patientService;
    private long notifiedAppointmentCount;
    private final int historyTableEntriesPerPage = 10;

    private final int patientTableEntriesPerPage = 4;
    private boolean searchMode = true;

    private boolean highlightPatientColumns = false;

    @Override
    public void setAppointmentService(IAppointmentService appointmentService) {
        this.appointmentService = appointmentService;
        initializeWithAppointmentService();
    }

    @Override
    public void setPatientService(IPatientService patientService) {
        this.patientService = patientService;
    }

    @FXML private TableView<AppointmentViewDTO> historyTable;
    @FXML private TableColumn<AppointmentViewDTO, String> fullNameColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> descriptionColumn;
    @FXML private TableColumn<AppointmentViewDTO, LocalDate> recordDateColumn;
    @FXML private TableColumn<AppointmentViewDTO, Long> phoneNumberColumn;
    @FXML private TableColumn<AppointmentViewDTO, Long> citizenNumberColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> doctorNameColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> implantBrandColumn;
    @FXML private TableColumn<AppointmentViewDTO, LocalDate> scheduledDateColumn;


    @FXML private TextField searchField;
    @FXML private MFXButton searchButton;
    @FXML private Label notifiedAppointmentsCountLabel;


    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox windowControls;

    @FXML private TableView<PatientViewDTO> patientTable;
    @FXML private TableColumn<PatientViewDTO, String> patientNameColumn;
    @FXML private TableColumn<PatientViewDTO,Long> patientCitizenNumberColumn;

    @FXML private Pagination patientPagination;
    @FXML private Pagination historyPagination;

    @FXML private MFXRectangleToggleNode searchModeToggle;
    @FXML private MFXButton resetPatientSelection;




    @FXML
    public void initialize() {

        super.windowControls = windowControls;
        super.closeButton = closeButton;
        super.minimizeButton = minimizeButton;
        super.maximizeButton = maximizeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();
        setupPatientTable();
        historyPagination.setMaxPageIndicatorCount(historyTableEntriesPerPage);
        patientPagination.setMaxPageIndicatorCount(patientTableEntriesPerPage);
        patientPagination.currentPageIndexProperty().addListener((observable, oldValue, newValue) ->
            updatePatientTable(newValue.intValue() + 1, searchField.getText()));
        resetPatientSelection.setDisable(true);

        historyPagination.currentPageIndexProperty().addListener((obs, oldIndex, newIndex) -> {
            int pageIndex = newIndex.intValue() + 1;
            updateHistoryTable(pageIndex);
        });

    }

    public void initializeWithAppointmentService() {
        try {
            this.notifiedAppointmentCount = appointmentService.getNumberOfAppointments(true);
        }catch (ServiceException se){
            Alert errorAlert = Alert.Templates.processFailed("Hasta Sayım",se.getMessage());
            popUpAlert(errorAlert);
        }

        setupSearchBar();
        setupHistoryTable();
        setupHistoryPagination();
        patientPagination.setDisable(true);

        notifiedAppointmentsCountLabel.setText("Toplam Tamamlanan Randevu Sayısı: " + notifiedAppointmentCount);
    }

    @FXML
    private void handleReleasePatientSelection() {
        this.notifiedAppointmentCount = appointmentService.getNumberOfAppointments(true);
        setupHistoryPagination();
        patientPagination.setDisable(true);
        patientTable.getSelectionModel().clearSelection();
        searchField.clear();
        resetPatientSelection.setDisable(true);
        this.highlightPatientColumns = false;
        historyTable.refresh();
    }

    @FXML
    private void handleSearchModeToggle() {
        this.searchMode = !searchMode;
        String styleString = searchMode ? "-fx-background-color: #7B3F00;" :  "-fx-background-color: #CB3434;";
        searchModeToggle.setStyle(styleString);
        if (searchMode) {
            searchModeToggle.setText("İsim");
            searchField.setPromptText("Hasta ismine göre ara ...");
            searchField.setTextFormatter(null);
        } else {
            searchModeToggle.setText("TCKN");
            searchField.setPromptText("Hasta TC numarasına göre ara ...");
            searchField.setTextFormatter(new TextFormatter<String>(change -> {
                String newText = change.getControlNewText();
                if (newText.matches("\\d*")) {
                    return change;
                }
                return null;
            }));
        }
        searchField.clear();

    }



    private void setupSearchBar() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchButton.setDisable(newValue.length() < 3);
            patientPagination.setDisable(true);
            patientTable.setItems(FXCollections.observableArrayList()); // clearing the patient table
        });
    }

    private void setupPatientPagination(String search) {
        long searchResultCount = 0L;
        try {
            searchResultCount = patientService.getSearchResultCountForPagination(search, searchMode);
        } catch (ServiceException se) {
            Alert errorAlert = Alert.Templates.processFailed("Aranan Hasta Sayımı",se.getMessage());
            popUpAlert(errorAlert);
        }

        int pageIndex = 0;

        if (searchResultCount > 0) { // if there is no result, do not call the service and query the db unnecessarily.
            patientPagination.setPageCount((int) Math.ceil((double) searchResultCount / patientTableEntriesPerPage));
            patientPagination.setCurrentPageIndex(pageIndex);
            updatePatientTable(pageIndex+1, search);
        } else {
            updatePatientTable(-1,search);
        }

    }

    @FXML
    private void handleSearch() {
        String search = searchField.getText();
        if(search.length() >= 3) {
            setupPatientPagination(search);
        }

    }


    private void updatePatientTable(int pageIndex,String search) {

        if (pageIndex > 0) {
            try {
                List<PatientViewDTO> patientViewDTOS = patientService.search(pageIndex, patientTableEntriesPerPage, search, searchMode);
                patientTable.setItems(FXCollections.observableList(patientViewDTOS));
                patientPagination.setDisable(false);
                historyPagination.setDisable(false);
            }catch (ServiceException se){
                Alert errorAlert = Alert.Templates.processFailed("Hasta Arama",se.getMessage());
                popUpAlert(errorAlert);
            }
        } else {
            patientTable.setItems(FXCollections.observableArrayList());
            patientPagination.setDisable(true);
        }
    }









    private void setupHistoryPagination() {
        historyPagination.setDisable(false);
        historyPagination.setPageCount((int) Math.ceil((double) notifiedAppointmentCount / historyTableEntriesPerPage));
        historyPagination.setCurrentPageIndex(0);
        updateHistoryTable(1);

    }

    private void updateHistoryTable(int pageIndex) {
        try {
            List<AppointmentViewDTO> firstPage = appointmentService.getNotifiedAppointments(pageIndex, historyTableEntriesPerPage);
            historyTable.setItems(FXCollections.observableArrayList(firstPage));
        } catch (ServiceException se) {
            Alert errorAlert = Alert.Templates.processFailed("Randevu Okuma",se.getMessage());
            popUpAlert(errorAlert);
        }

    }



    private void setupHistoryTable() {

        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        recordDateColumn.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        recordDateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateUtil.formatDate(item));
            }
        });
        citizenNumberColumn.setCellValueFactory(new PropertyValueFactory<>("citizenNumber"));
        phoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        doctorNameColumn.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        implantBrandColumn.setCellValueFactory(new PropertyValueFactory<>("implantBrand"));
        scheduledDateColumn.setCellValueFactory(new PropertyValueFactory<>("scheduledDate"));
        scheduledDateColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateUtil.formatDate(item));
            }
        });

        citizenNumberColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("history-table-loaded-by-column");
                } else {
                    if (HistoryController.this.highlightPatientColumns) {
                        getStyleClass().add("history-table-loaded-by-column");
                    }
                    setText(item.toString());
                }
            }
        });

        fullNameColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isEmpty()) {
                    setText(null);
                    getStyleClass().remove("history-table-loaded-by-column");
                } else {
                    if (HistoryController.this.highlightPatientColumns) {
                        getStyleClass().add("history-table-loaded-by-column");
                    }
                    setText(item);
                }
            }
        });

        phoneNumberColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("history-table-loaded-by-column");
                } else {
                    if (HistoryController.this.highlightPatientColumns) {
                        getStyleClass().add("history-table-loaded-by-column");
                    }
                    setText(item.toString());
                }
            }
        });

    }



    private void setupPatientTable() {
        patientNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        patientCitizenNumberColumn.setCellValueFactory(new PropertyValueFactory<>("citizenNumber"));

        patientTable.setOnMouseClicked(mouseEvent -> {
            PatientViewDTO patientViewDTO = patientTable.getSelectionModel().getSelectedItem();

            try {
                List<AppointmentViewDTO> appointmentsForPatient = appointmentService.getAppointmentsForPatient(patientViewDTO.getId(),true);
                historyTable.setItems(FXCollections.observableArrayList(appointmentsForPatient));  // navigating the patient's appointments to history table
                this.highlightPatientColumns = true;
                resetPatientSelection.setDisable(false);
                historyPagination.setDisable(true); // there wont be pagination for one patient's appointments, since its irrational according to current business logic
            } catch (ServiceException se) {
                Alert errorAlert = Alert.Templates.processFailed("Tamamlanmış Randevu Okuma",se.getMessage());
                popUpAlert(errorAlert);
            }

        });
    }









    @FXML
    private void deleteNotifiedAppointment() {

        AppointmentViewDTO selectedAppointment = historyTable.getSelectionModel().getSelectedItem();


        if (selectedAppointment == null) {
            Alert errorAlert = Alert.Templates.selectionError("silme","Randevu");
            popUpAlert(errorAlert);
            return;
        }


        Alert confirmationAlert = Alert.Templates.deleteConfirmation("Randevu",selectedAppointment.getFullName()+ " adlı hastanın randevusunu silmek istediğinize emin misiniz?");
        if (popUpAlert(confirmationAlert)) {

            try {
                appointmentService.deleteAppointment(selectedAppointment.getId());
                Alert successAlert = Alert.Templates.processSucceed("Silme", "Randevu silindi.");
                popUpAlert(successAlert);
                initializeWithAppointmentService();
            } catch (ServiceException se) {
                Alert errorAlert = Alert.Templates.processFailed("Randevu Silme", se.getMessage());
                popUpAlert(errorAlert);
            }

        }

        initializeWithAppointmentService();


    }

    @FXML
    private void handleGoToAlteration() {

        AppointmentViewDTO selectedAppointment = historyTable.getSelectionModel().getSelectedItem();
        if (selectedAppointment == null) {
            Alert alert = Alert.Templates.selectionError("güncelleme","Randevu");
            popUpAlert(alert);
            return;
        }
        Stage currentStage = (Stage) historyTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.ALTERATION_PAGE, selectedAppointment);
    }

    @FXML
    private void handleGoToInsertion() {

        Stage currentStage = (Stage) historyTable.getScene().getWindow();
        switchScene(currentStage,ViewFile.INSERTION_PAGE);

    }


    @FXML
    private void handleGoHomePage() {
        Stage currentStage = (Stage) historyTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.HOME_PAGE);
    }


}

