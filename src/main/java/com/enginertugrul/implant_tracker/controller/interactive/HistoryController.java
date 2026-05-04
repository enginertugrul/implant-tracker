package com.enginertugrul.implant_tracker.controller.interactive;


import com.enginertugrul.implant_tracker.ui.alert.Alert;
import com.enginertugrul.implant_tracker.di.InjectService;
import com.enginertugrul.implant_tracker.enums.ViewFile;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.appointment.AppointmentViewDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO;
import com.enginertugrul.implant_tracker.service.appointment.IAppointmentService;
import com.enginertugrul.implant_tracker.service.patient.IPatientService;
import com.enginertugrul.implant_tracker.util.DateUtil;
import com.enginertugrul.implant_tracker.ui.util.TextFormatterUtil;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXRadioButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class HistoryController extends InteractiveController {


    @FXML private BorderPane mainPane;
    @FXML private HBox titlePane;
    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBarButton;
    @FXML private MFXButton toTrayButton;




    @FXML private TableView<AppointmentViewDTO> appointmentTable;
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

    @FXML private MFXRadioButton nameRadioButton;
    @FXML private MFXRadioButton citizenRadioButton;
    @FXML private MFXTextField searchField;
    @FXML private MFXButton searchButton;
    @FXML private Label notifiedAppointmentsCountLabel;


    @FXML private Pagination patientPagination;
    @FXML private Pagination appointmentPagination;


    @FXML private MFXButton resetPatientSelectionButton;

    @FXML private MFXButton goHomeButton;
    @FXML private MFXButton goAlterationButton;
    @FXML private MFXButton goInsertionButton;
    @FXML private MFXButton deleteAppointmentButton;



    @InjectService
    private IAppointmentService appointmentService;

    @InjectService
    private IPatientService patientService;




    private Long notifiedAppointmentCount;
    private final Integer ENTRIES_PER_PAGE_FOR_APPOINTMENT_TABLE = 10;
    private final Integer ENTRIES_PER_PAGE_FOR_PATIENT_TABLE = 4;
    private Boolean searchMode = true;
    private Boolean highlightPatientColumns = false;
    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();


    @FXML
    public void initialize() {


        curveEdgesOnRegion(mainPane, 25, 20);
        enableWindowDraggingOnPane(titlePane);
        enableHideToTrayOnButton(toTrayButton);
        enableToTaskBarOnButton(toTaskBarButton);
        enableResizeWindowOnButtons(minimizeButton, maximizeButton);
        enableCloseOnButton(closeButton);

        setupPatientTable();
        setupSearchBar();
        setupAppointmentTable();
        resetPatientSelectionButton.setDisable(true);



        patientPagination.setMaxPageIndicatorCount(ENTRIES_PER_PAGE_FOR_PATIENT_TABLE);

        ChangeListener<Number> patientPaginationListener = (observableValue, oldValue, newValue) -> {
            int pageIndex = newValue.intValue() + 1;
            updatePatientTable(pageIndex, searchField.getText());
        };

        patientPagination.currentPageIndexProperty().addListener(patientPaginationListener);
        eventHandlerRemovers.add( () -> patientPagination.currentPageIndexProperty().removeListener(patientPaginationListener) );




        appointmentPagination.setMaxPageIndicatorCount(ENTRIES_PER_PAGE_FOR_APPOINTMENT_TABLE);

        ChangeListener<Number> appointmentPaginationListener =  (observableValue, oldValue, newValue) -> {
            int pageIndex = newValue.intValue() + 1;
            updateAppointmentTable(pageIndex);
        };

        appointmentPagination.currentPageIndexProperty().addListener(appointmentPaginationListener);
        eventHandlerRemovers.add(()-> appointmentPagination.currentPageIndexProperty().removeListener(appointmentPaginationListener) );


        Platform.runLater(this::initializeWithAppointmentService);

    }





    private void setupPatientTable() {
        patientNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        patientCitizenNumberColumn.setCellValueFactory(new PropertyValueFactory<>("citizenNumber"));

        patientTable.setOnMouseClicked(e -> {
            PatientViewDTO patientViewDTO = patientTable.getSelectionModel().getSelectedItem();
            if (patientViewDTO != null) {
                try {
                    List<AppointmentViewDTO> appointmentsForPatient = appointmentService.getAppointmentsForPatient(patientViewDTO.getCitizenNumber(),true);
                    appointmentTable.refresh();
                    appointmentTable.setItems(FXCollections.observableArrayList(appointmentsForPatient));  // navigating the patient's appointments to appointmentTable
                    this.highlightPatientColumns = true;
                    resetPatientSelectionButton.setDisable(false);
                    appointmentPagination.setDisable(true); // there won't be pagination for one patient's appointments, since its irrational according to current business logic
                } catch (ServiceException se) {
                    Alert errorAlert = Alert.Templates.processFailed("Tamamlanmış Randevu Okuma",se.getMessage());
                    popUpAlert(errorAlert);
                }
            }

        });
        eventHandlerRemovers.add(()-> patientTable.setOnMouseClicked(null));
    }





    private void setupSearchBar() {

        final ToggleGroup searchToggleGroup = new ToggleGroup();
        nameRadioButton.toggleGroupProperty().set(searchToggleGroup);
        citizenRadioButton.toggleGroupProperty().set(searchToggleGroup);

        ChangeListener<Toggle> searchTypeListener = (obs, oldVal, newVal) -> {

            if (newVal == nameRadioButton) {
                searchMode = true;
                TextFormatterUtil.clearTextFormatter(searchField);
                searchField.setFloatingText("Ad/Soyada göre ara...");
            } else {
                searchMode = false;
                TextFormatterUtil.setNumericTextFormatter( searchField,11,true);
                searchField.setFloatingText("TCKN göre ara...");
            }
            searchField.clear();

        };
        searchToggleGroup.selectedToggleProperty().addListener(searchTypeListener);
        eventHandlerRemovers.add(() -> searchToggleGroup.selectedToggleProperty().removeListener(searchTypeListener));


        ChangeListener<String> searchListener = (observableValue, oldValue, newValue) -> {
            searchButton.setDisable(newValue.length() < 3);
            patientPagination.setDisable(true);
            patientTable.setItems(FXCollections.observableArrayList()); // clearing the patient table
        };

        searchField.textProperty().addListener(searchListener);
        eventHandlerRemovers.add(()-> searchField.textProperty().removeListener(searchListener));
    }





    private void setupAppointmentTable() {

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
        eventHandlerRemovers.add(()-> recordDateColumn.setCellFactory(null));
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
        eventHandlerRemovers.add(()-> scheduledDateColumn.setCellFactory(null));

        citizenNumberColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");
                } else {
                    if (HistoryController.this.highlightPatientColumns) {
                        getStyleClass().add("appointment-table-loaded-by-column");
                    }
                    setText(item.toString());
                }
            }
        });
        eventHandlerRemovers.add(()-> citizenNumberColumn.setCellFactory(null));

        fullNameColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isEmpty()) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");
                } else {
                    if (HistoryController.this.highlightPatientColumns) {
                        getStyleClass().add("appointment-table-loaded-by-column");
                    }
                    setText(item);
                }
            }
        });
        eventHandlerRemovers.add(()-> fullNameColumn.setCellFactory(null));

        phoneNumberColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");
                } else {
                    if (HistoryController.this.highlightPatientColumns) {
                        getStyleClass().add("appointment-table-loaded-by-column");
                    }
                    setText(TextFormatterUtil.formatPhoneNumber(item));
                }
            }
        });
        eventHandlerRemovers.add(()-> phoneNumberColumn.setCellFactory(null));

    }





    public void initializeWithAppointmentService() {

        setNotifiedAppointmentCount();
        updateAppointmentTable(1);
        patientPagination.setDisable(true);
        nameRadioButton.setSelected(true);
    }


    private void setNotifiedAppointmentCount() {
        try {
            this.notifiedAppointmentCount = appointmentService.getNumberOfAppointmentsByStatus(true);

            notifiedAppointmentsCountLabel.setText("Toplam Tamamlanan Randevu Sayısı: " + notifiedAppointmentCount);
            setupAppointmentPagination();

        } catch (ServiceException se) {
            Alert errorAlert = Alert.Templates.processFailed("Hasta Sayım", se.getMessage());
            popUpAlert(errorAlert);

        }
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
            patientPagination.setPageCount((int) Math.ceil((double) searchResultCount / ENTRIES_PER_PAGE_FOR_PATIENT_TABLE));
            patientPagination.setCurrentPageIndex(pageIndex);
            updatePatientTable(pageIndex+1, search);
        } else {
            updatePatientTable(-1,search);
        }

    }




    private void updatePatientTable(int pageIndex,String search) {

        if (pageIndex > 0) {
            try {
                List<PatientViewDTO> patientViewDTOS = patientService.search(pageIndex, ENTRIES_PER_PAGE_FOR_PATIENT_TABLE, search, searchMode);
                patientTable.setItems(FXCollections.observableList(patientViewDTOS));
                patientPagination.setDisable(false);
                appointmentPagination.setDisable(false);
            }catch (ServiceException se){
                Alert errorAlert = Alert.Templates.processFailed("Hasta Arama",se.getMessage());
                popUpAlert(errorAlert);
            }
        } else {
            patientTable.setItems(FXCollections.observableArrayList());
            patientPagination.setDisable(true);
        }
    }









    private void setupAppointmentPagination() {
        appointmentPagination.setDisable(false);
        appointmentPagination.setPageCount((int) Math.ceil((double) notifiedAppointmentCount / ENTRIES_PER_PAGE_FOR_APPOINTMENT_TABLE));
        appointmentPagination.setCurrentPageIndex(0);
    }



    private void updateAppointmentTable(int pageIndex) {
        try {
            List<AppointmentViewDTO> firstPage = appointmentService.getNotifiedAppointments(pageIndex, ENTRIES_PER_PAGE_FOR_APPOINTMENT_TABLE);
            appointmentTable.setItems(FXCollections.observableArrayList(firstPage));
        } catch (ServiceException | IllegalArgumentException e) {
            Alert errorAlert = Alert.Templates.processFailed("Randevu Okuma",e.getMessage());
            popUpAlert(errorAlert);
        }

    }












    @FXML
    private void deleteNotifiedAppointment() {

        AppointmentViewDTO selectedAppointment = appointmentTable.getSelectionModel().getSelectedItem();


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
            } catch (ServiceException | IllegalArgumentException ex) {
                Alert errorAlert = Alert.Templates.processFailed("Randevu Silme", ex.getMessage());
                popUpAlert(errorAlert);
            }
        }
    }





    @FXML
    private void handleSearch() {
        String search = searchField.getText();
        if(search.length() >= 3) {
            setupPatientPagination(search);
        }
    }




    @FXML
    private void handleReleasePatientSelection() {
        initializeWithAppointmentService();
        patientTable.getSelectionModel().clearSelection();
        searchField.clear();
        resetPatientSelectionButton.setDisable(true);
        this.highlightPatientColumns = false;
        appointmentTable.refresh();
    }




    @FXML
    private void handleGoAlteration() {

        AppointmentViewDTO appointmentViewDTO = appointmentTable.getSelectionModel().getSelectedItem();
        if (appointmentViewDTO == null) {
            Alert alert = Alert.Templates.selectionError("güncelleme","Randevu");
            popUpAlert(alert);
            return;
        }
        Stage currentStage = (Stage) appointmentTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.ALTERATION_PAGE, appointmentViewDTO);
    }

    @FXML
    private void handleGoInsertion() {

        Stage currentStage = (Stage) appointmentTable.getScene().getWindow();
        switchScene(currentStage,ViewFile.INSERTION_PAGE);

    }


    @FXML
    private void handleGoHomePage() {
        Stage currentStage = (Stage) appointmentTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.HOME_PAGE);
    }

    @Override
    protected void disposeEventHandlers() {
        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
    }
}

