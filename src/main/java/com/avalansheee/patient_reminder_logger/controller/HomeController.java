package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.aware.PatientServiceAware;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AlarmedAppointmentDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentViewDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.DailyCheckedAppointmentDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.UpcomingAppointmentDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.di.aware.AppointmentServiceAware;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.util.DateUtil;
import com.avalansheee.patient_reminder_logger.util.JavaFXUtil;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXRectangleToggleNode;
import io.github.palexdev.materialfx.effects.DepthLevel;
import io.github.palexdev.mfxresources.fonts.MFXFontIcon;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;


public class HomeController extends InteractiveController implements AppointmentServiceAware, PatientServiceAware {

    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox headerPane;


    @FXML private TableView<List<String>> calendarTable;
    @FXML private TableColumn<List<String>,String> mondayColumn;
    @FXML private TableColumn<List<String>,String> tuesdayColumn;
    @FXML private TableColumn<List<String>,String> wednesdayColumn;
    @FXML private TableColumn<List<String>,String> thursdayColumn;
    @FXML private TableColumn<List<String>,String> fridayColumn;
    @FXML private TableColumn<List<String>,String> saturdayColumn;
    @FXML private TableColumn<List<String>,String> sundayColumn;

    @FXML private TableView<AppointmentViewDTO> appointmentTable;
    @FXML private TableColumn<AppointmentViewDTO, LocalDate> recordDateColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> descriptionColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> fullNameColumn;
    @FXML private TableColumn<AppointmentViewDTO, Long> phoneNumberColumn;
    @FXML private TableColumn<AppointmentViewDTO, Long> citizenNumberColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> doctorNameColumn;
    @FXML private TableColumn<AppointmentViewDTO, String> implantBrandColumn;
    @FXML private TableColumn<AppointmentViewDTO, LocalDate> scheduledDateColumn;


    @FXML private TableView<UpcomingAppointmentDTO> upcomingAppointmentsTable;
    @FXML private TableColumn<UpcomingAppointmentDTO, Integer> upcomingDaysLeftColumn;
    @FXML private TableColumn<UpcomingAppointmentDTO, String> upcomingPatientNameColumn;
    @FXML private TableColumn<UpcomingAppointmentDTO, LocalDate> upcomingRecordDateColumn;

    @FXML private TableView<PatientViewDTO> patientTable;
    @FXML private TableColumn<PatientViewDTO,String> patientNameColumn;
    @FXML private TableColumn<PatientViewDTO,Long> patientCitizenNumberColumn;
    @FXML private TableColumn<PatientViewDTO,Void> patientDeleteColumn;

    @FXML private TableView<AlarmedAppointmentDTO> alarmedTable;
    @FXML private TableColumn<AlarmedAppointmentDTO,String> alarmedNameColumn;
    @FXML private TableColumn<AlarmedAppointmentDTO,String> alarmedDescriptionColumn;
    @FXML private TableColumn<AlarmedAppointmentDTO,Long> alarmedPhoneNumberColumn;
    @FXML private TableColumn<AlarmedAppointmentDTO,Long> alarmedDaysLeftColumn;
    @FXML private TableColumn<AlarmedAppointmentDTO,Void> alarmedUpdateColumn;

    @FXML private Label selectedDateLabel;
    @FXML private Label selectedPatientLabel;
    @FXML private Label monthLabel;
    @FXML private Label appointmentCountLabel;
    @FXML private Label patientCountLabel;

