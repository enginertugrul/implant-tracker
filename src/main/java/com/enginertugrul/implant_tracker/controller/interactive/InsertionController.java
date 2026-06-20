package com.enginertugrul.implant_tracker.controller.interactive;


import com.enginertugrul.implant_tracker.ui.InputValidator;
import com.enginertugrul.implant_tracker.ui.alert.Alert;
import com.enginertugrul.implant_tracker.di.InjectService;
import com.enginertugrul.implant_tracker.enums.DropdownOption;
import com.enginertugrul.implant_tracker.enums.ViewFile;
import com.enginertugrul.implant_tracker.exception.DuplicatePatientException;
import com.enginertugrul.implant_tracker.exception.ServiceException;
import com.enginertugrul.implant_tracker.model.dto.appointment.AppointmentFormDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientFormDTO;
import com.enginertugrul.implant_tracker.model.dto.patient.PatientViewDTO;
import com.enginertugrul.implant_tracker.service.appointment.IAppointmentService;
import com.enginertugrul.implant_tracker.service.patient.IPatientService;
import com.enginertugrul.implant_tracker.ui.alert.AlertType;
import com.enginertugrul.implant_tracker.ui.util.CheckBoxUtil;
import com.enginertugrul.implant_tracker.ui.util.DropdownOptionUtil;
import com.enginertugrul.implant_tracker.ui.util.TextFormatterUtil;
import com.enginertugrul.implant_tracker.util.*;
import io.github.palexdev.materialfx.controls.*;
import io.github.palexdev.materialfx.controls.cell.MFXListCell;

import io.github.palexdev.mfxresources.fonts.MFXFontIcon;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;

import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.time.LocalDate;


import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;


public class InsertionController extends InteractiveController {



    @FXML private BorderPane mainPane;
    @FXML private HBox titlePane;
    @FXML private Label titleLabel;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBarButton;
    @FXML private MFXButton toTrayButton;


    @FXML private AnchorPane patientPaneContainer;
    @FXML private AnchorPane searchPaneContainer;
    @FXML private AnchorPane appointmentPaneContainer;

    @FXML private AnchorPane appointmentPane;
    @FXML private AnchorPane patientPane;
    @FXML private AnchorPane searchPane;

    @FXML private MFXTextField patientNameField;
    @FXML private TextArea descriptionField;
    @FXML private MFXDatePicker recordDatePicker;
    @FXML private MFXTextField phoneNumberField;
    @FXML private MFXTextField citizenNumberField;
    @FXML private MFXComboBox<String> doctorChoiceBox;
    @FXML private MFXTextField daysToAlarmField;
    @FXML private MFXComboBox<String> implantBrandChoiceBox;
    @FXML private MFXCheckbox statusCheckBox;
    @FXML private Label statusInfoLabel;

    @FXML private Label scheduledDateLabel;



    private static final Logger LOGGER = LoggerFactory.getLogger(InsertionController.class);


    @FXML private MFXTextField searchField;
    @FXML private MFXListView<PatientViewDTO> patientListView;
    @FXML private MFXRadioButton existingPatientRadio;
    @FXML private MFXRadioButton newPatientRadio;

    @FXML private Pagination patientPagination;

    @FXML private MFXRadioButton nameRadioButton;
    @FXML private MFXRadioButton citizenNumberRadioButton;


    @FXML private MFXButton resetPatientChoiceButton;
    @FXML private MFXButton clearAppointmentFieldsButton;
    @FXML private MFXButton searchButton;
    @FXML private MFXButton addAppointmentButton;
    @FXML private MFXButton addPatientButton;
    @FXML private MFXButton configureBrandButton;
    @FXML private MFXButton configureDoctorButton;
    @FXML private MFXButton goHomeButton;
    @FXML private MFXButton goHistoryButton;




    @InjectService
    private IAppointmentService appointmentService;

    @InjectService
    private IPatientService patientService;



    private Integer patientId;
    private Boolean searchMode = true;
    private final Integer ENTRIES_PER_PAGE_FOR_PATIENT_LIST = 4;
    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();





