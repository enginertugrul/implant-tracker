package com.avalansheee.patient_reminder_logger.controller;


import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.aware.AppointmentServiceAware;
import com.avalansheee.patient_reminder_logger.di.aware.PatientServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicatePatientException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.util.DateUtil;
import com.avalansheee.patient_reminder_logger.util.FileUtil;
import com.avalansheee.patient_reminder_logger.util.JavaFXUtil;
import io.github.palexdev.materialfx.controls.*;
import io.github.palexdev.materialfx.controls.cell.MFXListCell;

import io.github.palexdev.mfxresources.fonts.MFXFontIcon;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;

import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;


import java.time.LocalDate;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;





public class InsertionController extends InteractiveController implements AppointmentServiceAware, PatientServiceAware {



    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox headerPane;

    @FXML private AnchorPane patientPaneContainer;
    @FXML private AnchorPane searchPaneContainer;
    @FXML private AnchorPane appointmentPaneContainer;

    @FXML private AnchorPane appointmentPane;
    @FXML private AnchorPane patientPane;
    @FXML private AnchorPane searchPane;

    @FXML private TextField patientNameField;
    @FXML private TextArea descriptionField;
    @FXML private MFXDatePicker recordDatePicker;
    @FXML private TextField phoneNumberField;
    @FXML private TextField citizenNumberField;
    @FXML private MFXComboBox<String> doctorChoiceBox;
    @FXML private TextField daysToAlarmField;
    @FXML private MFXComboBox<String> implantBrandChoiceBox;
    @FXML private CheckBox statusCheckBox;

    @FXML private Label scheduledDateLabel;






    @FXML private TextField searchField;
    @FXML private MFXListView<PatientViewDTO> patientListView;
    @FXML private MFXRadioButton patientToggle;


    @FXML private Pagination patientPagination;
    @FXML private MFXRectangleToggleNode searchModeToggle;

    @FXML private MFXButton resetPatientChoiceButton;
    @FXML private MFXButton clearAppointmentFieldsButton;
    @FXML private MFXButton searchButton;
    @FXML private MFXButton addAppointmentButton;
    @FXML private MFXButton addPatientButton;
    @FXML private MFXButton configureBrandButton;
    @FXML private MFXButton configureDoctorButton;
    @FXML private MFXButton goHomeButton;
    @FXML private MFXButton goHistoryButton;




    private IAppointmentService appointmentService;
    private IPatientService patientService;


    @Override
    public void setAppointmentService(IAppointmentService appointmentService) { this.appointmentService = appointmentService; }

    @Override
    public void setPatientService(IPatientService patientService) { this.patientService = patientService; }


    private Integer patientId;
    private Boolean searchMode = true;
    private final Integer patientListEntriesPerPage = 4;
    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();





