package com.avalansheee.patient_reminder_logger;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomePageController extends  InteractiveController implements AppointmentServiceAware {

    private AppointmentService apptService;





    @Override
    public void setApptService(AppointmentService appointmentService) {
        this.apptService = appointmentService;
        initializeWithService();
    }

    @FXML private TableView<Appointment> apptDetailsTable;
    @FXML private TableColumn<Appointment, String> patientNameColumn;
    @FXML private TableColumn<Appointment, String> apptDescriptionColumn;
    @FXML private TableColumn<Appointment, LocalDate> recordDateColumn;
    @FXML private TableColumn<Appointment, String> patientBirthDateColumn;
    @FXML private TableColumn<Appointment, Long> phoneNumberColumn;
    @FXML private TableColumn<Appointment, Long> tcNumberColumn;
    @FXML private TableColumn<Appointment, String> doctorNameColumn;
    @FXML private TableColumn<Appointment, String> implantBrandColumn;
    @FXML private TableColumn<Appointment, String> statusCheckColumn;
    @FXML private TableColumn<Appointment, LocalDate> scheduledDateColumn;




    @FXML private Label selectedDateLabel;

    private LocalDate selectedDay;

    @FXML private TableView<List<DayCell>> calendarTable;
    @FXML private TableColumn<List<DayCell>, String> sundayColumn;
    @FXML private TableColumn<List<DayCell>, String> mondayColumn;
    @FXML private TableColumn<List<DayCell>, String> tuesdayColumn;
    @FXML private TableColumn<List<DayCell>, String> wednesdayColumn;
    @FXML private TableColumn<List<DayCell>, String> thursdayColumn;
    @FXML private TableColumn<List<DayCell>, String> fridayColumn;
    @FXML private TableColumn<List<DayCell>, String> saturdayColumn;
    @FXML private Label monthLabel;


    @FXML private MFXTextField searchField;

    private LocalDate currentMonth = LocalDate.now();
    private TableCell<List<DayCell>, String> previouslySelectedTableCell = null;
    private boolean previouslySelectedWasEventDay = false;


    @FXML private TableView<Appointment> reminderTable;
    @FXML private TableColumn<Appointment, Integer> daysLeftColumn;
    @FXML private TableColumn<Appointment, String> rPatientNameColumn;
    @FXML private TableColumn<Appointment, String> rApptDescriptionColumn;
    @FXML private TableColumn<Appointment, Long> rPhoneNumberColumn;
    @FXML private TableColumn<Appointment, LocalDate> rRecordDateColumn;


    @FXML private Label apptCount;

    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML MFXButton toTaskBar;
    @FXML private AnchorPane headerBar;







    @FXML
    public void initialize() {

        super.headerBar = headerBar;
        super.closeButton = closeButton;
        super.minimizeButton = minimizeButton;
        super.maximizeButton = maximizeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();



    }

    private void initializeWithService() {
        updateCalendar(currentMonth);
        setupApptDetailsTable();
        loadApptDetailsTable(LocalDate.now());
        updateSelectedDateLabel(LocalDate.now());
        setupSearchBar();
        apptDetailsTable.setOnMouseClicked(this::handleApptTableDoubleClick);
        setupReminderTable();
        loadReminderTable();
        loadApptCount();
        alarmChecker();
    }

    private void alarmChecker() {

        List<Appointment> alarmedAppts = apptService.getAlarmedAppts();

        if (!alarmedAppts.isEmpty()) {

            for (Appointment appt : alarmedAppts) {
                if (appt.getDaysLeft() == 0) {

                    Alert alert = new Alert(AlertType.WARNING, "Alarm", "Hastayı Bilgilendirmeniz Gerekli", "Lüfen" + " " + appt.getPatientNameSurname() + " adlı hastanın randevu bilgisini bugün veriniz" + "\n\n" + "Randevu Açıklaması: " + appt.getApptDescription() + "\n" + "Telefon Numarası: " + appt.getPhoneNumber());
                    popUpAlert(alert);


                } else {
                    Alert alert2 = new Alert(AlertType.WARNING, "Alarm", "Hastayı Bilgilendirmeniz Gerekli", appt.getPatientNameSurname() + " adlı hastanın randevu bilgisi " + -(appt.getDaysLeft()) + " gün önce verilmesi gerekiyordu. " + "\n\n" + "Randevu Açıklaması: " + appt.getApptDescription() + "\n" + "Telefon Numarası: " + appt.getPhoneNumber());
                    popUpAlert(alert2);
                }
            }
        }
    }



    private void updateCalendar(LocalDate date) {

        TableColumn<List<DayCell>, String>[] columns = new TableColumn[]{
                mondayColumn, tuesdayColumn, wednesdayColumn,
                thursdayColumn, fridayColumn, saturdayColumn, sundayColumn
        };

        for (int i = 0; i < columns.length; i++) {
            final int dayIndex = i;
            TableColumn<List<DayCell>, String> column = columns[i];
            column.setCellValueFactory(cellData -> cellData.getValue().get(dayIndex).dayTextProperty());
            column.setCellFactory(col -> new TableCell<>() {
                @Override
                protected void updateItem(String item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null || item.isEmpty()) {
                        setText(null);
                        setStyle("");
                    } else {
                        setText(item);
                        DayCell dayCell = getTableView().getItems().get(getIndex()).get(dayIndex);
                        if (dayCell != null && !dayCell.getDayText().isEmpty()) {
                            LocalDate dayDate = date.withDayOfMonth(Integer.parseInt(dayCell.getDayText()));
                            boolean hasAppts = apptService.hasApptsOnDate(dayDate);
                            setStyle(hasAppts ? "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, deeppink, transparent); -fx-text-fill: white;"
                                    : "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, #D0C9FF, transparent); -fx-text-fill: black;");
                            setOnMouseClicked(event -> handleDayCellClick(dayDate, hasAppts, this));
                        } else {
                            setStyle("");
                        }
                    }
                }
            });
        }



        ObservableList<List<DayCell>> data = FXCollections.observableArrayList();
        YearMonth yearMonth = YearMonth.from(date);
        int daysInMonth = yearMonth.lengthOfMonth();
        int firstDayOfWeek = date.withDayOfMonth(1).getDayOfWeek().getValue();


        List<DayCell> week = new ArrayList<>();
        int day = 1;

        for (int i = 1; i <= 42; i++) {
            if (i >= firstDayOfWeek && day <= daysInMonth) {
                week.add(new DayCell(String.valueOf(day)));
                day++;
            } else {
                week.add(new DayCell(""));
            }

            if (i % 7 == 0) {
                data.add(new ArrayList<>(week));
                week.clear();
            }
        }

        calendarTable.setItems(data);


        updateMonthLabel(date);


        currentMonth = date;
    }





    private void setupApptDetailsTable() {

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
        statusCheckColumn.setCellValueFactory(appointmentBooleanCellDataFeatures -> {
            BooleanProperty statusCheck = appointmentBooleanCellDataFeatures.getValue().statusCheckProperty();
            return new SimpleStringProperty(statusCheck.get() ? "Randevu Verildi" : "Randevu Verilmedi");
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


    }



    private void setupReminderTable() {

        rRecordDateColumn.setCellValueFactory(cellData -> cellData.getValue().recordDateProperty());
        rRecordDateColumn.setVisible(false);
        rPatientNameColumn.setCellValueFactory(cellData -> cellData.getValue().patientNameSurnameProperty());
        rApptDescriptionColumn.setCellValueFactory(cellData -> cellData.getValue().apptDescriptionProperty());
        rPhoneNumberColumn.setCellValueFactory(appointmentLongCellDataFeatures -> appointmentLongCellDataFeatures.getValue().phoneNumberProperty().asObject());
        daysLeftColumn.setCellValueFactory(appointmentIntegerCellDataFeatures -> appointmentIntegerCellDataFeatures.getValue().daysLeftProperty().asObject());

        reminderTable.setOnMouseClicked(event -> {
            Appointment selectedAppointment = reminderTable.getSelectionModel().getSelectedItem();
            if (selectedAppointment != null) {
                updateCalendar(selectedAppointment.getRecordDate());
                loadApptDetailsTable(selectedAppointment.getRecordDate());
                updateSelectedDateLabel(selectedAppointment.getRecordDate());
            }
        });

    }




    private void setupSearchBar() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                loadApptDetailsTable(selectedDay);
                return;
            }
            searchForAppts(newValue);
        });


    }





    private void handleApptTableDoubleClick(MouseEvent event) {

        if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
            Appointment selectedAppointment = apptDetailsTable.getSelectionModel().getSelectedItem();
            if (selectedAppointment != null) {
                apptService.setAppointment(selectedAppointment);
                Stage currentStage = (Stage) headerBar.getScene().getWindow();
                switchScene(currentStage, ViewFile.UPDATE_PAGE);
            }
        }
    }






    @FXML
    private void onAdditionClick(){

        Stage currentStage = (Stage) headerBar.getScene().getWindow();
        switchScene(currentStage, ViewFile.ADDITION_PAGE);

    }



    @FXML
    private void onUpdateClick() {

        Appointment selectedAppointment = apptDetailsTable.getSelectionModel().getSelectedItem();

        if (selectedAppointment == null) {
            Alert alert = new Alert(AlertType.ERROR, "Güncelleme İşlemi", "Randevu Seçilmedi", "Lütfen güncellemek istediğiniz randevuyu seçiniz.");
            popUpAlert(alert);
            return;
        }

        apptService.setAppointment(selectedAppointment);
        Stage currentStage = (Stage) headerBar.getScene().getWindow();
        switchScene(currentStage, ViewFile.UPDATE_PAGE);

    }


    @FXML
    private void onDonePageClick(){

        Stage currentStage = (Stage) headerBar.getScene().getWindow();
        switchScene(currentStage, ViewFile.DONE_PAGE);

    }








    private void searchForAppts(String query) {
        List<Appointment> matchingAppointments = apptService.searchAppointments(query,"appointments");
        ObservableList<Appointment> results = FXCollections.observableArrayList(matchingAppointments);
        apptDetailsTable.setItems(results);

    }







    private void handleDayCellClick(LocalDate dayDate, boolean hasEvents, TableCell<List<DayCell>, String> clickedCell) {
        selectedDay = dayDate;
        updateSelectedDateLabel(dayDate);



        if (previouslySelectedTableCell != null) {
            previouslySelectedTableCell.setStyle(
                    previouslySelectedWasEventDay
                            ? "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, deeppink, transparent); -fx-text-fill: white;"
                            : "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, #D0C9FF, rgba(255, 105, 180, 0.0)); -fx-text-fill: black;"
            );
        }


        clickedCell.setStyle("-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, midnightblue, transparent ); -fx-text-fill: white; -fx-font-weight: 900; -fx-font-size: 13px;");
        previouslySelectedTableCell = clickedCell;
        previouslySelectedWasEventDay = hasEvents;


        loadApptDetailsTable(dayDate);


    }





    private void updateSelectedDateLabel(LocalDate date) {
        String formattedDate = date.format(DateTimeFormatter.ofPattern("d MMMM yyyy EEEE"));
        selectedDateLabel.setText("Seçili Gün : " + formattedDate);
    }



    @FXML
    private void onDeleteClick() {
        Appointment selectedAppointment = apptDetailsTable.getSelectionModel().getSelectedItem();


        if (selectedAppointment == null) {
            Alert alert = new Alert(AlertType.ERROR, "Silme İşlemi", "Randevu Seçilmedi", "Lütfen silmek istediğiniz randevuyu seçiniz.");
            popUpAlert(alert);
            return;
        }




        Alert alert = new Alert(AlertType.CONFIRMATION,"Silme İşlemi","Randevu silinmek üzere",selectedAppointment.getPatientNameSurname() + " isimli hastanın randevusunu silmek istediğinize emin misiniz?");
        Boolean doubleCheck = popUpAlert(alert);

        if (!doubleCheck) return;


        boolean isDeleted = apptService.deleteAppt(selectedAppointment,"appointments");

        if (isDeleted) {

            Alert alert1 = new Alert(AlertType.APPROVED, "Silme İşlemi", "Randevu Silindi", selectedAppointment.getPatientNameSurname() +
                    " isimli hastanın randevusu başarıyla silindi.");
            popUpAlert(alert1);

            initialize();
            initializeWithService();
        }else {
            Alert alert1 = new Alert(AlertType.ERROR, "Silme İşlemi", "Randevu Silinemedi", "Randevu silinirken hata oluştu.");
            popUpAlert(alert1);
        }

    }














    private void loadApptDetailsTable(LocalDate date) {
        if (date == null) return;


        List<Appointment> appointmentsForDay = apptService.getApptsForDate(date);

        ObservableList<Appointment> appointmentData = FXCollections.observableArrayList(appointmentsForDay);

        apptDetailsTable.setItems(appointmentData);
    }


    private void loadReminderTable() {

        List<Appointment> closestAppts = apptService.getClosestFiveAppts();
        ObservableList<Appointment> reminderData = FXCollections.observableArrayList(closestAppts);
        reminderTable.setItems(reminderData);

    }


    private void loadApptCount() {
        int count = apptService.countTotalAppts("appointments");
        apptCount.setText("Toplam Randevu Sayısı : " + count);
    }



    private void updateMonthLabel(LocalDate month) {

        DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("tr"));
        String monthText = month.getMonth().getDisplayName(java.time.format.TextStyle.FULL, Locale.forLanguageTag("tr")) + " " + month.getYear();
        monthLabel.setText(monthText);
    }





    @FXML
    public void onNextMonth(ActionEvent event) {
        currentMonth = currentMonth.plusMonths(1);
        updateCalendar(currentMonth);
    }


    @FXML
    public void onPreviousMonth(ActionEvent event) {
        currentMonth = currentMonth.minusMonths(1);
        updateCalendar(currentMonth);
    }


}
