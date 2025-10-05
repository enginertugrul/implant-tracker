package com.avalansheee.patient_reminder_logger.controller;


import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.aware.AppointmentServiceAware;
import com.avalansheee.patient_reminder_logger.di.aware.PatientServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicatePatientException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentOverlapInfo;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.patient.PatientViewDTO;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.utils.FileUtil;
import com.avalansheee.patient_reminder_logger.utils.JavaFXUtil;
import io.github.palexdev.materialfx.controls.*;
import io.github.palexdev.materialfx.controls.cell.MFXListCell;

import io.github.palexdev.mfxresources.fonts.MFXFontIcon;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;


import java.time.LocalDate;


import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;





public class InsertionController extends InteractiveController implements AppointmentServiceAware, PatientServiceAware {



    private IAppointmentService appointmentService;
    private IPatientService patientService;
    private int patientId;
    private boolean searchMode = true;
    private final int patientListEntriesPerPage = 4;

    @Override
    public void setAppointmentService(IAppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @Override
    public void setPatientService(IPatientService patientService) {
        this.patientService = patientService;
    }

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
    @FXML private TextField daysToAddField;
    @FXML private MFXComboBox<String> implantBrandChoiceBox;
    @FXML private CheckBox statusCheckBox;

    @FXML private Label scheduledDateLabel;



    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private AnchorPane headerBar;


    @FXML private TextField searchField;
    @FXML private MFXListView<PatientViewDTO> patientListView;
    @FXML private MFXRadioButton patientToggle;
    @FXML private MFXButton resetPatientChoiceButton;
    @FXML private MFXButton clearAppointmentFieldsButton;

    @FXML private Pagination patientPagination;
    @FXML private MFXRectangleToggleNode searchModeToggle;
    @FXML private MFXButton searchButton;


    @FXML
    private void initialize() {


        super.headerBar = headerBar;
        super.closeButton = closeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();

        patientPagination.setMaxPageIndicatorCount(patientListEntriesPerPage);
        patientPagination.currentPageIndexProperty().addListener((observable, oldValue, newValue) ->
                updatePatientList(newValue.intValue() + 1, searchField.getText()));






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


        JavaFXUtil.setNumericTextFormatter(daysToAddField,3,false);
        JavaFXUtil.setNumericTextFormatter(citizenNumberField,11,true);
        JavaFXUtil.setPhoneNumberFormatter(phoneNumberField);

        prepareTextInputControls();
        updateCheckBoxStyle();
        setupSearchBar();

        this.patientListView.features().enableBounceEffect();
        this.patientListView.features().enableSmoothScrolling(0.5F);
        this.patientListView.setCellFactory(patient -> new PatientCellFactory(this.patientListView, patient, this::handlePatientSelection));


        setAdditionPhaseOne();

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
        validationDataMap.put(daysToAddField,new JavaFXUtil.ValidationData(daysToAddPredicate,Optional.empty()));

        JavaFXUtil.highlightInputForPredicates(validationDataMap);



    }



    @FXML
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
        private final MFXButton actionButton;
        private final boolean initialized;

        public PatientCellFactory(MFXListView<PatientViewDTO> listView, PatientViewDTO data, Consumer<PatientViewDTO> onSelect) {
            super(listView, data);

            this.userIcon = new MFXFontIcon("fas-user", 13.0F);
            this.userIcon.getStyleClass().add("user-icon");

            this.nameLabel = new Label();
            this.nameLabel.getStyleClass().add("name-label");
            this.citizenNumberLabel = new Label();
            this.citizenNumberLabel.getStyleClass().add("citizen-number-label");

            this.actionButton = new MFXButton("Seç");
            this.actionButton.getStyleClass().add("action-list-button");
            this.actionButton.setOnAction(e -> {
                if (onSelect != null && getData() != null) {
                    onSelect.accept(getData());
                }
            });

            this.initialized = true;
            render(data);
        }

        @Override
        protected void render(PatientViewDTO data) {
            super.render(data);

            if (!initialized) {
                return;
            }

            this.setPrefHeight(25);
            this.getChildren().clear();

            nameLabel.setText(data != null ? data.getFullName() : "");
            citizenNumberLabel.setText(data != null ? "("+ data.getCitizenNumber().toString()+")" : "");


            HBox cellContent = new HBox();
            cellContent.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            cellContent.setPrefHeight(this.getPrefHeight());
            cellContent.setSpacing(5);


            cellContent.prefWidthProperty().bind(this.widthProperty().subtract(10));


            HBox leftContent = new HBox();
            leftContent.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            leftContent.getChildren().addAll(userIcon, nameLabel,citizenNumberLabel);


            HBox rightContent = new HBox();
            rightContent.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            rightContent.getChildren().add(actionButton);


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

    @FXML
    private void handleSearch() {
        String search = searchField.getText();
        if(search.length() >= 3) {
            setupPatientPagination(search);
        }
    }



    private void setupSearchBar() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            searchButton.setDisable(newValue.length() < 3);
            patientPagination.setDisable(true);
            patientListView.setItems(FXCollections.observableArrayList()); // clear the patientsList
        });
    }

    @FXML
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

            this.patientId = selectedPatientDTO.getId();
        }
    }



    @FXML
    public void handleAddPatient() {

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

    @FXML
    public void handleAddAppointment() {

        try {
            LocalDate recordDate = recordDatePicker.getValue();
            String daysAfterString = daysToAddField.getText();
            String doctorName = doctorChoiceBox.getValue();
            boolean status = statusCheckBox.isSelected();

            LocalDate scheduledDate = appointmentService.calculateScheduledDate(null,recordDate,null, daysAfterString);

            AppointmentFormDTO appointmentFormDTO = new AppointmentFormDTO(
                    recordDate,
                    descriptionField.getText(),
                    doctorName,
                    implantBrandChoiceBox.getValue(),
                    scheduledDate,
                    status
            );

            if (!status) {
                AppointmentOverlapInfo overlappedDTO = appointmentService.getOverlapOnScheduledDate(scheduledDate,doctorName);

                if( overlappedDTO != null) {

                    String contextMsg = "Planlanan tarihte (" + overlappedDTO.getScheduledDate() + ") '"+ doctorName+ "' adlı doktorun "
                            + overlappedDTO.getOverlapCount()+" adet implant randevusu tespit edildi." + "\n"
                            + "Randevuyu aynı güne eklemek istediğinize emin misiniz ?";


                    Alert confirmationAlert = new Alert.Builder(AlertType.CONFIRMATION)
                            .title("")
                            .header("Çakışma")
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


    @FXML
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


    @FXML
    private void clearAppointmentFields() {
        recordDatePicker.setValue(null);
        descriptionField.clear();
        doctorChoiceBox.setValue(null);
        implantBrandChoiceBox.setValue(null);
        daysToAddField.clear();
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

    @FXML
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

    @FXML
    private void handleGoHistory() {
        Stage currentStage = (Stage) appointmentPane.getScene().getWindow();
        switchScene(currentStage, ViewFile.HISTORY_PAGE);
    }

    @FXML
    private void handleGoHome() {
        Stage currentStage = (Stage) headerBar.getScene().getWindow();
        switchScene(currentStage,ViewFile.HOME_PAGE);
    }


    @FXML
    public void handleConfigureDoctors(ActionEvent event) {
        try {
            FileUtil.handleConfigureOptions(DataFile.DOCTOR_NAMES, this::popUpAlert);
        } catch (RuntimeException re) {
            Alert alert = Alert.Templates.processFailed("Dosya Okuma", "Gerekli veri dosyaları okunurken hata meydana geldi. " +
                    "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
            popUpAlert(alert);
        }
    }

    @FXML
    public void handleConfigureBrands(ActionEvent event) {
        try {
            FileUtil.handleConfigureOptions(DataFile.IMPLANT_BRANDS, this::popUpAlert);
        } catch (RuntimeException re) {
            Alert alert = Alert.Templates.processFailed("Dosya Okuma", "Gerekli veri dosyaları okunurken hata meydana geldi. " +
                    "Lütfen yazılım sağlayıcınızla iletişime geçiniz... ");
            popUpAlert(alert);
        }
    }



}

