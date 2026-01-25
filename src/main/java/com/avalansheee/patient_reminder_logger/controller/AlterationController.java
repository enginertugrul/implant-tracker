package com.avalansheee.patient_reminder_logger.controller;



import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.InjectService;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicatePatientException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentViewDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.util.DateUtil;
import com.avalansheee.patient_reminder_logger.util.FileUtil;
import com.avalansheee.patient_reminder_logger.util.InputValidator;
import com.avalansheee.patient_reminder_logger.util.JavaFXUtil;
import io.github.palexdev.materialfx.controls.*;


import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;


public class AlterationController extends InteractiveController {


    @FXML private BorderPane mainPane;
    @FXML private HBox headerPane;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBarButton;
    @FXML private MFXButton toTrayButton;


    @FXML private AnchorPane patientPane;
    @FXML private AnchorPane patientPaneContainer;

    @FXML private TextField patientNameField;
    @FXML private TextField phoneNumberField;
    @FXML private TextField citizenNumberField;


    @FXML private AnchorPane appointmentPane;
    @FXML private AnchorPane appointmentPaneContainer;

    @FXML private MFXDatePicker recordDatePicker;
    @FXML private TextArea descriptionField;
    @FXML private MFXComboBox<String> doctorChoiceBox;
    @FXML private TextField updateScheduledDaysField;
    @FXML private MFXComboBox<String> implantBrandChoiceBox;
    @FXML private CheckBox statusCheckBox;
    @FXML private MFXToggleButton signSwitch;

    @FXML private Label currentRecordDateLabel;
    @FXML private Label currentScheduledDateLabel;


    @FXML private MFXRadioButton patientSectionRadioBtn;
    @FXML private MFXRadioButton appointmentSectionRadioBtn;


    @FXML private MFXButton configureDoctorButton;
    @FXML private MFXButton configureBrandButton;
    @FXML private MFXButton alterAppointmentButton;
    @FXML private MFXButton alterPatientButton;
    @FXML private MFXButton goHistoryButton;
    @FXML private MFXButton goHomeButton;


    @InjectService
    private IAppointmentService appointmentService;

    @InjectService
    private IPatientService patientService;

    private AppointmentViewDTO appointmentViewDTO;

    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();
    private final List<Runnable> inputControlListenerRemovers = new ArrayList<>();


    protected void setAppointmentView(AppointmentViewDTO appointmentViewDTO) {
        this.appointmentViewDTO = appointmentViewDTO;
    }



    @FXML
    private void initialize() {

        curveEdgesOnRegion(mainPane, 25, 25);
        enableWindowDraggingOnPane(headerPane);
        enableHideToTrayOnButton(toTrayButton);
        enableToTaskBarOnButton(toTaskBarButton);
        enableCloseOnButton(closeButton);


        JavaFXUtil.setPhoneNumberFormatter(phoneNumberField);
        JavaFXUtil.setNumericTextFormatter(citizenNumberField, 11, true);
        JavaFXUtil.setNumericTextFormatter(updateScheduledDaysField, 3, false);

        FileUtil.loadOptions(DataFile.DOCTOR_NAMES, getClass(), this::popUpAlert);
        doctorChoiceBox.setItems(DataFile.DOCTOR_NAMES.getObs());

        FileUtil.loadOptions(DataFile.IMPLANT_BRANDS, getClass(), this::popUpAlert);
        implantBrandChoiceBox.setItems(DataFile.IMPLANT_BRANDS.getObs());

        setupButtons();

        Platform.runLater(() -> appointmentSectionRadioBtn.fireEvent(new ActionEvent()));

    }


    protected void loadPageWithData(AppointmentViewDTO dto) {
        setAppointmentView(dto);
        preparePatientFields();
        prepareAppointmentFields();
        setupInputControls();
    }

    private void preparePatientFields() {
        patientNameField.setText(appointmentViewDTO.getFullName());
        phoneNumberField.setText(appointmentViewDTO.getPhoneNumber().toString());
        citizenNumberField.setText(appointmentViewDTO.getCitizenNumber().toString());
    }


