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
import com.avalansheee.patient_reminder_logger.util.DateUtil;
import com.avalansheee.patient_reminder_logger.util.JavaFXUtil;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXRectangleToggleNode;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HistoryController extends InteractiveController implements AppointmentServiceAware, PatientServiceAware {

    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox headerPane;



    @FXML private TableView<AppointmentViewDTO> historyTable;
    @FXML private TableColumn<AppointmentViewDTO, String> fullNameColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> descriptionColumn;
    @FXML private TableColumn<AppointmentViewDTO, LocalDate> recordDateColumn;
    @FXML private TableColumn<AppointmentViewDTO, Long> phoneNumberColumn;
    @FXML private TableColumn<AppointmentViewDTO, Long> citizenNumberColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> doctorNameColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> implantBrandColumn;
    @FXML private TableColumn<AppointmentViewDTO, LocalDate> scheduledDateColumn;

    @FXML private TableView<PatientViewDTO> patientTable;
    @FXML private TableColumn<PatientViewDTO, String> patientNameColumn;
    @FXML private TableColumn<PatientViewDTO,Long> patientCitizenNumberColumn;

    @FXML private TextField searchField;
    @FXML private MFXButton searchButton;
    @FXML private Label notifiedAppointmentsCountLabel;


    @FXML private Pagination patientPagination;
    @FXML private Pagination historyPagination;

    @FXML private MFXRectangleToggleNode searchModeToggle;
    @FXML private MFXButton resetPatientSelection;



    private IAppointmentService appointmentService;
    private IPatientService patientService;


    @Override
    public void setAppointmentService(IAppointmentService appointmentService) {
        this.appointmentService = appointmentService;
        initializeWithAppointmentService();
    }

    @Override
    public void setPatientService(IPatientService patientService) {
        this.patientService = patientService;
    }

    private Long notifiedAppointmentCount;
    private final Integer historyTableEntriesPerPage = 10;
    private final Integer patientTableEntriesPerPage = 4;
    private Boolean searchMode = true;
    private Boolean highlightPatientColumns = false;
    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();


    @FXML
    public void initialize() {

        super.headerPane = headerPane;
        super.closeButton = closeButton;
        super.minimizeButton = minimizeButton;
        super.maximizeButton = maximizeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();
        setupPatientTable();
        historyPagination.setMaxPageIndicatorCount(historyTableEntriesPerPage);
        patientPagination.setMaxPageIndicatorCount(patientTableEntriesPerPage);

        setupSearchBar();
        setupHistoryTable();

        ChangeListener<Number> patientPaginationListener = (_, _, newValue) ->
                updatePatientTable(newValue.intValue() + 1, searchField.getText());
        patientPagination.currentPageIndexProperty().addListener(patientPaginationListener);
        eventHandlerRemovers.add( () -> patientPagination.currentPageIndexProperty().removeListener(patientPaginationListener) );


        resetPatientSelection.setDisable(true);


        ChangeListener<Number> historyPaginationListener =  (_, _, newValue) -> {
            int pageIndex = newValue.intValue() + 1;
            updateHistoryTable(pageIndex);
        };
        historyPagination.currentPageIndexProperty().addListener(historyPaginationListener);
        eventHandlerRemovers.add(()-> historyPagination.currentPageIndexProperty().removeListener(historyPaginationListener) );

    }

    public void initializeWithAppointmentService() {

        Thread.startVirtualThread(this::setNotifiedAppointmentCount);

        Thread.startVirtualThread(()-> updateHistoryTable(1));

        patientPagination.setDisable(true);

    }



    private void setNotifiedAppointmentCount() {
        try {
            this.notifiedAppointmentCount = appointmentService.getNumberOfAppointmentsByStatus(true);

            Platform.runLater(()->{
                notifiedAppointmentsCountLabel.setText("Toplam Tamamlanan Randevu Sayısı: " + notifiedAppointmentCount);
                setupHistoryPagination();
            });

        }catch (ServiceException se){
            Platform.runLater(()->{
                Alert errorAlert = Alert.Templates.processFailed("Hasta Sayım",se.getMessage());
                popUpAlert(errorAlert);
            });

        }
    }


    @FXML
    private void handleReleasePatientSelection() {
        initializeWithAppointmentService();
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
            JavaFXUtil.setNumericTextFormatter(searchField,11,true);
        }
        searchField.clear();

    }



    private void setupSearchBar() {
        ChangeListener<String> searchListener = (_, _, newValue) -> {
            searchButton.setDisable(newValue.length() < 3);
            patientPagination.setDisable(true);
            patientTable.setItems(FXCollections.observableArrayList()); // clearing the patient table
        };

        searchField.textProperty().addListener(searchListener);
        eventHandlerRemovers.add(()-> searchField.textProperty().removeListener(searchListener));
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
    }

    private void updateHistoryTable(int pageIndex) {
        try {
            List<AppointmentViewDTO> firstPage = appointmentService.getNotifiedAppointments(pageIndex, historyTableEntriesPerPage);
            historyTable.setItems(FXCollections.observableArrayList(firstPage));
        } catch (ServiceException | IllegalArgumentException e) {
            Alert errorAlert = Alert.Templates.processFailed("Randevu Okuma",e.getMessage());
            popUpAlert(errorAlert);
        }

    }



    private void setupHistoryTable() {

        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        recordDateColumn.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        recordDateColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateUtil.formatDate(item));
            }
        });
        eventHandlerRemovers.add(()-> recordDateColumn.setCellFactory(null));
        citizenNumberColumn.setCellValueFactory(new PropertyValueFactory<>("citizenNumber"));
        phoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));
        doctorNameColumn.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        implantBrandColumn.setCellValueFactory(new PropertyValueFactory<>("implantBrand"));
        scheduledDateColumn.setCellValueFactory(new PropertyValueFactory<>("scheduledDate"));
        scheduledDateColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateUtil.formatDate(item));
            }
        });
        eventHandlerRemovers.add(()-> scheduledDateColumn.setCellFactory(null));

        citizenNumberColumn.setCellFactory(_ -> new TableCell<>() {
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
        eventHandlerRemovers.add(()-> citizenNumberColumn.setCellFactory(null));

        fullNameColumn.setCellFactory(_ -> new TableCell<>() {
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
        eventHandlerRemovers.add(()-> fullNameColumn.setCellFactory(null));

        phoneNumberColumn.setCellFactory(_ -> new TableCell<>() {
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
                    setText(JavaFXUtil.formatPhoneNumber(item));
                }
            }
        });
        eventHandlerRemovers.add(()-> phoneNumberColumn.setCellFactory(null));

    }



    private void setupPatientTable() {
        patientNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        patientCitizenNumberColumn.setCellValueFactory(new PropertyValueFactory<>("citizenNumber"));

        patientTable.setOnMouseClicked(_ -> {
            PatientViewDTO patientViewDTO = patientTable.getSelectionModel().getSelectedItem();
            if (patientViewDTO != null) {
                try {
                    List<AppointmentViewDTO> appointmentsForPatient = appointmentService.getAppointmentsForPatient(patientViewDTO.getCitizenNumber(),true);
                    historyTable.setItems(FXCollections.observableArrayList(appointmentsForPatient));  // navigating the patient's appointments to history table
                    this.highlightPatientColumns = true;
                    resetPatientSelection.setDisable(false);
                    historyPagination.setDisable(true); // there won't be pagination for one patient's appointments, since its irrational according to current business logic
                } catch (ServiceException se) {
                    Alert errorAlert = Alert.Templates.processFailed("Tamamlanmış Randevu Okuma",se.getMessage());
                    popUpAlert(errorAlert);
                }
            }

        });
        eventHandlerRemovers.add(()-> patientTable.setOnMouseClicked(null));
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
    }

    @FXML
    private void handleGoAlteration() {

        AppointmentViewDTO appointmentViewDTO = historyTable.getSelectionModel().getSelectedItem();
        if (appointmentViewDTO == null) {
            Alert alert = Alert.Templates.selectionError("güncelleme","Randevu");
            popUpAlert(alert);
            return;
        }
        Stage currentStage = (Stage) historyTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.ALTERATION_PAGE, appointmentViewDTO);
    }

    @FXML
    private void handleGoInsertion() {

        Stage currentStage = (Stage) historyTable.getScene().getWindow();
        switchScene(currentStage,ViewFile.INSERTION_PAGE);

    }


    @FXML
    private void handleGoHomePage() {
        Stage currentStage = (Stage) historyTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.HOME_PAGE);
    }

    @Override
    protected void disposeEventHandlers() {
        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
        nullifyControllerFields();
    }
}

