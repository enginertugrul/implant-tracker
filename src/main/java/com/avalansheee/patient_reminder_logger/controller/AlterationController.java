package com.avalansheee.patient_reminder_logger.controller;



import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.aware.AppointmentServiceAware;
import com.avalansheee.patient_reminder_logger.di.aware.PatientServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicatePatientException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentViewDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.util.DateUtil;
import com.avalansheee.patient_reminder_logger.util.FileUtil;
import com.avalansheee.patient_reminder_logger.util.JavaFXUtil;
import io.github.palexdev.materialfx.controls.*;


import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;


public class AlterationController extends InteractiveController implements AppointmentServiceAware , PatientServiceAware {

    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox headerPane;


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


    @FXML private MFXToggleButton alterationModeSwitch;


    @FXML private MFXButton configureDoctorButton;
    @FXML private MFXButton configureBrandButton;
    @FXML private MFXButton alterAppointmentButton;
    @FXML private MFXButton alterPatientButton;
    @FXML private MFXButton goHistoryButton;
    @FXML private MFXButton goHomeButton;


    private IAppointmentService appointmentService;
    private IPatientService patientService;

    private AppointmentViewDTO appointmentViewDTO;

    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();
    private final List<Runnable> textInputControlListeners = new ArrayList<>();

    public void setAppointmentView(AppointmentViewDTO appointmentViewDTO) {
        this.appointmentViewDTO = appointmentViewDTO;
        switchModes();
        prepareTextInputControls();
        updateCheckBoxStyle();
    }

    @Override
    public void setAppointmentService(IAppointmentService appointmentService) { this.appointmentService = appointmentService; }

    @Override
    public void setPatientService(IPatientService patientService) { this.patientService = patientService; }