    @FXML
    private void initialize() {

        curveEdgesOnRegion(mainPane,25 ,25);
        enableWindowDraggingOnPane(titlePane);
        enableHideToTrayOnButton(toTrayButton);
        enableToTaskBarOnButton(toTaskBarButton);
        enableCloseOnButton(closeButton);

        setupButtons();

        patientPagination.setMaxPageIndicatorCount(ENTRIES_PER_PAGE_FOR_PATIENT_LIST);
        ChangeListener<Number> patientPaginationListener =
                ( (observableValue, oldValue, newValue) ->updatePatientList(newValue.intValue() + 1, searchField.getText()) );
        patientPagination.currentPageIndexProperty().addListener(patientPaginationListener);
        eventHandlerRemovers.add( ()-> patientPagination.currentPageIndexProperty().removeListener(patientPaginationListener) );

        DropdownOptionUtil.loadOptions(DropdownOption.DOCTOR_NAMES, getClass(), this::popUpAlert);
        doctorChoiceBox.setItems(DropdownOption.DOCTOR_NAMES.getObs());

        DropdownOptionUtil.loadOptions(DropdownOption.IMPLANT_BRANDS, getClass(), this::popUpAlert);
        implantBrandChoiceBox.setItems(DropdownOption.IMPLANT_BRANDS.getObs());

        TextFormatterUtil.setNumericTextFormatter(daysToAlarmField,3,false);
        TextFormatterUtil.setNumericTextFormatter(citizenNumberField,11,true);
        TextFormatterUtil.setPhoneNumberFormatter(phoneNumberField);

        setupInputControls();
        setupSearchBar();

        patientListView.features().enableBounceEffect();
        patientListView.features().enableSmoothScrolling(0.5F);
        patientListView.setCellFactory(patient -> new PatientCellFactory(patientListView, patient, this::handlePatientSelection));



        newPatientRadio.setSelected(true);
    }

    private void setupButtons() {

        addAppointmentButton.setOnAction(e -> handleAddAppointment());
        addPatientButton.setOnAction(e -> handleAddPatient());


        final ToggleGroup patientTypeGroup = new ToggleGroup();
        newPatientRadio.setToggleGroup(patientTypeGroup);
        existingPatientRadio.setToggleGroup(patientTypeGroup);

        ChangeListener<Toggle> patientTypeListener = (observableValue , oldValue, newValue) -> {
            if (newValue == newPatientRadio) {
                setInsertionPhaseOne();
            } else if (newValue == existingPatientRadio) {
                setInsertionPhaseTwo();
            }
        };

        patientTypeGroup.selectedToggleProperty().addListener(patientTypeListener);



        configureBrandButton.setOnAction(e-> DropdownOptionUtil.handleConfigureOptions(DropdownOption.IMPLANT_BRANDS, this::popUpAlert, "Insertion.css"));
        configureDoctorButton.setOnAction( e-> DropdownOptionUtil.handleConfigureOptions(DropdownOption.DOCTOR_NAMES, this::popUpAlert, "Insertion.css"));
        clearAppointmentFieldsButton.setOnAction(e -> clearAppointmentFields());
        searchButton.setOnAction(e -> handleSearch());
        resetPatientChoiceButton.setOnAction(e -> setInsertionPhaseTwo());
        goHomeButton.setOnAction(e -> handleGoHome());
        goHistoryButton.setOnAction(e -> handleGoHistory());
        searchField.setOnAction(e -> handleSearch());

        eventHandlerRemovers.add(()-> addAppointmentButton.setOnAction(null));
        eventHandlerRemovers.add(()-> addPatientButton.setOnAction(null));
        eventHandlerRemovers.add(()-> configureBrandButton.setOnAction(null));
        eventHandlerRemovers.add(()-> configureDoctorButton.setOnAction(null));
        eventHandlerRemovers.add(()-> clearAppointmentFieldsButton.setOnAction(null));
        eventHandlerRemovers.add(()-> searchButton.setOnAction(null));
        eventHandlerRemovers.add(()-> resetPatientChoiceButton.setOnAction(null));
        eventHandlerRemovers.add(()-> goHomeButton.setOnAction(null));
        eventHandlerRemovers.add(()-> goHistoryButton.setOnAction(null));
        eventHandlerRemovers.add(()-> searchField.setOnAction(null));
        eventHandlerRemovers.add(()-> patientTypeGroup.selectedToggleProperty().removeListener(patientTypeListener));
    }



