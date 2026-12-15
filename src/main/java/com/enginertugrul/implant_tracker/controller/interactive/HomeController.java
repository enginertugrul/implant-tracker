package com.enginertugrul.implant_tracker.controller.interactive;

import com.enginertugrul.implant_tracker.di.InjectService;
import com.enginertugrul.implant_tracker.enums.ViewFile;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.ui.alert.Alert;
import com.enginertugrul.implant_tracker.model.dto.appointment.AlarmedAppointmentDTO;
import com.enginertugrul.implant_tracker.model.dto.appointment.AppointmentViewDTO;
import com.enginertugrul.implant_tracker.model.dto.appointment.UpcomingAppointmentDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO;
import com.enginertugrul.implant_tracker.service.appointment.IAppointmentService;
import com.enginertugrul.implant_tracker.service.patient.IPatientService;
import com.enginertugrul.implant_tracker.ui.alert.AlertType;
import com.enginertugrul.implant_tracker.util.BackgroundExecutor;
import com.enginertugrul.implant_tracker.util.DateUtil;
import com.enginertugrul.implant_tracker.ui.util.TextFormatterUtil;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXRadioButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import io.github.palexdev.materialfx.effects.DepthLevel;
import io.github.palexdev.mfxresources.fonts.MFXFontIcon;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;


public class HomeController extends InteractiveController {

    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBarButton;
    @FXML private MFXButton toTrayButton;
    @FXML private HBox titlePane;

    @FXML private BorderPane mainPane;

    @FXML private MFXButton prevMonthButton;
    @FXML private Label monthLabel;
    @FXML private MFXButton nextMonthButton;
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
    @FXML private TableColumn<UpcomingAppointmentDTO, Short> upcomingDaysLeftColumn;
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
    @FXML private TableColumn<AlarmedAppointmentDTO,Short> alarmedDaysLeftColumn;
    @FXML private TableColumn<AlarmedAppointmentDTO,Void> alarmedUpdateColumn;

    @FXML private MFXButton goInsertionButton;
    @FXML private MFXButton goAlterationButton;
    @FXML private MFXButton deleteAppointmentButton;
    @FXML private MFXButton goHistoryButton;
    @FXML private MFXButton goAdminPanelButton;
    @FXML private MFXButton logOutButton;

    @FXML private Label selectedDateLabel;
    @FXML private Label selectedPatientLabel;
    @FXML private Label appointmentCountLabel;
    @FXML private Label patientCountLabel;

    @FXML private MFXRadioButton nameRadioButton;
    @FXML private MFXRadioButton citizenRadioButton;
    @FXML private MFXTextField searchField;
    @FXML private MFXButton searchButton;
    @FXML private Pagination patientPagination;

    @InjectService
    private IAppointmentService appointmentService;

    @InjectService
    private IPatientService patientService;


    private Boolean searchMode = true;
    private LocalDate selectedDate;
    private YearMonth displayedMonth;
    private Boolean highlightRecordDateColumn = true;
    private final ConcurrentHashMap<YearMonth,HashSet<Integer>> registeredDaysCache = new ConcurrentHashMap<>();
    private final Integer ENTRIES_PER_PAGE_FOR_PATIENT_TABLE = 4;
    private LocalDate remindersDate;
    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();

    private final Integer SPAN_OF_APPOINTMENTS_REMINDER = 10;