    @FXML private TextField searchField;
    @FXML private MFXButton searchButton;
    @FXML private MFXRectangleToggleNode searchModeToggle;
    @FXML private Pagination patientPagination;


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
        initializeWithPatientService();
    }



    private Boolean searchMode = true;
    private LocalDate selectedDate;
    private YearMonth displayedMonth;
    private Boolean highlightRecordDateColumn = true;
    private final HashMap<YearMonth,HashSet<Integer>> registeredDaysCache = new HashMap<>();
    private final Integer patientTableEntriesPerPage = 4;
    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();

    private final Integer daysToCheckForAlarmedAppointments = 10;


    @FXML
    public void initialize() {

        super.headerPane = headerPane;
        super.closeButton = closeButton;
        super.minimizeButton = minimizeButton;
        super.maximizeButton = maximizeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();

        selectedDate = LocalDate.now();
        displayedMonth = YearMonth.from(selectedDate);

        patientPagination.setMaxPageIndicatorCount(patientTableEntriesPerPage);

        ChangeListener<Number> patientPaginationListener = (_, _, newValue) ->
                updatePatientTable(newValue.intValue() + 1, searchField.getText());

        patientPagination.currentPageIndexProperty().addListener(patientPaginationListener);
        eventHandlerRemovers.add( () -> patientPagination.currentPageIndexProperty().removeListener(patientPaginationListener));


        setupAppointmentTable();
        setupUpcomingTable();
        setupPatientTable();
        setupAlarmedTable();
        setupCalendarColumns();
        setupCalendarCellFactory();

        ChangeListener<String> searchFieldListener = (_, _, newValue) -> {
            searchButton.setDisable(newValue.length() < 3);
            patientPagination.setDisable(true);
            patientTable.setItems(FXCollections.observableArrayList());
        };
        searchField.textProperty().addListener(searchFieldListener);
        eventHandlerRemovers.add( () -> searchField.textProperty().removeListener(searchFieldListener));

    }


    private void initializeWithAppointmentService() {

        Thread.startVirtualThread(() -> {

            try {
                // Submit all tasks concurrently on initialization of the page
                CompletableFuture<HashSet<Integer>> registeredDaysOfMonthFuture = CompletableFuture.supplyAsync(() ->
                        appointmentService.getRegisteredDaysOfTheMonthAsInteger(displayedMonth), Executors.newVirtualThreadPerTaskExecutor());

                registeredDaysOfMonthFuture.thenAccept(registeredDaysOfMonth -> {

                    registeredDaysCache.put(displayedMonth, registeredDaysOfMonth);

                    Platform.runLater(() -> {
                        List<List<String>> calendarData = generateCalendarData(displayedMonth);
                        calendarTable.setItems(FXCollections.observableArrayList(calendarData));
                        monthLabel.setText(DateUtil.formatMonthYearForTurkish(displayedMonth));
                        calendarTable.refresh();
                    });

                });



                CompletableFuture<List<AppointmentViewDTO>> appointmentsForDateFuture = CompletableFuture.supplyAsync(() ->
                        appointmentService.getAppointmentsForChosenRecordDate(selectedDate), Executors.newVirtualThreadPerTaskExecutor());

                appointmentsForDateFuture.thenAccept(appointmentsOnDate -> Platform.runLater(() -> adjustAppointmentTablesLineUp(appointmentsOnDate,null)));



                CompletableFuture<Long> alarmedCountFuture = CompletableFuture.supplyAsync(() ->
                        appointmentService.getNumberOfAppointmentsByStatus(false), Executors.newVirtualThreadPerTaskExecutor());

                alarmedCountFuture.thenAccept(alarmedCount -> Platform.runLater(() -> appointmentCountLabel.setText("Toplam Alarmlı Randevu Sayısı : " + alarmedCount)));



                CompletableFuture<DailyCheckedAppointmentDTO> dailyCheckedFuture = CompletableFuture.supplyAsync(() ->
                        appointmentService.getDailyAppointments(daysToCheckForAlarmedAppointments), Executors.newVirtualThreadPerTaskExecutor());

                dailyCheckedFuture.thenAccept(dailyDTOs -> Platform.runLater(() -> {
                    loadUpcomingTable(dailyDTOs.getUpcomingAppointmentDTOList());
                    loadAlarmedTable(dailyDTOs.getAlarmedAppointmentDTOList());
                }));

            } catch (ServiceException se) {
                Platform.runLater(() -> {
                    Alert errorAlert = Alert.Templates.processFailed("Ana Sayfa Yüklenme", se.getMessage());
                    popUpAlert(errorAlert);
                });
            }


        });

    }

    private void initializeWithPatientService() {
        Thread.startVirtualThread(this::setPatientCount);
    }


    private void refreshPage() {

        registeredDaysCache.clear();
        initializeWithAppointmentService();
        initializeWithPatientService();
        searchField.clear();

        searchMode = true;
        calendarTable.refresh();
    }



    private List<List<String>> generateCalendarData(YearMonth selectedMonth) {

        int daysInMonth = selectedMonth.lengthOfMonth();
        int firstDayOfWeek = selectedMonth.atDay(1).getDayOfWeek().getValue();

        List<List<String>> data = new ArrayList<>();
        List<String> week = new ArrayList<>();
        int day = 1;

        for (int i = 1; i <= 42; i++) {
            if (i >= firstDayOfWeek && day <= daysInMonth) {
                week.add(String.valueOf(day));
                day++;
            } else {
                week.add("");
            }
            if (i % 7 == 0) {
                data.add(new ArrayList<>(week));
                week.clear();
            }
        }
        return data;
    }




    private void setupCalendarColumns() {
        TableColumn<List<String>, String>[] columns = new TableColumn[]{
                mondayColumn, tuesdayColumn, wednesdayColumn,
                thursdayColumn, fridayColumn, saturdayColumn, sundayColumn
        };
        for (int i = 0; i < columns.length; i++) {
            final int dayIndex = i;
            columns[i].setCellValueFactory(cellData ->
                    new SimpleStringProperty(cellData.getValue().get(dayIndex))
            );
            eventHandlerRemovers.add( ()-> columns[dayIndex].setCellValueFactory(null) );
        }
    }




    private void setupCalendarCellFactory() {
        TableColumn<List<String>, String>[] columns = new TableColumn[]{
                mondayColumn, tuesdayColumn, wednesdayColumn,
                thursdayColumn, fridayColumn, saturdayColumn, sundayColumn
        };
        for (TableColumn<List<String>, String> column : columns) {

            column.setCellFactory(_ -> new TableCell<>() {

                @Override
                protected void updateItem(String item, boolean empty) {

                    super.updateItem(item, empty);
                    if (empty || item == null || item.isEmpty()) {
                        setText(null);
                        setStyle("");
                        setOnMouseClicked(null);
                    } else {
                        setText(item);
                        int dayNum;
                        try {
                            dayNum = Integer.parseInt(item);
                        } catch (NumberFormatException nfe) {
                            setStyle("");
                            return;
                        }

                        LocalDate cellDate;
                        try {
                            cellDate = displayedMonth.atDay(dayNum);
                        } catch (Exception e) {
                            setStyle("");
                            return;
                        }

                        boolean isRegistered = false;

                        if (registeredDaysCache.get(YearMonth.from(cellDate)) != null) {
                            isRegistered = registeredDaysCache.get(YearMonth.from(cellDate)).contains(dayNum);
                        }

                        boolean isSelected = selectedDate != null && selectedDate.equals(cellDate);

                        setStyle(getCellStyle(isRegistered, isSelected));

                        setOnMouseClicked(_ -> {
                            searchField.clear();
                            alarmedTable.getSelectionModel().clearSelection();
                            upcomingAppointmentsTable.getSelectionModel().clearSelection();
                            handleDayCellClick(cellDate);
                        });
                        eventHandlerRemovers.add( ()->this.setOnMouseClicked(null));
                    }
                }
            });
            eventHandlerRemovers.add( ()->column.setCellFactory(null));
        }
    }


    private String getCellStyle(boolean isRegistered, boolean isSelected) {
        if (isSelected) {
            return "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, midnightblue, transparent ); -fx-text-fill: white; -fx-font-weight: 900; -fx-font-size: 13px;";
        }
        if (isRegistered) {
            return "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, deeppink, transparent); -fx-text-fill: white;";
        }
        return "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, #D0C9FF, transparent); -fx-text-fill: black;";
    }


    private void updateCalendar(YearMonth newDisplayedMonth) {

        List<List<String>> calendarData = generateCalendarData(newDisplayedMonth);

        if (!registeredDaysCache.containsKey(newDisplayedMonth)) {
            try {
                HashSet<Integer> registeredDays = appointmentService.getRegisteredDaysOfTheMonthAsInteger(newDisplayedMonth);
                registeredDaysCache.put(newDisplayedMonth, registeredDays);
            } catch (ServiceException se) {
                Alert errorAlert = Alert.Templates.processFailed("Takvim Güncelleme", se.getMessage());
                popUpAlert(errorAlert);
            }
        }

        ObservableList<List<String>> data = FXCollections.observableArrayList(calendarData);
        calendarTable.setItems(data);
        monthLabel.setText(DateUtil.formatMonthYearForTurkish(newDisplayedMonth));

        this.displayedMonth = newDisplayedMonth;
        calendarTable.refresh(); // forces updateItem to apply CSS styles

    }


    private void handleDayCellClick(LocalDate navigateToDate) {
        if (navigateToDate != null) {
            selectedDate = navigateToDate;
            loadAppointmentsTableByDate(selectedDate);
            YearMonth displayedMonth = YearMonth.from(selectedDate);
            updateCalendar(displayedMonth);
        }
    }




    private void setupAppointmentTable() {

        fullNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        citizenNumberColumn.setCellValueFactory(new PropertyValueFactory<>("citizenNumber"));
        phoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("phoneNumber"));

        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        recordDateColumn.setCellValueFactory(new PropertyValueFactory<>("recordDate"));
        doctorNameColumn.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        implantBrandColumn.setCellValueFactory(new PropertyValueFactory<>("implantBrand"));
        scheduledDateColumn.setCellValueFactory(new PropertyValueFactory<>("scheduledDate"));


        recordDateColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");

                } else {
                    if (HomeController.this.highlightRecordDateColumn) {
                        getStyleClass().add("appointment-table-loaded-by-column");
                    }
                    setText(DateUtil.formatDate(item));
                }
            }
        });
        eventHandlerRemovers.add( ()-> recordDateColumn.setCellFactory(null));

        citizenNumberColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");
                } else {
                    if (!HomeController.this.highlightRecordDateColumn) {  // if not highlight by recordDate, highlight by patient related columns
                        getStyleClass().add("appointment-table-loaded-by-column");
                    }
                    setText(item.toString());
                }
            }
        });
        eventHandlerRemovers.add( ()-> citizenNumberColumn.setCellFactory(null));

        fullNameColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isEmpty()) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");
                } else {
                    if (!HomeController.this.highlightRecordDateColumn) {
                        getStyleClass().add("appointment-table-loaded-by-column");
                    }
                    setText(item);
                }
            }
        });
        eventHandlerRemovers.add( ()-> fullNameColumn.setCellFactory(null));

        phoneNumberColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");
                } else {
                    if (!HomeController.this.highlightRecordDateColumn) {
                        getStyleClass().add("appointment-table-loaded-by-column");
                    }
                    setText(JavaFXUtil.formatPhoneNumber(item));
                }
            }
        });
        eventHandlerRemovers.add( ()-> phoneNumberColumn.setCellFactory(null));



        scheduledDateColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateUtil.formatDate(item));
            }
        });
        eventHandlerRemovers.add( ()-> scheduledDateColumn.setCellFactory(null));

    }


    private void setupUpcomingTable() {

        Tooltip tooltip = new Tooltip();
        tooltip.setText("Randevu detaylarını görüntülemek için randevuya tıklayın.");
        tooltip.setShowDelay(Duration.seconds(0.7));
        tooltip.setShowDuration(Duration.seconds(4));
        upcomingAppointmentsTable.setTooltip(tooltip);

        upcomingPatientNameColumn.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        upcomingDaysLeftColumn.setCellValueFactory(new PropertyValueFactory<>("daysLeft"));

        upcomingAppointmentsTable.setOnMouseClicked(_ -> {
            try {
                UpcomingAppointmentDTO upcomingAppointmentDTO = upcomingAppointmentsTable.getSelectionModel().getSelectedItem();
                handleDayCellClick(upcomingAppointmentDTO.getRecordDate());
                handleAppointmentCellClick(upcomingAppointmentDTO.getAppointmentId());
            } catch (Exception e) {
                return;
            }

            searchField.clear();
            alarmedTable.getSelectionModel().clearSelection();
        });
        eventHandlerRemovers.add( () -> upcomingAppointmentsTable.setOnMouseClicked(null));

    }

    private void loadUpcomingTable(List<UpcomingAppointmentDTO> upcomingAppointmentDTOS) {
        upcomingAppointmentsTable.setItems(FXCollections.observableArrayList(upcomingAppointmentDTOS));
    }

    private void setupPatientTable() {

        Tooltip tooltip = new Tooltip();
        tooltip.setText("Hastaya ait randevuları görüntülemek için hastaya tıklayınız.");
        tooltip.setShowDelay(Duration.seconds(0.7));
        tooltip.setShowDuration(Duration.seconds(4));
        patientTable.setTooltip(tooltip);

        patientNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        patientNameColumn.setCellFactory(_ -> new TableCell<>() {
            private final MFXFontIcon userIcon =
                    new MFXFontIcon("fas-user", 13.0);
            private final Label nameLabel = new Label();
            private final HBox hbox = new HBox(5, userIcon, nameLabel);

            {
                userIcon.getStyleClass().add("user-icon");
                nameLabel.getStyleClass().add("data-label");
                hbox.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                } else {
                    nameLabel.setText(item);
                    setGraphic(hbox);
                }
            }
        });
        eventHandlerRemovers.add( ()->patientNameColumn.setCellFactory(null));


        patientCitizenNumberColumn.setCellValueFactory(new PropertyValueFactory<>("citizenNumber"));

        patientDeleteColumn.setCellFactory(_ -> new TableCell<>() {
            private final MFXButton deletePatientButton = new MFXButton("Sil");

            {
                deletePatientButton.getStyleClass().clear();
                deletePatientButton.getStyleClass().add("delete-patient-button");
                deletePatientButton.setDepthLevel(DepthLevel.LEVEL3);

                deletePatientButton.setOnAction(_ -> {

                    PatientViewDTO patient = getTableView().getItems().get(getIndex());
                    Alert confirmationAlert = Alert.Templates.deleteConfirmation("Hasta",
                            patient.getFullName() + " adlı hastayı ve bu hastaya ait tüm randevular silinecek, emin misiniz?");

                    if(popUpAlert(confirmationAlert)) {
                        try {
                            patientService.deletePatient(patient.getCitizenNumber());
                            Alert succeedAlert = Alert.Templates.processSucceed("Hasta Silme",
                                    patient.getFullName() + " adlı hasta başarıyla silindi.");
                            popUpAlert(succeedAlert);

                            refreshPage();
                        } catch (ServiceException se) {
                            Alert errorAlert = Alert.Templates.processFailed("Hasta Silme", se.getMessage());
                            popUpAlert(errorAlert);
                        }
                    }

                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deletePatientButton);
                }
            }
        });
        eventHandlerRemovers.add( ()->patientDeleteColumn.setCellFactory(null));

        patientTable.setOnMouseClicked(_ -> {
            PatientViewDTO selectedPatientDto = patientTable.getSelectionModel().getSelectedItem();
            if(selectedPatientDto != null) {
                upcomingAppointmentsTable.getSelectionModel().clearSelection();
                alarmedTable.getSelectionModel().clearSelection();
                handleDayCellClick(null);
                loadAppointmentsTableByPatient(selectedPatientDto);
            }
        });
        eventHandlerRemovers.add( ()->patientTable.setOnMouseClicked(null));
    }



    @FXML
    private void handleSearchModeToggle() {
        this.searchMode = !searchMode;
        String styleString = searchMode ? "-fx-background-color: #6495ED;" :  "-fx-background-color: #5D3FD3;";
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

    @FXML
    private void handleSearch() {
        String search = searchField.getText();
        if(search.length() >= 3) {
            setupPatientPagination(search);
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
        if (searchResultCount > 0) {
            patientPagination.setPageCount((int) Math.ceil((double) searchResultCount / patientTableEntriesPerPage));
            patientPagination.setCurrentPageIndex(pageIndex);
            updatePatientTable(pageIndex+1, search);
        } else {
            updatePatientTable(-1,search);
        }

    }


    private void updatePatientTable(int pageIndex,String search) {
        if (pageIndex > 0) {
            try {
                List<PatientViewDTO> patientViewDTOS = patientService.search(pageIndex, patientTableEntriesPerPage, search, searchMode);
                patientTable.setItems(FXCollections.observableList(patientViewDTOS));
                patientPagination.setDisable(false);
            } catch (ServiceException se) {
                Alert errorAlert = Alert.Templates.processFailed("Hasta Arama",se.getMessage());
                popUpAlert(errorAlert);
            }

        } else {
            patientTable.setItems(FXCollections.observableArrayList());
            patientPagination.setDisable(true);
        }
    }



    private void setupAlarmedTable() {

        alarmedNameColumn.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        alarmedDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        alarmedPhoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("patientPhoneNumber"));
        alarmedDaysLeftColumn.setCellValueFactory(new PropertyValueFactory<>("daysLeft"));

        alarmedPhoneNumberColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");
                } else {
                    setText(JavaFXUtil.formatPhoneNumber(item));
                }
            }
        });
        eventHandlerRemovers.add( ()->alarmedPhoneNumberColumn.setCellFactory(null));


        alarmedDaysLeftColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.toString().isEmpty()) {
                    setOnMouseClicked(null);
                } else {
                    if (item == 0L) {
                        setText("Bugün");
                        setStyle("-fx-background-color: radial-gradient(focus-distance 0%, center 50% 50%, radius 78%, red, transparent); -fx-text-fill: white;");
                    } else if (item == -1L) {
                        setText("Dün");
                        setStyle("-fx-background-color: radial-gradient(focus-distance 0%, center 50% 50%, radius 78%, hotpink, transparent); -fx-text-fill: white;");
                    } else {
                        setText(-item + " gün önce!");
                        setStyle("-fx-background-color: radial-gradient(focus-distance 0%, center 50% 50%, radius 78%, purple, transparent); -fx-text-fill: white;");
                    }
                }
            }
        });
        eventHandlerRemovers.add( ()->alarmedDaysLeftColumn.setCellFactory(null));

        alarmedUpdateColumn.setCellFactory(_ -> new TableCell<>() {
            private final MFXButton updateButton = new MFXButton("Güncelle");

            {
                updateButton.getStyleClass().clear();
                updateButton.getStyleClass().add("update-alarmed-button");
                updateButton.setDepthLevel(DepthLevel.LEVEL3);

                updateButton.setOnAction(_ -> {

                    AlarmedAppointmentDTO alarmedDTO = getTableView().getItems().get(getIndex());
                    try {
                        AppointmentViewDTO appointmentViewDTO = appointmentService.getAppointmentDetails(alarmedDTO.getAppointmentId());
                        Stage currentStage = (Stage) updateButton.getScene().getWindow();
                        switchScene(currentStage, ViewFile.ALTERATION_PAGE, appointmentViewDTO);
                    } catch (ServiceException se) {
                        Alert errorAlert = Alert.Templates.processFailed("Güncelleme sayfasına yönlendirme", se.getMessage());
                        popUpAlert(errorAlert);
                    }

                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(updateButton);
                }
            }
        });

        eventHandlerRemovers.add(()->alarmedUpdateColumn.setCellFactory(null));

        alarmedTable.setOnMouseClicked(_ -> {

            AlarmedAppointmentDTO alarmedDTO = alarmedTable.getSelectionModel().getSelectedItem();
            if(alarmedDTO != null) {
                searchField.clear();
                upcomingAppointmentsTable.getSelectionModel().clearSelection();
                handleDayCellClick(alarmedDTO.getRecordDate());
                handleAppointmentCellClick(alarmedDTO.getAppointmentId());
            }
        });
        eventHandlerRemovers.add( ()->alarmedTable.setOnMouseClicked(null));

    }


    private void handleAppointmentCellClick(int appointmentId) {

        Platform.runLater(()-> {
            ObservableList<AppointmentViewDTO> appointments = appointmentTable.getItems();
            for (int i = 0; i < appointments.size(); i++) {
                AppointmentViewDTO appointment = appointments.get(i);
                if (appointment.getId() == appointmentId) {
                    appointmentTable.getSelectionModel().select(i);
                    break;
                }
            }
        });
    }

    private void loadAlarmedTable(List<AlarmedAppointmentDTO> alarmedAppointmentDTOS) {
        alarmedTable.setItems(FXCollections.observableArrayList(alarmedAppointmentDTOS));

        if(!alarmedAppointmentDTOS.isEmpty()) {
            StringBuilder contentMsg   = new StringBuilder();
            contentMsg.append("Aşağıdaki hastaların;").append("\n");
            HashMap<String,Integer> distinctPatients = new HashMap<>();
            int appointmentCount = 0;

            for(AlarmedAppointmentDTO alarmed :  alarmedAppointmentDTOS) {

                if (!distinctPatients.containsKey(alarmed.getPatientName())) {
                    appointmentCount = 1;

                } else {
                    appointmentCount++;
                }
                distinctPatients.put(alarmed.getPatientName(),appointmentCount);

            }

            for(String patientName : distinctPatients.keySet()) {
                contentMsg.append(patientName).append(": ").append(distinctPatients.get(patientName)).append(" randevusu").append("\n");
            }

            contentMsg.append("bulunmaktadır.").append("\n").append("\n").append("Lütfen en kısa süre içinde bu hastalara haber veriniz.");



                Alert warnAlert = new Alert.Builder(AlertType.WARNING)
                        .title("Alarm")
                        .header("Bilgilendirmeniz gereken hastalar var.")
                        .content(contentMsg.toString())
                        .build();
            popUpAlert(warnAlert);
        }
    }


    @FXML
    private void handleDeleteAppointment() {
        AppointmentViewDTO selectedAppointment = appointmentTable.getSelectionModel().getSelectedItem();

        if (selectedAppointment == null) {
            Alert selectionErrorAlert = Alert.Templates.selectionError("silme", "Randevu");
            popUpAlert(selectionErrorAlert);
            return;
        }

        Alert confirmationAlert = Alert.Templates.deleteConfirmation("Randevu",
                selectedAppointment.getFullName() + " adlı hastanın randevusunu silmek istediğinize emin misiniz?");

        if (popUpAlert(confirmationAlert)) {
            try {
                appointmentService.deleteAppointment(selectedAppointment.getId());
                Alert succeedAlert = Alert.Templates.processSucceed("Silme",
                        selectedAppointment.getFullName() + " adlı hastanın randevusu başarıyla silindi.");
                if (registeredDaysCache.containsKey(YearMonth.from(selectedAppointment.getRecordDate()))) {
                    registeredDaysCache.get(YearMonth.from(selectedAppointment.getRecordDate())).clear(); // will sync cache data to current, in case of associated date has 1 appointment that date
                }
                popUpAlert(succeedAlert);
            } catch (ServiceException se) {
                Alert errorAlert = Alert.Templates.processFailed("Silme İşlemi", se.getMessage());
                popUpAlert(errorAlert);
                return;
            }
            refreshPage();
        }

    }




    private void loadAppointmentsTableByDate(LocalDate navigateToDate) {
        if (navigateToDate == null) {
            appointmentTable.setItems(null);
            return;
        }

        List<AppointmentViewDTO> appointmentsForDate = null;
        try {
            appointmentsForDate = appointmentService.getAppointmentsForChosenRecordDate(navigateToDate);
        } catch (ServiceException se) {
            Alert errorAlert = Alert.Templates.processFailed("Randevuların Yüklenmesi", se.getMessage());
            popUpAlert(errorAlert);
        }
        adjustAppointmentTablesLineUp(appointmentsForDate,null);
    }



    private void loadAppointmentsTableByPatient(PatientViewDTO patientViewDTO) {

        List<AppointmentViewDTO> appointmentsForPatient = null;

        try {
            appointmentsForPatient = appointmentService.getAppointmentsForPatient(patientViewDTO.getCitizenNumber(),false);

        }catch (ServiceException se){
            Alert errorAlert = Alert.Templates.processFailed("Randevuların Yüklenmesi", se.getMessage());
            popUpAlert(errorAlert);
        }
        adjustAppointmentTablesLineUp(appointmentsForPatient , patientViewDTO.getFullName());
    }

    private void adjustAppointmentTablesLineUp(List<AppointmentViewDTO> appointmentsToDisplay, String patientName) {

        appointmentTable.setItems(FXCollections.observableArrayList(appointmentsToDisplay));

        if (patientName != null) {

            this.highlightRecordDateColumn = false;

            selectedDateLabel.setText("Seçili Gün: -------------");
            selectedDateLabel.getStyleClass().clear();
            selectedDateLabel.getStyleClass().add("normalize-indicator-label");

            selectedPatientLabel.setText("Seçili Hasta: " + patientName);
            selectedPatientLabel.getStyleClass().clear();
            selectedPatientLabel.getStyleClass().add("highlight-indicator-label");
        } else {

            this.highlightRecordDateColumn = true;

            selectedDateLabel.setText("Seçili Gün:  " + DateUtil.formatDateWithText(selectedDate));
            selectedDateLabel.getStyleClass().clear();
            selectedDateLabel.getStyleClass().add("highlight-indicator-label");

            selectedPatientLabel.setText("Seçili Hasta: -------------");
            selectedPatientLabel.getStyleClass().clear();
            selectedPatientLabel.getStyleClass().add("normalize-indicator-label");
        }

        appointmentTable.refresh();
    }


    private void setPatientCount() {
            try {
                long patientCount = patientService.getNumberOfPatients();
                Platform.runLater(() -> patientCountLabel.setText("Toplam Hasta Sayısı : " + patientCount));
            }catch (ServiceException se){
                Platform.runLater(() -> {
                    Alert errorAlert = Alert.Templates.processFailed("Hasta Sayısı Alma", se.getMessage());
                    popUpAlert(errorAlert);
                });
            }
    }



    @FXML
    private void handleNavigateNextMonth(ActionEvent event) {
        updateCalendar(displayedMonth.plusMonths(1));
    }

    @FXML
    private void handleNavigatePreviousMonth(ActionEvent event) {
        updateCalendar(displayedMonth.minusMonths(1));
    }

    @FXML
    private void handleGoInsertion(){
        Stage currentStage = (Stage) headerPane.getScene().getWindow();
        switchScene(currentStage, ViewFile.INSERTION_PAGE);
    }

    @FXML
    private void handleGoAlteration() {
        AppointmentViewDTO appointmentViewDTO = appointmentTable.getSelectionModel().getSelectedItem();
        if (appointmentViewDTO == null) {
            Alert errorAlert = Alert.Templates.selectionError("güncelleme","Randevu");
            popUpAlert(errorAlert);
            return;
        }

        Stage currentStage = (Stage) appointmentTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.ALTERATION_PAGE,appointmentViewDTO);
    }


    @FXML
    private void handleGoHistory(){
        Stage currentStage = (Stage) appointmentTable.getScene().getWindow();
        switchScene(currentStage, ViewFile.HISTORY_PAGE);
    }


    @FXML
    private void handleGoAdminPanel(ActionEvent event) {
        Stage currentStage = (Stage) appointmentTable.getScene().getWindow();
        switchScene(currentStage,ViewFile.ADMIN_PANEL_PAGE);
    }


    @FXML
    private void handleLogout(ActionEvent event) {
        Stage currentStage = (Stage) headerPane.getScene().getWindow();
        switchScene(currentStage,ViewFile.LOGIN_PAGE);
    }

    @Override
    protected void disposeEventHandlers() {
        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
        nullifyControllerFields();
    }


}
