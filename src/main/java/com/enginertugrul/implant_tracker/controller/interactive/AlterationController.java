package com.enginertugrul.implant_tracker.controller.interactive;



import com.enginertugrul.implant_tracker.ui.alert.Alert;
import com.enginertugrul.implant_tracker.di.InjectService;
import com.enginertugrul.implant_tracker.enums.DropdownOption;
import com.enginertugrul.implant_tracker.enums.ViewFile;
import com.enginertugrul.implant_tracker.exception.DuplicatePatientException;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.appointment.AppointmentFormDTO;
import com.enginertugrul.implant_tracker.model.dto.appointment.AppointmentViewDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientFormDTO;
import com.enginertugrul.implant_tracker.service.appointment.IAppointmentService;
import com.enginertugrul.implant_tracker.service.patient.IPatientService;
import com.enginertugrul.implant_tracker.ui.alert.AlertType;
import com.enginertugrul.implant_tracker.ui.util.CheckBoxUtil;
import com.enginertugrul.implant_tracker.ui.util.DropdownOptionUtil;
import com.enginertugrul.implant_tracker.ui.util.TextFormatterUtil;
import com.enginertugrul.implant_tracker.ui.InputValidator;
import com.enginertugrul.implant_tracker.util.*;
import io.github.palexdev.materialfx.controls.*;