    private void prepareAppointmentFields() {

        LocalDate recordDate = appointmentViewDTO.getRecordDate();

        recordDatePicker.setValue(recordDate);
        recordDatePicker.setStartingYearMonth(YearMonth.from(recordDate));

        currentScheduledDateLabel.setText("Mevcut planlanan tarih : " + DateUtil.formatDate(appointmentViewDTO.getScheduledDate()));

        descriptionField.setText(appointmentViewDTO.getDescription());
        doctorChoiceBox.setText(appointmentViewDTO.getDoctorName());
        implantBrandChoiceBox.setText(appointmentViewDTO.getImplantBrand());
        updateScheduledDaysField.setText("0");
        statusCheckBox.setSelected(appointmentViewDTO.getStatus());
    }


    private void setupInputControls() {

        inputControlListenerRemovers.add(InputValidator.register(patientNameField,
                patientName -> patientName.length() < 3 || patientName.length() > 60,
                patientNameField.getText()  ));

        inputControlListenerRemovers.add(InputValidator.register(phoneNumberField,
                phoneNumber -> phoneNumber.length() < 13,
                phoneNumberField.getText()));

        inputControlListenerRemovers.add(InputValidator.register(citizenNumberField,
                citizenNumber -> citizenNumber.length() < 11,
                citizenNumberField.getText()));

        String formattedRecordDate = recordDatePicker.getConverterSupplier().get().toString(appointmentViewDTO.getRecordDate());
        inputControlListenerRemovers.add(InputValidator.register(recordDatePicker,
                String::isEmpty,
                formattedRecordDate));

        inputControlListenerRemovers.add(InputValidator.register(descriptionField,
                description -> description.length() > 255 || description.isEmpty(),
                descriptionField.getText()));

        inputControlListenerRemovers.add(InputValidator.register(doctorChoiceBox,
                doctorName -> doctorName.length() > 50 || doctorName.isEmpty(),
                doctorChoiceBox.getText()));

        inputControlListenerRemovers.add(InputValidator.register(implantBrandChoiceBox,
                implantBrand -> implantBrand.length() > 50 || implantBrand.isEmpty(),
                implantBrandChoiceBox.getText()));

        inputControlListenerRemovers.add(InputValidator.register(updateScheduledDaysField,
                String::isEmpty,
                updateScheduledDaysField.getText()));


        statusCheckBox.getStyleClass().add(InputValidator.STYLE_VALID);
        ChangeListener<Boolean> statusCheckBoxListener = (obs, old, newV) -> updateCheckBoxStyle(newV);
        statusCheckBox.selectedProperty().addListener(statusCheckBoxListener);

        inputControlListenerRemovers.add(() -> statusCheckBox.selectedProperty().removeListener(statusCheckBoxListener));

    }




    private void refreshPage() {
        try {
            if (!inputControlListenerRemovers.isEmpty()) {
                inputControlListenerRemovers.forEach(Runnable::run);
                inputControlListenerRemovers.clear();
            }
            AppointmentViewDTO newAppointmentViewDTO = appointmentService.getAppointmentDetails(appointmentViewDTO.getId());
            loadPageWithData(newAppointmentViewDTO);
        } catch (ServiceException se) {
            Alert errorAlert = Alert.Templates.processFailed("Randevu Yükleme", se.getMessage());
            popUpAlert(errorAlert);
        }
    }