    @FXML
    private void initialize() {

        super.headerPane = headerPane;
        super.closeButton = closeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();

        prepareButtons();

        patientPagination.setMaxPageIndicatorCount(patientListEntriesPerPage);
        ChangeListener<Number> patientPaginationListener =
                ( (_, _, newValue) ->updatePatientList(newValue.intValue() + 1, searchField.getText()) );
        patientPagination.currentPageIndexProperty().addListener(patientPaginationListener);
        eventHandlerRemovers.add( ()-> patientPagination.currentPageIndexProperty().removeListener(patientPaginationListener) );



        try{
            FileUtil.loadOptions(DataFile.DOCTOR_NAMES, getClass());
            doctorChoiceBox.setItems(DataFile.DOCTOR_NAMES.getObs());

            FileUtil.loadOptions(DataFile.IMPLANT_BRANDS, getClass());
            implantBrandChoiceBox.setItems(DataFile.IMPLANT_BRANDS.getObs());
        } catch (RuntimeException re) {
            Alert alert = Alert.Templates.processFailed("Dosya Okuma","Gerekli veri dosyaları okunurken hata meydana geldi. " +
                    "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
            popUpAlert(alert);
        }


        JavaFXUtil.setNumericTextFormatter(daysToAlarmField,3,false);
        JavaFXUtil.setNumericTextFormatter(citizenNumberField,11,true);
        JavaFXUtil.setPhoneNumberFormatter(phoneNumberField);

        prepareTextInputControls();
        updateCheckBoxStyle();
        setupSearchBar();

        patientListView.features().enableBounceEffect();
        patientListView.features().enableSmoothScrolling(0.5F);

        patientListView.setCellFactory(patient -> new PatientCellFactory(patientListView, patient, this::handlePatientSelection));


        setAdditionPhaseOne();

    }

    private void prepareButtons() {

        addAppointmentButton.setOnAction(_ -> handleAddAppointment());
        addPatientButton.setOnAction(_ -> handleAddPatient());
        patientToggle.setOnAction(_ -> setupPatientToggle());
        configureBrandButton.setOnAction(_ -> handleConfigureBrands());
        configureDoctorButton.setOnAction(_ -> handleConfigureDoctors());
        clearAppointmentFieldsButton.setOnAction(_ -> clearAppointmentFields());
        searchButton.setOnAction(_ -> handleSearch());
        searchModeToggle.setOnAction(_ -> handleSearchModeToggle());
        resetPatientChoiceButton.setOnAction(_ -> setAdditionPhaseTwo());
        goHomeButton.setOnAction(_ -> handleGoHome());
        goHistoryButton.setOnAction(_ -> handleGoHistory());
        statusCheckBox.setOnAction(_ -> updateCheckBoxStyle());
        searchField.setOnAction(_ -> handleSearch());

        eventHandlerRemovers.add(()-> addAppointmentButton.setOnAction(null));
        eventHandlerRemovers.add(()-> addPatientButton.setOnAction(null));
        eventHandlerRemovers.add(() -> patientToggle.setOnAction(null));
        eventHandlerRemovers.add(()-> configureBrandButton.setOnAction(null));
        eventHandlerRemovers.add(()-> configureDoctorButton.setOnAction(null));
        eventHandlerRemovers.add(()-> clearAppointmentFieldsButton.setOnAction(null));
        eventHandlerRemovers.add(()-> searchButton.setOnAction(null));
        eventHandlerRemovers.add(()->searchModeToggle.setOnAction(null));
        eventHandlerRemovers.add(()-> resetPatientChoiceButton.setOnAction(null));
        eventHandlerRemovers.add(()-> goHomeButton.setOnAction(null));
        eventHandlerRemovers.add(()-> goHistoryButton.setOnAction(null));
        eventHandlerRemovers.add(()-> statusCheckBox.setOnAction(null));
        eventHandlerRemovers.add(()-> searchField.setOnAction(null));
    }



    private void prepareTextInputControls() {

        HashMap<TextInputControl, JavaFXUtil.ValidationData> validationDataMap = new HashMap<>();

        Predicate<String> namePredicate = name -> name.length() < 3 || name.length() > 60;
        Predicate<String> phoneNumberPredicate = phoneNumber -> phoneNumber.length() < 13;
        Predicate<String> citizenNumberPredicate = citizenNumber -> citizenNumber.length() < 11;

        validationDataMap.put(patientNameField,new JavaFXUtil.ValidationData(namePredicate, Optional.empty()));
        validationDataMap.put(phoneNumberField,new JavaFXUtil.ValidationData(phoneNumberPredicate, Optional.empty()));
        validationDataMap.put(citizenNumberField,new JavaFXUtil.ValidationData(citizenNumberPredicate, Optional.empty()));

        Predicate<String> recordDatePredicate = String::isEmpty;
        Predicate<String> descriptionPredicate = description -> description.length() > 255 || description.isEmpty();
        Predicate<String> doctorImplantPredicate = doctorImplant -> doctorImplant.length() > 50 || doctorImplant.isEmpty();
        Predicate<String> daysToAddPredicate = daysToAdd -> daysToAdd.isEmpty() || daysToAdd.equals("0");

        validationDataMap.put(recordDatePicker,new JavaFXUtil.ValidationData(recordDatePredicate,Optional.empty()));
        validationDataMap.put(descriptionField,new JavaFXUtil.ValidationData(descriptionPredicate,Optional.empty()));
        validationDataMap.put(doctorChoiceBox,new JavaFXUtil.ValidationData(doctorImplantPredicate,Optional.empty()));
        validationDataMap.put(implantBrandChoiceBox,new JavaFXUtil.ValidationData(doctorImplantPredicate,Optional.empty()));
        validationDataMap.put(daysToAlarmField,new JavaFXUtil.ValidationData(daysToAddPredicate,Optional.empty()));

        eventHandlerRemovers.addAll(JavaFXUtil.highlightInputForPredicates(validationDataMap)); // assigns listeners to the ui components and adding returned garbage collector list elements to local list

    }




    private void setupPatientToggle() {
        if (patientToggle.isSelected()) {
            setAdditionPhaseTwo();
        } else {
            setAdditionPhaseOne();
        }
    }
    



private static class PatientCellFactory extends MFXListCell<PatientViewDTO> {
    private final MFXFontIcon userIcon;
    private final Label nameLabel;
    private final Label citizenNumberLabel;
    private final MFXButton selectButton;
    private final Consumer<PatientViewDTO> onSelectCallback;

    public PatientCellFactory(MFXListView<PatientViewDTO> listView, PatientViewDTO data, Consumer<PatientViewDTO> onSelect) {
        super(listView, data);

        this.onSelectCallback = onSelect;
        this.userIcon = new MFXFontIcon("fas-user", 13.0F);
        this.userIcon.getStyleClass().add("user-icon");

        this.nameLabel = new Label();
        this.nameLabel.getStyleClass().add("name-label");

        this.citizenNumberLabel = new Label();
        this.citizenNumberLabel.getStyleClass().add("citizen-number-label");

        this.selectButton = new MFXButton("Seç");
        this.selectButton.getStyleClass().add("action-list-button");
        this.selectButton.setOnAction(_ -> {
            if (this.onSelectCallback != null && getData() != null) {
                this.onSelectCallback.accept(getData());
            }
        });

        render(data);
    }

    @Override
    protected void render(PatientViewDTO data) {
        super.render(data);

        if(nameLabel == null) {
            return;
        }

        this.setPrefHeight(25);
        this.getChildren().clear();

        nameLabel.setText(data != null ? data.getFullName() : "");
        citizenNumberLabel.setText(data != null ? "(" + data.getCitizenNumber().toString() + ")" : "");

        HBox cellContent = new HBox();
        cellContent.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        cellContent.setPrefHeight(this.getPrefHeight());
        cellContent.setSpacing(5);

        cellContent.prefWidthProperty().bind(this.widthProperty().subtract(10));

        HBox leftContent = new HBox();
        leftContent.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        leftContent.getChildren().addAll(userIcon, nameLabel, citizenNumberLabel);

        HBox rightContent = new HBox();
        rightContent.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        rightContent.getChildren().add(selectButton);

        HBox.setHgrow(leftContent, Priority.ALWAYS);
        HBox.setHgrow(rightContent, Priority.ALWAYS);

        cellContent.getChildren().addAll(leftContent, rightContent);
        this.getChildren().add(cellContent);
    }
}


    private void setupPatientPagination(String search) {
        long searchResultCount = 0L;

        try {
            searchResultCount = patientService.getSearchResultCountForPagination(search, searchMode);
        }catch (ServiceException se){
            Alert errorAlert = Alert.Templates.processFailed("Aranan Hasta Sayımı",se.getMessage());
            popUpAlert(errorAlert);
        }

        int pageIndex = 0;
        if (searchResultCount > 0) {
            patientPagination.setPageCount((int) Math.ceil((double) searchResultCount / patientListEntriesPerPage));
            patientPagination.setCurrentPageIndex(pageIndex);
            updatePatientList(1, search);
        } else {
            updatePatientList(-1,search);
        }

    }

    private void updatePatientList(int pageIndex, String search) {
        if (pageIndex > 0) {
            try {
                List<PatientViewDTO> patientViewDTOS = patientService.search(pageIndex, patientListEntriesPerPage, search, searchMode);
                patientListView.setItems(FXCollections.observableList(patientViewDTOS));
                patientPagination.setDisable(false);
            } catch (ServiceException se) {
                Alert errorAlert = Alert.Templates.processFailed("Hasta Arama",se.getMessage());
                popUpAlert(errorAlert);
            }
        } else {
            patientListView.setItems(FXCollections.observableArrayList());
            patientPagination.setDisable(true);
        }
    }


    private void handleSearch() {
        String search = searchField.getText();
        if(search.length() >= 3) {
            setupPatientPagination(search);
        }
    }



    private void setupSearchBar() {

        ChangeListener<String> searchFieldListener = (_, _, newValue) -> {
            searchButton.setDisable(newValue.length() < 3);
            patientPagination.setDisable(true);
            patientListView.setItems(FXCollections.observableArrayList()); // clear the patientsList
        };

        searchField.textProperty().addListener(searchFieldListener);
        eventHandlerRemovers.add( () -> searchField.textProperty().removeListener(searchFieldListener));

    }

    private void handleSearchModeToggle() {
        this.searchMode = !searchMode;
        String styleString = searchMode ? "-fx-background-color: #00A36C;" :  "-fx-background-color: #5F8575;";
        searchModeToggle.setStyle(styleString);
        if (searchMode) {
            searchModeToggle.setText("İsim");
            searchField.setPromptText("İsme göre ara ...");
            searchField.setTextFormatter(null);

        } else {
            searchModeToggle.setText("TCKN");
            searchField.setPromptText("TC numarasına göre ara ...");
            JavaFXUtil.setNumericTextFormatter(searchField,11,true);
        }
        searchField.clear();
    }



    private void handlePatientSelection(PatientViewDTO selectedPatientDTO) {
        if (selectedPatientDTO != null) {
            patientNameField.setText(selectedPatientDTO.getFullName());
            citizenNumberField.setText(selectedPatientDTO.getCitizenNumber().toString());
            phoneNumberField.setText(selectedPatientDTO.getPhoneNumber().toString());
            setAdditionPhaseThree();

            patientId = patientService.getPatientIdByCitizenNumber(selectedPatientDTO.getCitizenNumber());
        }
    }



    private void handleAddPatient() {

        try {

            String patientName = patientNameField.getText();
            String citizenNumber = citizenNumberField.getText();
            String phoneNumber = phoneNumberField.getText().replaceAll(" ", "");

            PatientFormDTO patientFormDTO = new PatientFormDTO(citizenNumber, patientName, phoneNumber);

            patientService.createPatient(patientFormDTO);
            Alert successAlert = Alert.Templates.processSucceed("Hasta Ekleme", patientFormDTO.getFullName()
                    + " isimli hasta başarıyla eklendi.");

            popUpAlert(successAlert);

            setAdditionPhaseTwo();

        } catch (IllegalArgumentException | DuplicatePatientException | ServiceException e) {
            Alert errorAlert = Alert.Templates.processFailed("Hasta Ekleme", e.getMessage());
            popUpAlert(errorAlert);
        }

    }

    private void handleAddAppointment() {

        try {
            LocalDate recordDate = recordDatePicker.getValue();
            String daysToAlarm = daysToAlarmField.getText();
            String doctorName = doctorChoiceBox.getValue();
            boolean status = statusCheckBox.isSelected();

            LocalDate scheduledDate = appointmentService.calculateScheduledDate(null,recordDate,null, daysToAlarm);

            AppointmentFormDTO appointmentFormDTO = new AppointmentFormDTO(
                    recordDate,
                    descriptionField.getText(),
                    doctorName,
                    implantBrandChoiceBox.getValue(),
                    scheduledDate,
                    status
            );

            if (!status) {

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

            appointmentService.createAppointment(appointmentFormDTO, this.patientId);

            Alert successAlert = Alert.Templates.processSucceed("Randevu Ekleme",
                    patientNameField.getText() +" isimli hasta için randevu başarıyla oluşturuldu.");
            popUpAlert(successAlert);
            setAdditionPhaseOne();


        }catch (IllegalArgumentException | ServiceException e) {
            Alert errorAlert = Alert.Templates.processFailed("Randevu Ekleme", e.getMessage());
            popUpAlert(errorAlert);
        }

    }



    private void updateCheckBoxStyle() {
        if (statusCheckBox.isSelected()) {
            statusCheckBox.setText("Verildi.");
            statusCheckBox.setStyle("-fx-text-fill: green; -fx-mark-color: green;");
        } else {
            statusCheckBox.setText("Verilmedi.");
            statusCheckBox.setStyle("-fx-text-fill: red; -fx-mark-color: red;");
        }
    }




    private void clearPatientFields() {
        patientNameField.clear();
        citizenNumberField.clear();
        phoneNumberField.clear();
        searchField.clear();
    }



    private void clearAppointmentFields() {
        recordDatePicker.setValue(null);
        descriptionField.clear();
        doctorChoiceBox.setValue(null);
        implantBrandChoiceBox.setValue(null);
        daysToAlarmField.clear();
        statusCheckBox.setSelected(false);
    }



    private void setAdditionPhaseOne() {
        clearAppointmentFields();
        clearPatientFields();

        patientToggle.setDisable(false);
        patientToggle.setSelected(false);
        patientToggle.setStyle("-fx-text-fill: green;");

        patientPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
        searchPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
        appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");

        searchPane.setDisable(true);
        searchPane.setOpacity(0.5);
        patientPane.setDisable(false);
        appointmentPane.setDisable(true);

        resetPatientChoiceButton.setDisable(true);
        clearAppointmentFieldsButton.setDisable(true);
    }


    private void setAdditionPhaseTwo() {

        patientToggle.setDisable(false);
        patientToggle.setSelected(true);
        patientToggle.setStyle("-fx-text-fill: red;");

        patientPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
        searchPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
        appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");

        searchPane.setDisable(false);
        searchPane.setOpacity(1);
        patientPane.setDisable(true);
        appointmentPane.setDisable(true);

        clearPatientFields();
        clearAppointmentFields();

        resetPatientChoiceButton.setDisable(true);
        clearAppointmentFieldsButton.setDisable(true);
    }

    private void setAdditionPhaseThree() {

        recordDatePicker.setValue(null);
        patientToggle.setDisable(true);
        patientToggle.setStyle("-fx-text-fill: yellow;");

        patientPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
        searchPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
        appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-active");

        searchPane.setDisable(true);
        searchPane.setOpacity(0.5);
        patientPane.setDisable(true);
        appointmentPane.setDisable(false);

        resetPatientChoiceButton.setDisable(false);
        clearAppointmentFieldsButton.setDisable(false);

    }



    private void handleGoHistory() {

        patientListView.getSelectionModel().clearSelection();
        patientListView.setItems(null);
        patientListView.setCellFactory(null);

        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        Platform.runLater(()->{
            Stage currentStage = (Stage) appointmentPane.getScene().getWindow();
            switchScene(currentStage, ViewFile.HISTORY_PAGE);
        });

    }


    private void handleGoHome() {

        patientListView.getSelectionModel().clearSelection();
        patientListView.setItems(null);
        patientListView.setCellFactory(null);


        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        Platform.runLater(()->{
            Stage currentStage = (Stage) appointmentPane.getScene().getWindow();
            switchScene(currentStage, ViewFile.HOME_PAGE);
        });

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
        nullifyControllerFields();
    }
}