import javafx.application.Platform;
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
    @FXML private HBox titlePane;
    @FXML private Label titleLabel;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBarButton;
    @FXML private MFXButton toTrayButton;


    @FXML private AnchorPane patientPane;
    @FXML private AnchorPane patientPaneContainer;

    @FXML private MFXTextField patientNameField;
    @FXML private MFXTextField phoneNumberField;
    @FXML private MFXTextField citizenNumberField;


    @FXML private AnchorPane appointmentPane;
    @FXML private AnchorPane appointmentPaneContainer;

    @FXML private MFXDatePicker recordDatePicker;
    @FXML private TextArea descriptionField;
    @FXML private MFXComboBox<String> doctorChoiceBox;
    @FXML private MFXTextField updateScheduledDaysField;
    @FXML private MFXComboBox<String> implantBrandChoiceBox;
    @FXML private MFXCheckbox statusCheckBox;
    @FXML private Label statusWarnLabel;
    @FXML private MFXToggleButton signSwitch;

    @FXML private Label currentRecordDateLabel;
    @FXML private Label scheduledDateLabel;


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
        enableWindowDraggingOnPane(titlePane);
        enableHideToTrayOnButton(toTrayButton);
        enableToTaskBarOnButton(toTaskBarButton);
        enableCloseOnButton(closeButton);


        TextFormatterUtil.setPhoneNumberFormatter(phoneNumberField);
        TextFormatterUtil.setNumericTextFormatter(citizenNumberField, 11, true);
        TextFormatterUtil.setNumericTextFormatter(updateScheduledDaysField, 3, false);

        DropdownOptionUtil.loadOptions(DropdownOption.DOCTOR_NAMES, getClass(), this::popUpAlert);
        doctorChoiceBox.setItems(DropdownOption.DOCTOR_NAMES.getObs());

        DropdownOptionUtil.loadOptions(DropdownOption.IMPLANT_BRANDS, getClass(), this::popUpAlert);
        implantBrandChoiceBox.setItems(DropdownOption.IMPLANT_BRANDS.getObs());

        setupButtons();

        Platform.runLater(() -> appointmentSectionRadioBtn.fireEvent(new ActionEvent()));

    }


    protected void loadPageWithData(AppointmentViewDTO dto) {
        setAppointmentView(dto);
        setupPatientFields();
        setupAppointmentFields();
        setupInputControls();
    }

    private void setupPatientFields() {
        patientNameField.setText(appointmentViewDTO.getFullName());

        String formattedPhone = TextFormatterUtil.formatPhoneNumber(appointmentViewDTO.getPhoneNumber());
        phoneNumberField.setText(formattedPhone);
        citizenNumberField.setText(appointmentViewDTO.getCitizenNumber().toString());
    }


    private void setupAppointmentFields() {

        LocalDate recordDate = appointmentViewDTO.getRecordDate();

        recordDatePicker.setValue(recordDate);
        recordDatePicker.setStartingYearMonth(YearMonth.from(recordDate));

        scheduledDateLabel.setText( DateUtil.formatDate(appointmentViewDTO.getScheduledDate()));

        descriptionField.setText(appointmentViewDTO.getDescription());
        doctorChoiceBox.setText(appointmentViewDTO.getDoctorName());
        implantBrandChoiceBox.setText(appointmentViewDTO.getImplantBrand());
        updateScheduledDaysField.setText("0");


        if (appointmentViewDTO.getStatus()) {
            statusCheckBox.setSelected(true);
            statusCheckBox.setIndeterminate(false);
        } else {
            statusCheckBox.setIndeterminate(true);
            statusCheckBox.setSelected(false);
        }

        updateCheckBoxStyle();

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


        statusCheckBox.setOnAction( e -> updateCheckBoxStyle());
        inputControlListenerRemovers.add(()-> statusCheckBox.setOnAction(null));

    }



    private void updateCheckBoxStyle() {

        statusCheckBox.getStyleClass().removeIf(s-> s.equals("status-box-original") || s.equals("status-box-changed") || s.equals("status-box-invalid"));

        // Repurpose the 'indeterminate' state to visually act as 'false' state
        // so a custom font icon can be applied via CSS.
        if (statusCheckBox.isSelected()) {
            statusCheckBox.setText("Verildi");
            statusWarnLabel.setText("İşaretlemeniz halinde randevu, biten tablosuna geçer ve hatırlatıcı alarmı kapatılır.");
        } else if (statusCheckBox.isIndeterminate()) {
            statusCheckBox.setText("Verilmedi");
            statusWarnLabel.setText("İşaretlemeniz halinde randevuya hatırlatıcı alarm atanır.");
        } else if(!statusCheckBox.isSelected() && !statusCheckBox.isIndeterminate()) {
            statusCheckBox.setText("-------------------");
            statusCheckBox.getStyleClass().add("status-box-invalid");
            statusWarnLabel.setText("");
            return;
        }


        if (statusCheckBox.isSelected() == appointmentViewDTO.getStatus() || statusCheckBox.isIndeterminate() == !appointmentViewDTO.getStatus()) {
            statusCheckBox.getStyleClass().add("status-box-original");
            statusWarnLabel.setText("");
        }else{
            statusCheckBox.getStyleClass().add("status-box-changed");
        }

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

        configureDoctorButton.setOnAction(e-> DropdownOptionUtil.handleConfigureOptions(DropdownOption.DOCTOR_NAMES,this::popUpAlert , "Alteration.css"));
        configureBrandButton.setOnAction(e-> DropdownOptionUtil.handleConfigureOptions(DropdownOption.IMPLANT_BRANDS, this::popUpAlert, "Alteration.css"));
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

                titleLabel.setText("İmplant Takibi - Hasta Güncelle");

                appointmentSectionRadioBtn.setSelected(false);

                patientPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
                patientPane.setDisable(false);
                patientPane.setOpacity(1);

                appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
                appointmentPane.setDisable(true);
                appointmentPane.setOpacity(0.5);
                setupAppointmentFields();

                return;
            }
            setupPatientFields();
            patientSectionRadioBtn.setSelected(false);
            appointmentSectionRadioBtn.setSelected(true);

        };


        EventHandler<ActionEvent> appointmentRadioHandler = e -> {

            if (confirmDiscardIfUnsavedChanges(patientPane)) {

                titleLabel.setText("İmplant Takibi - Randevu Güncelle");

                patientSectionRadioBtn.setSelected(false);

                patientPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
                patientPane.setDisable(true);
                patientPane.setOpacity(0.5);

                appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
                appointmentPane.setDisable(false);
                appointmentPane.setOpacity(1);
                setupPatientFields();
                return;
            }
            setupAppointmentFields();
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
            if (styleClass.contains(InputValidator.STYLE_CHANGED) || styleClass.contains(InputValidator.STYLE_INVALID) || styleClass.contains("status-box-changed") || styleClass.contains("status-box-invalid")) {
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






    private void updateSignSwitchText() {
        if (signSwitch.isSelected()) {
            signSwitch.setText("+");
        } else {
            signSwitch.setText("-");
        }
    }




    private void handleAlterAppointment() {

        try {

            LocalDate recordDate = recordDatePicker.getValue();
            String description = descriptionField.getText();
            String doctorName = doctorChoiceBox.getText();
            String implantBrand = implantBrandChoiceBox.getText();


            // Note: CheckBoxUtil maps 'Indeterminate' to 'false' to bypass a MaterialFX
            // icon limitation. Unselected evaluates to 'null'.
            Boolean status = CheckBoxUtil.getCheckBoxStatus(statusCheckBox);

            String daysToAdd;
            if (signSwitch.isSelected()) {
                daysToAdd = updateScheduledDaysField.getText();
            } else {
                daysToAdd ="-"+ updateScheduledDaysField.getText();
            }

            LocalDate scheduledDate = appointmentService.calculateScheduledDate(appointmentViewDTO.getRecordDate(),recordDate,appointmentViewDTO.getScheduledDate(),daysToAdd);

            if (Boolean.FALSE.equals(status)) { // appointment can only overlap when its alarm is ongoing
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

    }
}