    private void setupButtons() {

        configureDoctorButton.setOnAction(e-> FileUtil.handleConfigureOptions(DataFile.DOCTOR_NAMES,this::popUpAlert));
        configureBrandButton.setOnAction(e-> FileUtil.handleConfigureOptions(DataFile.IMPLANT_BRANDS, this::popUpAlert));
        alterAppointmentButton.setOnAction(e -> handleAlterAppointment());
        alterPatientButton.setOnAction(e -> handleAlterPatient());
        goHistoryButton.setOnAction(e -> handleGoHistory());
        goHomeButton.setOnAction(e -> handleGoHome());
        signSwitch.setOnMouseClicked(e -> updateSignSwitchText());


        final ToggleGroup toggleGroup = new ToggleGroup();
        patientSectionRadioBtn.toggleGroupProperty().set(toggleGroup);
        appointmentSectionRadioBtn.toggleGroupProperty().set(toggleGroup);


        EventHandler<ActionEvent> patientRadioHandler = e -> {

            if (confirmDiscardIfUnsavedChanges(appointmentPane)) {
                appointmentSectionRadioBtn.setSelected(false);

                patientPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
                patientPane.setDisable(false);

                appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
                appointmentPane.setDisable(true);
                prepareAppointmentFields();

                return;
            }

            patientSectionRadioBtn.setSelected(false);
            appointmentSectionRadioBtn.setSelected(true);

        };


        EventHandler<ActionEvent> appointmentRadioHandler = e -> {
            if (confirmDiscardIfUnsavedChanges(patientPane)) {

                patientSectionRadioBtn.setSelected(false);

                patientPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
                patientPane.setDisable(true);

                appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
                appointmentPane.setDisable(false);
                preparePatientFields();
                return;
            }

            patientSectionRadioBtn.setSelected(true);
            appointmentSectionRadioBtn.setSelected(false);
        };


        patientSectionRadioBtn.addEventHandler(ActionEvent.ACTION, patientRadioHandler);
        appointmentSectionRadioBtn.addEventHandler(ActionEvent.ACTION, appointmentRadioHandler);


        eventHandlerRemovers.add(() -> configureBrandButton.setOnAction(null));
        eventHandlerRemovers.add(() -> configureDoctorButton.setOnAction(null));
        eventHandlerRemovers.add(() -> alterAppointmentButton.setOnAction(null));
        eventHandlerRemovers.add(() -> alterPatientButton.setOnAction(null));
        eventHandlerRemovers.add(() -> goHistoryButton.setOnAction(null));
        eventHandlerRemovers.add(() -> goHomeButton.setOnAction(null));
        eventHandlerRemovers.add(() -> signSwitch.setOnMouseClicked(null));
        eventHandlerRemovers.add(()-> patientSectionRadioBtn.removeEventHandler(ActionEvent.ACTION,patientRadioHandler));
        eventHandlerRemovers.add(()-> appointmentSectionRadioBtn.removeEventHandler(ActionEvent.ACTION,appointmentRadioHandler));



    }




    private boolean confirmDiscardIfUnsavedChanges(Pane pane) {

        for (Node node : pane.getChildren()) {
            String styleClass = node.getStyleClass().toString();
            if (styleClass.contains(InputValidator.STYLE_CHANGED) || styleClass.contains(InputValidator.STYLE_INVALID)) {
                Alert confirmationAlert = new Alert.Builder(AlertType.CONFIRMATION)
                        .title("Emin misiniz?")
                        .header("Değişiklikler Var!")
                        .content("Yaptığınız değişiklikler kayıt olmayacak! Devam etmek istediğinize emin misiniz ?")
                        .build();
                return popUpAlert(confirmationAlert);
            }
        }
        return true;
    }



    private void updateCheckBoxStyle(boolean currentStatus) {

        if(currentStatus) {
            statusCheckBox.setText("Verildi.");
        }else{
            statusCheckBox.setText("Verilmedi.");
        }

        statusCheckBox.getStyleClass().removeIf(s-> s.equals(InputValidator.STYLE_CHANGED) || s.equals(InputValidator.STYLE_VALID));

            if (currentStatus == appointmentViewDTO.getStatus()) {
                statusCheckBox.getStyleClass().add(InputValidator.STYLE_VALID);
            } else {
                statusCheckBox.getStyleClass().add(InputValidator.STYLE_CHANGED);
            }

    }


    private void updateSignSwitchText() {
        if (signSwitch.isSelected()) {
            signSwitch.setText("+");
            signSwitch.setStyle("-fx-text-fill: mediumspringgreen");
        } else {
            signSwitch.setText("-");
            signSwitch.setStyle("-fx-text-fill: red;");
        }
    }