    @FXML
    private void initialize() {
        super.headerPane = headerPane;
        super.closeButton = closeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();


        JavaFXUtil.setPhoneNumberFormatter(phoneNumberField);
        JavaFXUtil.setNumericTextFormatter(citizenNumberField,11,true);
        JavaFXUtil.setNumericTextFormatter(updateScheduledDaysField,3,false);

        try {
            FileUtil.loadOptions(DataFile.DOCTOR_NAMES, getClass());
            doctorChoiceBox.setItems(DataFile.DOCTOR_NAMES.getObs());

            FileUtil.loadOptions(DataFile.IMPLANT_BRANDS, getClass());
            implantBrandChoiceBox.setItems(DataFile.IMPLANT_BRANDS.getObs());
        } catch (RuntimeException re) {
            Alert alert = Alert.Templates.processFailed("Dosya Okuma","Gerekli veri dosyaları okunurken hata meydana geldi. " +
                    "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
            popUpAlert(alert);
        }

        prepareButtons();
    }

    private void refreshPage() {
        try {
            if (!textInputControlListeners.isEmpty()) {
                textInputControlListeners.forEach(Runnable::run); // clearing the previous listeners since the predicates might have changed
                textInputControlListeners.clear();
            }
            AppointmentViewDTO newAppointmentViewDTO = appointmentService.getAppointmentDetails(appointmentViewDTO.getId());
            setAppointmentView(newAppointmentViewDTO);
        } catch (ServiceException se) {
            Alert errorAlert = Alert.Templates.processFailed("Randevu Yükleme", se.getMessage());
            popUpAlert(errorAlert);
        }
    }

    private void prepareButtons() {
        configureDoctorButton.setOnAction(_ -> handleConfigureDoctors());
        configureBrandButton.setOnAction(_ -> handleConfigureBrands());
        statusCheckBox.setOnAction(_ -> updateCheckBoxStyle());
        alterAppointmentButton.setOnAction(_ -> handleAlterAppointment());
        alterPatientButton.setOnAction(_ -> handleAlterPatient());
        goHistoryButton.setOnAction(_ -> handleGoHistory());
        goHomeButton.setOnAction(_ -> handleGoHome());
        alterationModeSwitch.setOnMouseClicked(_ -> switchModes());
        signSwitch.setOnMouseClicked(_ -> updateSignSwitchText());


        eventHandlerRemovers.add(()->configureBrandButton.setOnAction(null));
        eventHandlerRemovers.add(()->configureDoctorButton.setOnAction(null));
        eventHandlerRemovers.add(()-> statusCheckBox.setOnAction(null));
        eventHandlerRemovers.add(()-> alterAppointmentButton.setOnAction(null));
        eventHandlerRemovers.add(()-> alterPatientButton.setOnAction(null));
        eventHandlerRemovers.add(()-> goHistoryButton.setOnAction(null));
        eventHandlerRemovers.add(()-> goHomeButton.setOnAction(null));
        eventHandlerRemovers.add(()-> alterationModeSwitch.setOnMouseClicked(null));
        eventHandlerRemovers.add(()-> signSwitch.setOnMouseClicked(null));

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




    private void preparePatientFields() {
        patientNameField.setText(appointmentViewDTO.getFullName());
        phoneNumberField.setText(appointmentViewDTO.getPhoneNumber().toString());
        citizenNumberField.setText(appointmentViewDTO.getCitizenNumber().toString());
    }






    private void prepareTextInputControls() {

        HashMap<TextInputControl, JavaFXUtil.ValidationData> validationDataMap = new HashMap<>();

        Predicate<String> namePredicate = name -> name.length() < 3 || name.length() > 60;
        Predicate<String> phoneNumberPredicate = phoneNumber -> phoneNumber.length() < 13;
        Predicate<String> citizenNumberPredicate = citizenNumber -> citizenNumber.length() < 11;

        validationDataMap.put(patientNameField,new JavaFXUtil.ValidationData(namePredicate, Optional.ofNullable(patientNameField.getText())));
        validationDataMap.put(phoneNumberField,new JavaFXUtil.ValidationData(phoneNumberPredicate, Optional.ofNullable(phoneNumberField.getText())));
        validationDataMap.put(citizenNumberField,new JavaFXUtil.ValidationData(citizenNumberPredicate, Optional.ofNullable(citizenNumberField.getText())));



        Predicate<String> recordDatePredicate = String::isEmpty;
        Predicate<String> descriptionPredicate = description -> description.length() > 255 || description.isEmpty();
        Predicate<String> doctorImplantPredicate = doctorImplant -> doctorImplant.length() > 50 || doctorImplant.isEmpty();
        Predicate<String> updateScheduledDatePredicate = String::isEmpty;

        String formattedRecordDate = recordDatePicker.getConverterSupplier().get().toString(appointmentViewDTO.getRecordDate());

        validationDataMap.put(recordDatePicker,new JavaFXUtil.ValidationData(recordDatePredicate,Optional.ofNullable(formattedRecordDate)));
        validationDataMap.put(descriptionField,new JavaFXUtil.ValidationData(descriptionPredicate,Optional.ofNullable(descriptionField.getText())));
        validationDataMap.put(doctorChoiceBox,new JavaFXUtil.ValidationData(doctorImplantPredicate,Optional.ofNullable(doctorChoiceBox.getText())));
        validationDataMap.put(implantBrandChoiceBox,new JavaFXUtil.ValidationData(doctorImplantPredicate,Optional.ofNullable(implantBrandChoiceBox.getText())));
        validationDataMap.put(updateScheduledDaysField,new JavaFXUtil.ValidationData(updateScheduledDatePredicate,Optional.ofNullable(updateScheduledDaysField.getText())));

        textInputControlListeners.addAll(JavaFXUtil.highlightInputForPredicates(validationDataMap));
        // ^^ assigns listeners to the ui components and adding returned garbage collector list elements to local list


    }




    private void switchModes() {
        if (alterationModeSwitch.isSelected()) {

            alterationModeSwitch.setText("Randevuyu Düzenle");

            patientPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
            appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-active");

            patientPane.setDisable(true);
            appointmentPane.setDisable(false);

        } else {
            alterationModeSwitch.setText("Hastayı Düzenle");

            patientPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
            appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");

            patientPane.setDisable(false);
            appointmentPane.setDisable(true);

        }
        prepareAppointmentFields();
        preparePatientFields();
    }


    private void updateCheckBoxStyle() {

        if(statusCheckBox.isSelected()) {
            statusCheckBox.setText("Verildi.");
            statusCheckBox.setStyle("-fx-text-fill: green;");
        }else{
            statusCheckBox.setText("Verilmedi.");
            statusCheckBox.setStyle("-fx-text-fill: red;");
        }

        if (statusCheckBox.isSelected() == appointmentViewDTO.getStatus()) {
            statusCheckBox.setStyle("-fx-effect: dropshadow(three-pass-box,#00FF40,10,0,0,0);");
        } else {
            statusCheckBox.setStyle("-fx-effect: dropshadow(three-pass-box,#720e9e,10,0,0,0);");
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
        Stage currentStage = (Stage) patientNameField.getScene().getWindow();
        switchScene(currentStage, ViewFile.HISTORY_PAGE);
    }


    private void handleGoHome() {
        Stage currentStage = (Stage) patientNameField.getScene().getWindow();
        switchScene(currentStage,ViewFile.HOME_PAGE);
    }




    private void handleConfigureDoctors() {
        try {
            FileUtil.handleConfigureOptions(DataFile.DOCTOR_NAMES, this::popUpAlert);
        } catch (RuntimeException re) {
            Alert alert = Alert.Templates.processFailed("Dosya Okuma", "Gerekli veri dosyaları okunurken hata meydana geldi. " +
                    "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
            popUpAlert(alert);
        }
    }


    private void handleConfigureBrands() {
        try {
            FileUtil.handleConfigureOptions(DataFile.IMPLANT_BRANDS, this::popUpAlert);
        } catch (RuntimeException re) {
            Alert alert = Alert.Templates.processFailed("Dosya Okuma", "Gerekli veri dosyaları okunurken hata meydana geldi. " +
                    "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
            popUpAlert(alert);
        }
    }

    @Override
    protected void disposeEventHandlers() {

        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
        textInputControlListeners.forEach(Runnable::run);
        textInputControlListeners.clear();
        nullifyControllerFields();
    }
}

