package com.avalansheee.patient_reminder_logger;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;


import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HomePageController {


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

    @FXML
    private MFXButton minimizeButton;

    @FXML
    private MFXButton maximizeButton;

    @FXML
    private MFXButton closeButton;

    @FXML MFXButton toTaskBar;

    @FXML
    private AnchorPane headerBar;
    private double xOffset = 0;
    private double yOffset = 0;



    @FXML
    public void initialize() {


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
            Platform.exit();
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
        updateCalendar(currentMonth);
        setupApptDetailsTable();
        loadApptDetailsTable(LocalDate.now());
        updateSelectedDateLabel(LocalDate.now());
        setupSearchBar();
        apptDetailsTable.setOnMouseClicked(this::handleApptTableDoubleClick);
        setupReminderTable();
        loadReminderTable();
        loadApptCount();
        AlarmManager.alarmChecker();
        searchField.clear();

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
                            boolean hasEvents = DatabaseConnector.hasApptsOnDate(dayDate);
                            setStyle(hasEvents ? "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, deeppink, transparent); -fx-text-fill: white;"
                                    : "-fx-background-color: radial-gradient(focus-distance 0%, center 10% 50%, radius 73%, #D0C9FF, transparent); -fx-text-fill: black;");
                            setOnMouseClicked(event -> handleDayCellClick(dayDate, hasEvents, this));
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
                int id = DatabaseConnector.getIDOfChosenRow(selectedAppointment);
                openUpdatePage(selectedAppointment, id);
            }
        }
    }






    @FXML
    private void openAdditionPage(){

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/avalansheee/patient_reminder_logger/view/AdditionPage.fxml"));
            AnchorPane additionPageRoot = loader.load();

            Stage additionStage = new Stage();
            additionStage.setTitle("Randevu Ekle");

            Image implalogo = new Image(getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/appLogo.png"));
            additionStage.getIcons().add(implalogo);


            additionStage.setScene(new Scene(additionPageRoot));


            additionStage.initStyle(StageStyle.TRANSPARENT);
            additionStage.initModality(Modality.APPLICATION_MODAL);
            additionStage.showAndWait();


            initialize();


        } catch (Exception e) {
            e.printStackTrace();
        }


    }




    @FXML
    private void openUpdatePage(Appointment appointment, int id) {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/avalansheee/patient_reminder_logger/view/UpdatePage.fxml"));
            AnchorPane updatePageRoot = loader.load();


            UpdatePageController updatePageController = loader.getController();
            updatePageController.setApptID(appointment, id);


            Stage updateStage = new Stage();
            updateStage.setTitle("Randevu Güncelle");
            Scene updateScene = new Scene(updatePageRoot);
            updateStage.setScene(updateScene);


            Image implalogo = new Image((getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/appLogo.png")));
            updateStage.getIcons().add(implalogo);

            updateStage.initStyle(StageStyle.TRANSPARENT);
            updateStage.initModality(Modality.APPLICATION_MODAL);
            updateStage.showAndWait();


            initialize();




        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @FXML
    private void openDonePage(){

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/avalansheee/patient_reminder_logger/view/DonePage.fxml"));

            AnchorPane donePageRoot = loader.load();


            Stage doneStage = new Stage();
            doneStage.setTitle("Bitmiş Randevular");

            Image implalogo = new Image(getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/appLogo.png"));
            doneStage.getIcons().add(implalogo);


            doneStage.setScene(new Scene(donePageRoot));



            doneStage.initStyle(StageStyle.TRANSPARENT);
            doneStage.initModality(Modality.APPLICATION_MODAL);
            doneStage.showAndWait();


            initialize();



        } catch (Exception e) {
            e.printStackTrace();
        }



    }








    private void searchForAppts(String query) {
        List<Appointment> matchingAppointments = DatabaseConnector.searchAppts(query);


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
            AlarmManager.showError("Silme İşlemi", "Randevu Seçilmedi", "Lütfen silmek istediğiniz randevuyu seçiniz.", "errorAlert.mp3");
            return;
        }


        Boolean doubleCheck = AlarmManager.showConfirmation("Silme İşlemi", "Randevu silinmek üzere...", selectedAppointment.getPatientNameSurname() +
                " isimli hastanın randevusunu silmek istediğinize emin misiniz?", "confirmationAlert.mp3");

        if (!doubleCheck) return;

        int id = DatabaseConnector.getIDOfChosenRow(selectedAppointment);


        boolean isDeleted = DatabaseConnector.deleteAppointment(id);

        if (isDeleted) {

            AlarmManager.showApproved("Silme İşlemi", "Randevu Silindi", selectedAppointment.getPatientNameSurname()+" isimli hastanın randevusu başarıyla silindi.", "approvedAlert.mp3");
            initialize();
        }else {
            AlarmManager.showError("Silme İşlemi", "Randevu Silinemedi", "Randevu silinirken bir hata oluştu. Lütfen tekrar deneyiniz.", "errorAlert.mp3");
        }

    }


    @FXML
    private void onUpdateClick() {

        Appointment selectedAppointment = apptDetailsTable.getSelectionModel().getSelectedItem();


        if (selectedAppointment == null) {
            AlarmManager.showError("Güncelleme İşlemi", "Randevu Seçilmedi", "Lütfen güncellemek istediğiniz randevuyu seçiniz.", "errorAlert.mp3");
            return;
        }

        int id = DatabaseConnector.getIDOfChosenRow(selectedAppointment);
        openUpdatePage(selectedAppointment, id);

    }











    private void loadApptDetailsTable(LocalDate date) {
        if (date == null) return;


        List<Appointment> appointmentsForDay = DatabaseConnector.getApptsForDay(date);

        ObservableList<Appointment> appointmentData = FXCollections.observableArrayList(appointmentsForDay);

        apptDetailsTable.setItems(appointmentData);
    }


    private void loadReminderTable() {

        List<Appointment> closestAppts = DatabaseConnector.getCloserFive();
        ObservableList<Appointment> reminderData = FXCollections.observableArrayList(closestAppts);
        reminderTable.setItems(reminderData);

    }


    private void loadApptCount() {
        int count = DatabaseConnector.countTotalAppts();
        apptCount.setText("Toplam Randevu Sayısı : " + count);
    }



    private void updateMonthLabel(LocalDate month) {

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("tr"));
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