    @FXML
    public void initialize() {


        curveEdgesOnRegion(mainPane, 25 ,20);
        enableWindowDraggingOnPane(titlePane);
        enableHideToTrayOnButton(toTrayButton);
        enableToTaskBarOnButton(toTaskBarButton);
        enableResizeWindowOnButtons(minimizeButton, maximizeButton);
        enableCloseOnButton(closeButton);

        selectedDate = LocalDate.now();
        displayedMonth = YearMonth.from(selectedDate);


        Timeline dateChangeCheck = new Timeline(new KeyFrame(Duration.minutes(1), e -> reloadIfDateChanged()));
        dateChangeCheck.setCycleCount(Animation.INDEFINITE);
        dateChangeCheck.play();
        eventHandlerRemovers.add(dateChangeCheck::stop);

        patientPagination.setMaxPageIndicatorCount(ENTRIES_PER_PAGE_FOR_PATIENT_TABLE);

        ChangeListener<Number> patientPaginationListener = (observableValue, oldValue, newValue) -> {
            int pageIndex = newValue.intValue() + 1;
            updatePatientTable(pageIndex, searchField.getText());
        };

        patientPagination.currentPageIndexProperty().addListener(patientPaginationListener);
        eventHandlerRemovers.add( () -> patientPagination.currentPageIndexProperty().removeListener(patientPaginationListener));


        setupAppointmentTable();
        setupUpcomingTable();
        setupPatientTable();
        setupAlarmedTable();
        setupCalendarColumns();
        setupCalendarCellFactory();
        setupSearchBar();



        Platform.runLater(() -> {
            initializeWithAppointmentService();
            initializeWithPatientService();
        });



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


        recordDateColumn.setCellFactory(column -> new TableCell<>() {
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

        citizenNumberColumn.setCellFactory(column -> new TableCell<>() {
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

        fullNameColumn.setCellFactory(column -> new TableCell<>() {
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

        phoneNumberColumn.setCellFactory(column -> new TableCell<>() {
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
                    setText(TextFormatterUtil.formatPhoneNumber(item));
                }
            }
        });
        eventHandlerRemovers.add( ()-> phoneNumberColumn.setCellFactory(null));



        scheduledDateColumn.setCellFactory(column -> new TableCell<>() {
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

        upcomingAppointmentsTable.setOnMouseClicked(event -> {
            try {
                UpcomingAppointmentDTO dto = upcomingAppointmentsTable.getSelectionModel().getSelectedItem();
                handleDayCellClick(dto.getRecordDate())
                        .thenRun( () -> handleAppointmentCellClick(dto.getAppointmentId()) );
            } catch (Exception e) {
                return;
            }

            searchField.clear();
            alarmedTable.getSelectionModel().clearSelection();
        });
        eventHandlerRemovers.add( () -> upcomingAppointmentsTable.setOnMouseClicked(null));

    }


    private CompletableFuture<Void> handleDayCellClick(LocalDate navigateToDate) {
        if (navigateToDate != null) {
            selectedDate = navigateToDate;
            CompletableFuture<Void> future = loadAppointmentsTableByDate(selectedDate);
            YearMonth displayedMonth = YearMonth.from(selectedDate);
            updateCalendar(displayedMonth);
            appointmentTable.refresh();
            return future;
        }
        return CompletableFuture.completedFuture(null);
    }




    private CompletableFuture<Void> loadAppointmentsTableByDate(LocalDate navigateToDate) {
        if (navigateToDate == null) {
            appointmentTable.setItems(null);
            return CompletableFuture.completedFuture(null);
        }

        adjustDateLabel();

        return CompletableFuture.supplyAsync(() ->
                        appointmentService.getAppointmentsForChosenRecordDate(navigateToDate), BackgroundExecutor.get())
                .thenAccept(appointmentsForDate -> Platform.runLater(() -> appointmentTable.setItems(FXCollections.observableArrayList(appointmentsForDate))))
                .exceptionally(ex -> handleAsyncError(ex, "Randevuların Yüklenmesi"));
    }




    private Void handleAsyncError(Throwable ex , String processName) {

        Platform.runLater( ()-> {
            Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
            Alert errorAlert = Alert.Templates.processFailed(processName, cause.getMessage());
            popUpAlert(errorAlert);
        });
        return null;
    }




    private void updateCalendar(YearMonth newDisplayedMonth) {
        if (!registeredDaysCache.containsKey(newDisplayedMonth)) {

            CompletableFuture.supplyAsync(() -> appointmentService.getRegisteredDaysOfTheMonthAsInteger(newDisplayedMonth), BackgroundExecutor.get())
                    .thenAccept(registeredDays -> Platform.runLater(() -> {

                        registeredDaysCache.put(newDisplayedMonth, registeredDays);
                        renderCalendar(newDisplayedMonth);
                    }))
                    .exceptionally(ex -> handleAsyncError(ex, "Takvim Güncelleme"));
        } else {
            renderCalendar(newDisplayedMonth);
        }
    }

    private void renderCalendar(YearMonth month) {
        List<List<String>> calendarData = generateCalendarData(month);
        ObservableList<List<String>> data = FXCollections.observableArrayList(calendarData);
        calendarTable.setItems(data);
        monthLabel.setText(DateUtil.formatMonthYearForTurkish(month));
        this.displayedMonth = month;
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




    private void adjustDateLabel() {
        this.highlightRecordDateColumn = true;
        selectedPatientLabel.setText("Seçili Hasta: -------------");
        selectedPatientLabel.setOpacity(0.5);
        selectedDateLabel.setText("Seçili Gün:  " + DateUtil.formatDateWithText(selectedDate));
        selectedDateLabel.setOpacity(1);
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











    private void setupPatientTable() {

        Tooltip tooltip = new Tooltip();
        tooltip.setText("Hastaya ait randevuları görüntülemek için hastaya tıklayınız.");
        tooltip.setShowDelay(Duration.seconds(0.7));
        tooltip.setShowDuration(Duration.seconds(4));
        patientTable.setTooltip(tooltip);

        patientNameColumn.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        patientNameColumn.setCellFactory(column -> new TableCell<>() {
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

        patientDeleteColumn.setCellFactory(column -> new TableCell<>() {
            private final MFXButton deletePatientButton = new MFXButton("Sil");

            {
                deletePatientButton.getStyleClass().clear();
                deletePatientButton.getStyleClass().add("delete-patient-button");
                deletePatientButton.setDepthLevel(DepthLevel.LEVEL3);

                deletePatientButton.setOnAction(e -> {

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
                        } catch (IllegalArgumentException | ServiceException ex) {
                            Alert errorAlert = Alert.Templates.processFailed("Hasta Silme", ex.getMessage());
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

        patientTable.setOnMouseClicked(e -> {
            PatientViewDTO selectedPatientDto = patientTable.getSelectionModel().getSelectedItem();
            if(selectedPatientDto != null) {
                upcomingAppointmentsTable.getSelectionModel().clearSelection();
                alarmedTable.getSelectionModel().clearSelection();
                handlePatientCellClick(selectedPatientDto);
            }
        });
        eventHandlerRemovers.add( ()->patientTable.setOnMouseClicked(null));
    }



    private void refreshPage() {

        registeredDaysCache.clear();
        initializeWithAppointmentService();
        initializeWithPatientService();
        searchField.clear();

        searchMode = true;
        calendarTable.refresh();
    }



    private void reloadIfDateChanged() {
        if (!LocalDate.now().equals(remindersDate)) {
            selectedDate = LocalDate.now();
            displayedMonth = YearMonth.from(selectedDate);
            refreshPage();
        }
    }


    private void handlePatientCellClick(PatientViewDTO selectedPatientDto) {
        selectedDate = null;
        calendarTable.refresh();
        loadAppointmentsTableByPatient(selectedPatientDto);
        adjustPatientLabel(selectedPatientDto.getFullName());
        appointmentTable.refresh();
    }



    private void loadAppointmentsTableByPatient(PatientViewDTO patientViewDTO) {
        try {
            List<AppointmentViewDTO> appointmentsForPatient = appointmentService.getAppointmentsForPatient(patientViewDTO.getCitizenNumber(),false);
            appointmentTable.setItems(FXCollections.observableArrayList(appointmentsForPatient));
        }catch (ServiceException se){
            Alert errorAlert = Alert.Templates.processFailed("Randevuların Yüklenmesi", se.getMessage());
            popUpAlert(errorAlert);
        }
    }





    private void adjustPatientLabel(String patientName) {
        this.highlightRecordDateColumn = false;
        selectedDateLabel.setText("Seçili Gün: -------------");
        selectedDateLabel.setOpacity(0.5);
        selectedPatientLabel.setText("Seçili Hasta: " + patientName);
        selectedPatientLabel.setOpacity(1);
    }




    private void setupAlarmedTable() {

        alarmedNameColumn.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        alarmedDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        alarmedPhoneNumberColumn.setCellValueFactory(new PropertyValueFactory<>("patientPhoneNumber"));
        alarmedDaysLeftColumn.setCellValueFactory(new PropertyValueFactory<>("daysLeft"));

        alarmedPhoneNumberColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Long item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    getStyleClass().remove("appointment-table-loaded-by-column");
                } else {
                    setText(TextFormatterUtil.formatPhoneNumber(item));
                }
            }
        });
        eventHandlerRemovers.add( ()->alarmedPhoneNumberColumn.setCellFactory(null));


        alarmedDaysLeftColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Short item, boolean empty) {
                super.updateItem(item, empty);

                getStyleClass().removeAll("alarmed-today", "alarmed-yesterday", "alarmed-older");

                if (empty || item == null) {
                    setText(null);
                    setOnMouseClicked(null);
                } else {
                    if (item == 0) {
                        setText("Bugün");
                        getStyleClass().add("alarmed-today");
                    } else if (item == -1) {
                        setText("Dün");
                        getStyleClass().add("alarmed-yesterday");
                    } else {
                        setText(-item + " gün önce!");
                        getStyleClass().add("alarmed-older");
                    }
                }
            }
        });


        alarmedUpdateColumn.setCellFactory(column -> new TableCell<>() {
            private final MFXButton updateButton = new MFXButton("Güncelle");

            {
                updateButton.getStyleClass().clear();
                updateButton.getStyleClass().add("update-alarmed-button");
                updateButton.setDepthLevel(DepthLevel.LEVEL3);

                updateButton.setOnAction(e -> {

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

        alarmedTable.setOnMouseClicked(e -> {

            AlarmedAppointmentDTO dto = alarmedTable.getSelectionModel().getSelectedItem();
            if(dto != null) {
                searchField.clear();
                upcomingAppointmentsTable.getSelectionModel().clearSelection();

                handleDayCellClick(dto.getRecordDate())
                        .thenRun( () -> handleAppointmentCellClick(dto.getAppointmentId()) );
            }
        });
        eventHandlerRemovers.add( ()->alarmedTable.setOnMouseClicked(null));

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

            column.setCellFactory(tableColumn -> new TableCell<>() {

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

                        setOnMouseClicked(e -> {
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
            return "-fx-background-color: radial-gradient(focus-distance 0%, center 50% 50%, radius 85%, "
                    + "rgba(103, 119, 193, 0.8), "
                    + "rgba(141, 153, 212, 0.55)); "
                    + "-fx-text-fill: white; "
                    + "-fx-font-weight: 400; "
                    + "-fx-effect: dropshadow(gaussian, rgba(103, 119, 193, 0.7), 10, 0.6, 0, 0); "
                    + "-fx-border-color: linear-gradient(to bottom, rgba(255, 255, 255, 0.98), rgba(141, 153, 212, 0.85)); "
                    + "-fx-border-width: 2px; "
                    + "-fx-border-radius: 8px; ";
        }
        if (isRegistered) {
            return "-fx-background-color: radial-gradient(focus-distance 0%, center 50% 50%, radius 85%, "
                    + "rgba(141, 153, 212, 0.75), "
                    + "rgba(182, 189, 226, 0.5)); "
                    + "-fx-text-fill: white; "
                    + "-fx-font-weight: 400; "
                    + "-fx-effect: dropshadow(gaussian, rgba(121, 134, 203, 0.55), 8, 0.48, 0, 0); "
                    + "-fx-border-color: rgba(182, 189, 226, 0.75); "
                    + "-fx-border-width: 1.5px; "
                    + "-fx-border-radius: 8px; ";
        }
        return "-fx-background-color: radial-gradient(focus-distance 0%, center 50% 50%, radius 85%, "
                + "rgba(182, 189, 226, 0.7), "
                + "rgba(209, 213, 239, 0.5)); ";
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
        eventHandlerRemovers.add( ()-> searchToggleGroup.selectedToggleProperty().removeListener(searchTypeListener) );


        ChangeListener<String> searchListener = (observableValue, oldValue, newValue) -> {
            searchButton.setDisable(newValue.length() < 3);
            patientPagination.setDisable(true);
            patientTable.setItems(FXCollections.observableArrayList()); // clears the patientTable
        };

        searchField.textProperty().addListener(searchListener);
        eventHandlerRemovers.add(()-> searchField.textProperty().removeListener(searchListener));

        nameRadioButton.setSelected(true);
    }


    private void initializeWithAppointmentService() {

        // Submit all tasks concurrently on initialization of the page
        updateCalendar(displayedMonth);
        loadAppointmentsTableByDate(selectedDate);
        setupAppointmentCountLabel();
        loadReminderTables();

    }


    private void setupAppointmentCountLabel() {
        CompletableFuture.supplyAsync(() -> appointmentService.getNumberOfAppointmentsByStatus(false), BackgroundExecutor.get())
                .thenAccept(appointmentCount -> Platform.runLater(() -> appointmentCountLabel.setText("Toplam alarmlı randevu sayısı : " + appointmentCount)
                ))
                .exceptionally(ex -> handleAsyncError(ex, "Randevuların Sayımı"));
    }




    private void loadReminderTables() {

        remindersDate = LocalDate.now();

        CompletableFuture.supplyAsync( () ->
            appointmentService.getReminderSummary(SPAN_OF_APPOINTMENTS_REMINDER),
                        BackgroundExecutor.get())
                .thenAccept( summary -> Platform.runLater( ()-> {

                    ObservableList<UpcomingAppointmentDTO> upcomingAppointmentDTOS = FXCollections.observableArrayList(summary.getUpcomingAppointments());
                    upcomingAppointmentsTable.setItems(upcomingAppointmentDTOS);

                    ObservableList<AlarmedAppointmentDTO> alarmedAppointmentDTOS = FXCollections.observableArrayList(summary.getAlarmedAppointments());
                    alarmedTable.setItems(alarmedAppointmentDTOS);

                    checkForAlarmedAppointments();
                                        }))
                .exceptionally( ex -> handleAsyncError(ex, "Randevu Hatırlatıcıları  Yüklenirken"));
    }


    private void checkForAlarmedAppointments() {
        ObservableList<AlarmedAppointmentDTO> alarmedContent = alarmedTable.getItems();

        if (!alarmedContent.isEmpty()) {
            Alert warnAlert = new Alert.Builder(AlertType.WARNING)
                    .title("")
                    .header("Alarm")
                    .content("Bilgilendirmeniz gereken hastalar var.")
                    .build();
            popUpAlert(warnAlert);
        }
    }






    private void initializeWithPatientService() {
        setupPatientCountLabel();
    }


    private void setupPatientCountLabel() {
        CompletableFuture.supplyAsync(() -> patientService.getNumberOfPatients(), BackgroundExecutor.get())
                .thenAccept(number -> Platform.runLater(() -> patientCountLabel.setText("Toplam hasta sayısı " + number.toString())))
                .exceptionally(ex -> handleAsyncError(ex, "Hasta Sayısı Alma"));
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
            } catch (ServiceException se) {
                Alert errorAlert = Alert.Templates.processFailed("Hasta Arama",se.getMessage());
                popUpAlert(errorAlert);
            }

        } else {
            patientTable.setItems(FXCollections.observableArrayList());
            patientPagination.setDisable(true);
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
            } catch (ServiceException | IllegalArgumentException ex) {
                Alert errorAlert = Alert.Templates.processFailed("Silme İşlemi", ex.getMessage());
                popUpAlert(errorAlert);
                return;
            }
            refreshPage();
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
        Stage currentStage = (Stage) titlePane.getScene().getWindow();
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
        Stage currentStage = (Stage) titlePane.getScene().getWindow();
        switchScene(currentStage,ViewFile.LOGIN_PAGE);
    }

    @Override
    protected void disposeEventHandlers() {
        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
    }


}