    private void setupInputControls() {

        eventHandlerRemovers.add( InputValidator.register(patientNameField ,
                name -> name.length() < 3 || name.length() > 60 ));

        eventHandlerRemovers.add( InputValidator.register(phoneNumberField,
                phoneNumber -> phoneNumber.length() < 13 ));
        eventHandlerRemovers.add( InputValidator.register(citizenNumberField,
                citizenNumber -> citizenNumber.length() < 11));

        eventHandlerRemovers.add( InputValidator.register(recordDatePicker,
                String::isEmpty ));

        eventHandlerRemovers.add( InputValidator.register(descriptionField,
                description -> description.length() > 255 || description.isEmpty()));

        eventHandlerRemovers.add( InputValidator.register(doctorChoiceBox,
                doctorName -> doctorName.length() > 50 || doctorName.isEmpty()));

        eventHandlerRemovers.add( InputValidator.register(implantBrandChoiceBox,
                implantBrand -> implantBrand.length() > 50 || implantBrand.isEmpty()));

        eventHandlerRemovers.add( InputValidator.register(daysToAlarmField,
                daysToAdd -> daysToAdd.isEmpty() || daysToAdd.equals("0") ));


        statusCheckBox.setOnAction(e -> updateCheckBoxStyle());
        updateCheckBoxStyle();
        eventHandlerRemovers.add(()-> statusCheckBox.setOnAction(null));
    }



    private void updateCheckBoxStyle() {
        // Repurpose the 'indeterminate' state to visually act as 'false' state
        // so a custom font icon can be applied via CSS.
        if (statusCheckBox.isIndeterminate()) {
            statusCheckBox.setText("Verilmedi.");
            statusCheckBox.getStyleClass().removeIf(s-> s.equals("status-box-invalid"));
            statusCheckBox.getStyleClass().add("status-box-indeterminate");
            statusInfoLabel.setText("İşaretlemeniz halinde randevuya hatırlatıcı alarm atanır.");
        } else if (statusCheckBox.isSelected()) {
            statusCheckBox.setText("Verildi.");
            statusCheckBox.getStyleClass().removeIf( s-> s.equals("status-box-indeterminate"));
            statusCheckBox.getStyleClass().add("status-box-determinate");
            statusInfoLabel.setText("İşaretlemeniz halinde randevu, biten tablosuna geçer ve hatırlatıcı alarmı kapatılır.");
        } else if(!statusCheckBox.isSelected() && !statusCheckBox.isIndeterminate()) {
            statusCheckBox.setText("-------------------");
            statusCheckBox.getStyleClass().removeIf(s-> s.equals("status-box-determinate") || s.equals("status-box-indeterminate"));
            statusCheckBox.getStyleClass().add("status-box-invalid");
            statusInfoLabel.setText("");
        }

    }


    private void setupSearchBar() {

        final ToggleGroup toggleGroup = new ToggleGroup();
        nameRadioButton.toggleGroupProperty().set(toggleGroup);
        citizenNumberRadioButton.toggleGroupProperty().set(toggleGroup);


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

        toggleGroup.selectedToggleProperty().addListener(searchTypeListener);
        eventHandlerRemovers.add(()-> toggleGroup.selectedToggleProperty().removeListener(searchTypeListener));




        ChangeListener<String> searchFieldListener = (observableValue, oldValue, newValue) -> {
            searchButton.setDisable(newValue.length() < 3);
            patientPagination.setDisable(true);
            patientListView.setItems(FXCollections.observableArrayList()); // clear the patientsList
        };

        searchField.textProperty().addListener(searchFieldListener);
        eventHandlerRemovers.add( () -> searchField.textProperty().removeListener(searchFieldListener));

    }




private static class PatientCellFactory extends MFXListCell<PatientViewDTO> {
    private final MFXFontIcon userIcon;
    private final Label nameLabel;
    private final Label citizenNumberLabel;
    private final MFXButton selectButton;
    private final Consumer<PatientViewDTO> onSelectCallback;