    private void handleAlterAppointment() {

        try {

            LocalDate recordDate = recordDatePicker.getValue();
            String description = descriptionField.getText();
            String doctorName = doctorChoiceBox.getText();
            String implantBrand = implantBrandChoiceBox.getText();

            boolean status = statusCheckBox.isSelected();
            String daysToAdd;
            if (signSwitch.isSelected()) {
                daysToAdd = updateScheduledDaysField.getText();
            } else {
                daysToAdd ="-"+ updateScheduledDaysField.getText();
            }

            LocalDate scheduledDate = appointmentService.calculateScheduledDate(appointmentViewDTO.getRecordDate(),recordDate,appointmentViewDTO.getScheduledDate(),daysToAdd);

            if (!status) { // appointment can only overlap when its alarm is ongoing
                int overlapCount = appointmentService.getOverlapCountOnScheduledDate(scheduledDate,doctorName);
                if( overlapCount > 0) {
                    String contextMsg =  "(" + DateUtil.formatDateWithText(scheduledDate) + ") Planlanan tarihte " + "' " + doctorName+ "' adlı doktorun "
                            + overlapCount+" adet implant randevusu tespit edildi." + "\n"
                            + "Randevuyu aynı güne eklemek istediğinize emin misiniz ?";

                    Alert confirmationAlert = new Alert.Builder(AlertType.CONFIRMATION)
                            .title("")
                            .header("Çakışma")
                            .content(contextMsg)
                            .build();
                    boolean adminIsSure = popUpAlert(confirmationAlert);
                    if(!adminIsSure) { return; }
                }

                if (DateUtil.isHoliday(scheduledDate)) {

                    String contextMsg = "(" + DateUtil.formatDateWithText(scheduledDate) + ") Planlanan tarih '"+ DateUtil.getHoliday(scheduledDate) + "' olması sebebiyle tatil olabilir." +"\n"
                            + "Randevuyu eklemek istediğinize emin misiniz ?";

                    Alert confirmationAlert = new Alert.Builder(AlertType.CONFIRMATION)
                            .title("")
                            .header("Tatil Günü")
                            .content(contextMsg)
                            .build();
                    boolean adminIsSure = popUpAlert(confirmationAlert);
                    if(!adminIsSure) { return; }
                }

            }

            AppointmentFormDTO updatedAppointmentForm = new AppointmentFormDTO(recordDate, description, doctorName, implantBrand, scheduledDate, status);
            appointmentService.updateAppointment(updatedAppointmentForm,appointmentViewDTO.getId());
            Alert succeedAlert = Alert.Templates.processSucceed("Randevu Güncelleme",
                    appointmentViewDTO.getFullName() + " adlı hastanın randevusu başarıyla güncellendi .");
            popUpAlert(succeedAlert);

            refreshPage();

        }catch (ServiceException | IllegalArgumentException e){
            Alert errorAlert = Alert.Templates.processFailed("Randevu Güncelleme", e.getMessage());
            popUpAlert(errorAlert);
        }

    }


    private void handleAlterPatient() {

        try {
            String fullName = patientNameField.getText();
            String citizenNumber = citizenNumberField.getText();
            String phoneNumber = phoneNumberField.getText().replaceAll(" ","");

            PatientFormDTO updatedPatientForm = new PatientFormDTO(citizenNumber, fullName, phoneNumber);

            patientService.updatePatient(updatedPatientForm, appointmentViewDTO.getCitizenNumber());

            Alert succeedAlert = Alert.Templates.processSucceed("Hasta Güncelleme","Hasta bilgileri başarıyla güncellendi");
            popUpAlert(succeedAlert);

            refreshPage();

        }catch (ServiceException | IllegalArgumentException | DuplicatePatientException e){
            Alert errorAlert = Alert.Templates.processFailed("Hasta Güncelleme",e.getMessage());
            popUpAlert(errorAlert);
        }
    }




    private void handleGoHistory() {
        if (confirmDiscardIfUnsavedChanges(appointmentPane) && confirmDiscardIfUnsavedChanges(patientPane)) {
            Stage currentStage = (Stage) patientNameField.getScene().getWindow();
            switchScene(currentStage, ViewFile.HISTORY_PAGE);
        }

    }

    private void handleGoHome() {
        if (confirmDiscardIfUnsavedChanges(appointmentPane) && confirmDiscardIfUnsavedChanges(patientPane)) {
            Stage currentStage = (Stage) patientNameField.getScene().getWindow();
            switchScene(currentStage,ViewFile.HOME_PAGE);
        }
    }


    @Override
    protected void disposeEventHandlers() {

        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();

        inputControlListenerRemovers.forEach(Runnable::run);
        inputControlListenerRemovers.clear();

        nullifyControllerFields();
    }
}