    public PatientCellFactory(MFXListView<PatientViewDTO> listView, PatientViewDTO data, Consumer<PatientViewDTO> onSelect) {
        super(listView, data);

        onSelectCallback = onSelect;
        userIcon = new MFXFontIcon("fas-user", 13.0F);
        userIcon.getStyleClass().add("user-icon");

        nameLabel = new Label();
        nameLabel.getStyleClass().add("name-label");

        citizenNumberLabel = new Label();
        citizenNumberLabel.getStyleClass().add("citizen-number-label");

        selectButton = new MFXButton("Seç");
        selectButton.getStyleClass().add("action-list-button");
        selectButton.setOnAction(e -> {
            if (onSelectCallback != null && getData() != null) {
                onSelectCallback.accept(getData());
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

        setPrefHeight(25);
        getChildren().clear();

        nameLabel.setText(data != null ? data.getFullName() : "");
        citizenNumberLabel.setText(data != null ? "(" + data.getCitizenNumber().toString() + ")" : "");

        HBox cellContent = new HBox();
        cellContent.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        cellContent.setPrefHeight(getPrefHeight());
        cellContent.setSpacing(5);

        cellContent.prefWidthProperty().bind(widthProperty().subtract(10));

        HBox leftContent = new HBox();
        leftContent.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        leftContent.getChildren().addAll(userIcon, nameLabel, citizenNumberLabel);

        HBox rightContent = new HBox();
        rightContent.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        rightContent.getChildren().add(selectButton);

        HBox.setHgrow(leftContent, Priority.ALWAYS);
        HBox.setHgrow(rightContent, Priority.ALWAYS);

        cellContent.getChildren().addAll(leftContent, rightContent);
        getChildren().add(cellContent);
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
            patientPagination.setPageCount((int) Math.ceil((double) searchResultCount / ENTRIES_PER_PAGE_FOR_PATIENT_LIST));
            patientPagination.setCurrentPageIndex(pageIndex);
            updatePatientList(1, search);
        } else {
            updatePatientList(-1,search);
        }

    }

    private void updatePatientList(int pageIndex, String search) {
        if (pageIndex > 0) {
            try {
                List<PatientViewDTO> patientViewDTOS = patientService.search(pageIndex, ENTRIES_PER_PAGE_FOR_PATIENT_LIST, search, searchMode);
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


    private void handlePatientSelection(PatientViewDTO selectedPatientDTO) {
        if (selectedPatientDTO != null) {
            patientNameField.setText(selectedPatientDTO.getFullName());
            citizenNumberField.setText(selectedPatientDTO.getCitizenNumber().toString());
            phoneNumberField.setText(selectedPatientDTO.getPhoneNumber().toString());
            try {
                patientId = patientService.getPatientIdByCitizenNumber(selectedPatientDTO.getCitizenNumber());
            } catch (ServiceException | IllegalArgumentException ex) {
                Alert errorAlert = Alert.Templates.processFailed("Hasta yükleme", ex.getMessage());
                popUpAlert(errorAlert);
                setInsertionPhaseTwo();
            }
            setInsertionPhaseThree();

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

            setInsertionPhaseTwo();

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

              // Note: CheckBoxUtil maps 'Indeterminate' to 'false' to bypass a MaterialFX
              // icon limitation. Unselected evaluates to 'null'.
            Boolean status = CheckBoxUtil.getCheckBoxStatus(statusCheckBox);


            LocalDate scheduledDate = appointmentService.calculateScheduledDate(null,recordDate,null, daysToAlarm);

            AppointmentFormDTO appointmentFormDTO = new AppointmentFormDTO(
                    recordDate,
                    descriptionField.getText(),
                    doctorName,
                    implantBrandChoiceBox.getValue(),
                    scheduledDate,
                    status
            );

            if (Boolean.FALSE.equals(status)) {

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
            setInsertionPhaseOne();


        }catch (IllegalArgumentException | ServiceException e) {
            Alert errorAlert = Alert.Templates.processFailed("Randevu Ekleme", e.getMessage());
            popUpAlert(errorAlert);
        }

    }







    private void setInsertionPhaseOne() {

        titleLabel.setText("İmplant Takibi - Hasta Ekle");

        clearAppointmentFields();
        clearPatientFields();
        newPatientRadio.setSelected(true);

        patientPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
        searchPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
        appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");

        searchPane.setDisable(true);
        searchPane.setOpacity(0.5);

        patientPane.setDisable(false);
        patientPane.setOpacity(1);

        appointmentPane.setDisable(true);
        appointmentPane.setOpacity(0.5);

        resetPatientChoiceButton.setDisable(true);
        clearAppointmentFieldsButton.setDisable(true);
        patientPagination.setDisable(true);

        existingPatientRadio.setDisable(false);
        newPatientRadio.setDisable(false);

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
        statusCheckBox.setIndeterminate(false);
        statusCheckBox.setSelected(false);
        updateCheckBoxStyle();
    }



    private void setInsertionPhaseTwo() {

        titleLabel.setText("İmplant Takibi - Hasta Bul");

        nameRadioButton.setSelected(true);
        existingPatientRadio.setSelected(true);

        patientPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
        searchPaneContainer.getStyleClass().setAll("section-container", "section-container-active");
        appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");


        searchPane.setDisable(false);
        searchPane.setOpacity(1);

        patientPane.setDisable(true);
        patientPane.setOpacity(0.5);

        appointmentPane.setDisable(true);
        appointmentPane.setOpacity(0.5);


        clearPatientFields();
        clearAppointmentFields();
        patientListView.getSelectionModel().clearSelection();

        resetPatientChoiceButton.setDisable(true);
        clearAppointmentFieldsButton.setDisable(true);
        existingPatientRadio.setDisable(false);
        newPatientRadio.setDisable(false);

    }

    private void setInsertionPhaseThree() {

        titleLabel.setText("İmplant Takibi - Randevu Ekle");

        recordDatePicker.setValue(null);

        patientPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
        searchPaneContainer.getStyleClass().setAll("section-container", "section-container-inactive");
        appointmentPaneContainer.getStyleClass().setAll("section-container", "section-container-active");

        searchPane.setDisable(true);
        searchPane.setOpacity(0.5);

        patientPane.setDisable(true);
        patientPane.setOpacity(0.5);


        appointmentPane.setDisable(false);
        appointmentPane.setOpacity(1);

        resetPatientChoiceButton.setDisable(false);
        clearAppointmentFieldsButton.setDisable(false);
        newPatientRadio.setDisable(true);
        existingPatientRadio.setDisable(true);

    }


    private void handleGoHistory() {
        cleanUpListViewCells();
        Platform.runLater(() -> {
            Stage currentStage = (Stage) appointmentPane.getScene().getWindow();
            switchScene(currentStage, ViewFile.HISTORY_PAGE);
        });
    }


    private void handleGoHome() {
        cleanUpListViewCells();
        Platform.runLater(() -> {
            Stage currentStage = (Stage) appointmentPane.getScene().getWindow();
            switchScene(currentStage, ViewFile.HOME_PAGE);
        });
    }

    private void cleanUpListViewCells() {
        try {
            patientListView.getSelectionModel().clearSelection();
            patientListView.setItems(FXCollections.observableArrayList());
            patientListView.setCellFactory(null);

            Thread.sleep(200);
        } catch (InterruptedException e) {
            LOGGER.error(e.getMessage());
        }
    }

    @Override
    protected void disposeEventHandlers() {
        doctorChoiceBox.setItems(FXCollections.emptyObservableList());
        implantBrandChoiceBox.setItems(FXCollections.emptyObservableList());
        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
    }
}

