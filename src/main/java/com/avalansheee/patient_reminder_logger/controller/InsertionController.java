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
import com.avalansheee.patient_reminder_logger.model.entity.Patient;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.utils.DateUtil;
import io.github.palexdev.materialfx.controls.*;
import io.github.palexdev.materialfx.controls.cell.MFXListCell;

import io.github.palexdev.mfxresources.fonts.MFXFontIcon;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;

import javafx.scene.control.*;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;


import java.util.List;
import java.util.function.Consumer;
import java.util.stream.Collectors;




public class InsertionController extends InteractiveController implements AppointmentServiceAware, PatientServiceAware {



    private IAppointmentService appointmentService;
    private IPatientService patientService;
    private Patient selectedPatient;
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
    @FXML private DatePicker recordDatePicker;
    @FXML private TextField phoneNumberField;
    @FXML private Label phoneNumberDigitWarningLabel;
    @FXML private TextField citizenNumberField;
    @FXML private Label citizenNumberDigitWarningLabel;
    @FXML private MFXComboBox<String> doctorChoiceBox;
    @FXML private TextField daysAfterField;
    @FXML private MFXComboBox<String> implantBrandChoiceBox;
    @FXML private CheckBox statusCheckBox;

    @FXML private Label calculatedScheduledDateLabel;



    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private AnchorPane headerBar;


    private final ObservableList<String> doctorOptions = FXCollections.observableArrayList("Doctor1", "Doctor2");
    private final String doctorsFilePath = "src/main/resources/doctors.txt";

    private final ObservableList<String> brandOptions = FXCollections.observableArrayList("Brand1");
    private final String brandsFilePath = "src/main/resources/implant-brands.txt";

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

        addTextFieldListeners(patientNameField);
        addTextFieldListeners(descriptionField);
        addTextFieldListeners(phoneNumberField);
        addTextFieldListeners(citizenNumberField);
        addCBoxListeners(doctorChoiceBox);
        addCBoxListeners(implantBrandChoiceBox);
        addTextFieldListeners(recordDatePicker.getEditor());


        updateCheckBoxStyle();


        statusCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> updateCheckBoxStyle());


        loadDoctorOptions();
        doctorChoiceBox.setItems(doctorOptions);
        if (!doctorOptions.isEmpty()) {
            doctorChoiceBox.setValue(doctorOptions.get(0));
        }

        loadBrandOptions();
        implantBrandChoiceBox.setItems(brandOptions);
        if (!brandOptions.isEmpty()) {
            implantBrandChoiceBox.setValue(brandOptions.get(0));
        }


        phoneNumberField.setTextFormatter(new javafx.scene.control.TextFormatter<>(change -> {
            String newText = change.getControlNewText();
            if (newText.matches("\\d{0,10}")) {
                return change;
            } else {
                return null;
            }
        }));

        citizenNumberField.setTextFormatter(new javafx.scene.control.TextFormatter<>(c -> {
            String newText = c.getControlNewText();
            if (newText.matches("\\d{0,11}")) {
                return c;
            } else {
                return null;
            }
        }));

        daysAfterField.setTextFormatter(new javafx.scene.control.TextFormatter<>(c -> {
            String newText = c.getControlNewText();
            if (newText.matches("\\d{0,3}")) {
                return c;
            } else {
                return null;
            }
        }));



        daysAfterField.textProperty().addListener((observable, oldValue, newValue) -> organizeDateFields());


        setupSearchBar();

        this.patientListView.features().enableBounceEffect();
        this.patientListView.features().enableSmoothScrolling(0.5F);
        this.patientListView.setCellFactory(patient -> new PatientCellFactory(this.patientListView, patient, this::handlePatientSelection));


        patientToggle.setOnMouseClicked(event -> setupPatientToggle());

        setAdditionPhaseOne();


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
            searchField.setTextFormatter(new TextFormatter<String>(change -> {
                String newText = change.getControlNewText();
                if (newText.matches("\\d*")) {
                    return change;
                }
                return null;
            }));
        }
        searchField.clear();
    }



    private void handlePatientSelection(PatientViewDTO selectedPatientDTO) {
        if (selectedPatientDTO != null) {
            patientNameField.setText(selectedPatientDTO.getFullName());
            citizenNumberField.setText(selectedPatientDTO.getCitizenNumber().toString());
            phoneNumberField.setText(selectedPatientDTO.getPhoneNumber().toString());
            setAdditionPhaseThree();
            try {
                this.selectedPatient = patientService.getPatientById(selectedPatientDTO.getId());
            }catch (ServiceException se){
                Alert errorAlert = Alert.Templates.processFailed("Hasta Seçim",se.getMessage());
                popUpAlert(errorAlert);
            }

        }
    }

    @FXML
    private void handleResetPatientChoice() {
        setAdditionPhaseTwo();
    }










    @FXML
    public void handleAddPatient() {

        String patientName = patientNameField.getText();
        String citizenNumber = citizenNumberField.getText();
        String phoneNumber = phoneNumberField.getText();

        PatientFormDTO patientFormDTO = new PatientFormDTO(citizenNumber, patientName, phoneNumber);

        try {
            patientService.createPatient(patientFormDTO);
            Alert successAlert = Alert.Templates.processSucceed("Hasta Ekleme", patientFormDTO.getFullName()
                    + " isimli hasta başarıyla eklendi.");

            popUpAlert(successAlert);
        } catch (IllegalArgumentException | DuplicatePatientException | ServiceException e) {
            Alert errorAlert = Alert.Templates.processFailed("Hasta Ekleme", e.getMessage());
            popUpAlert(errorAlert);
            return;
        }



        setAdditionPhaseTwo();

    }

    @FXML
    public void handleAddAppointment() {

        LocalDate recordDate = recordDatePicker.getValue();
        String daysAfterString = daysAfterField.getText();
        String doctorName = doctorChoiceBox.getValue();

        AppointmentFormDTO appointmentFormDTO = new AppointmentFormDTO(
                recordDate,
                descriptionField.getText(),
                doctorName,
                implantBrandChoiceBox.getValue(),
                daysAfterString,
                statusCheckBox.isSelected()
        );

        try {
            AppointmentOverlapInfo overlappedDTO = appointmentService.getNumberOfOverlaps(recordDate,daysAfterString,doctorName);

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


            appointmentService.createAppointment(appointmentFormDTO,selectedPatient);



            Alert successAlert = Alert.Templates.processSucceed("Randevu Ekleme",
                    selectedPatient.getFullName() + " isimli hasta için randevu başarıyla oluşturuldu.");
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







    private void organizeDateFields() {
        if (recordDatePicker.getValue() == null) {
            calculatedScheduledDateLabel.setText("Tarih Seçilmedi");
            calculatedScheduledDateLabel.setStyle("-fx-text-fill: black;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 12px;");
            return;
        }

        if (daysAfterField.getText().isEmpty()) {
            calculatedScheduledDateLabel.setText("Gün Sayısı Girilmedi");
            calculatedScheduledDateLabel.setStyle("-fx-text-fill: black;" +
                    "-fx-font-weight: bold;" +
                    "-fx-font-size: 12px;");
            daysAfterField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
        } else {
            daysAfterField.setStyle("-fx-effect: dropshadow(three-pass-box, green, 10, 0, 0, 0);");
            LocalDate calculatedDate = DateUtil.addDays(recordDatePicker.getValue(), Integer.parseInt(daysAfterField.getText()));
            calculatedScheduledDateLabel.setText(DateUtil.formatDate(calculatedDate));
            calculatedScheduledDateLabel.setStyle("-fx-text-fill: green;" +
                    "-fx-font-size: 15px;");
        }

    }





    private void addTextFieldListeners(TextInputControl textField) {
        textField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.isEmpty()) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");

            } else if (textField == phoneNumberField && !newValue.matches("\\d{10}")) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
                phoneNumberDigitWarningLabel.setVisible(true);
            } else if (textField == citizenNumberField && !newValue.matches("\\d{11}")) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
                citizenNumberDigitWarningLabel.setVisible(true);
            } else if (textField == descriptionField && observable.getValue().length()>250) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
            } else if (textField == patientNameField && observable.getValue().length()>60) {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);");
            }else {
                textField.setStyle("-fx-effect: dropshadow(three-pass-box, green, 10, 0, 0, 0);");

                if (textField == phoneNumberField && newValue.matches("\\d{10}")) {
                    phoneNumberDigitWarningLabel.setVisible(false);
                } else if (textField == citizenNumberField && newValue.matches("\\d{11}")) {
                    citizenNumberDigitWarningLabel.setVisible(false);
                }
            }
        });
    }

    private void addCBoxListeners(MFXComboBox<String> cBox) {
        cBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == null || observable.getValue().length()>50) {
                cBox.setStyle("-fx-effect: dropshadow(three-pass-box, red, 10, 0, 0, 0);-fx-focus-color: transparent;");
            }else {
                cBox.setStyle("-fx-effect: dropshadow(three-pass-box, green, 10, 0, 0, 0);-fx-focus-color: transparent;");
            }
        });
    }

    private void clearPatientFields() {
        patientNameField.clear();
        citizenNumberField.clear();
        phoneNumberField.clear();
        searchField.clear();
    }

    @FXML
    private void clearAppointmentFields() {
        recordDatePicker.setValue(LocalDate.now());
        descriptionField.clear();
        doctorChoiceBox.setValue(null);
        implantBrandChoiceBox.setValue(null);
        daysAfterField.clear();
        statusCheckBox.setSelected(false);

    }



    private void setAdditionPhaseOne() {
        clearAppointmentFields();
        clearPatientFields();

        citizenNumberDigitWarningLabel.setVisible(true);
        phoneNumberDigitWarningLabel.setVisible(true);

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
        citizenNumberDigitWarningLabel.setVisible(false);
        phoneNumberDigitWarningLabel.setVisible(false);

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
        recordDatePicker.setValue(LocalDate.now());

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

        organizeDateFields();
    }

    @FXML
    private void handleGoToHistory() {

        Stage currentStage = (Stage) appointmentPane.getScene().getWindow();
        switchScene(currentStage, ViewFile.HISTORY_PAGE);

    }

    @FXML
    private void handleGoToHome() {

        Stage currentStage = (Stage) headerBar.getScene().getWindow();
        switchScene(currentStage,ViewFile.HOME_PAGE);

    }






    @FXML
    public void handleConfigureDoctors(ActionEvent event) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Doktor Yapılandır");

        VBox dialogContent = new VBox(10);
        dialogContent.setPrefWidth(300);

        TextField newDoctorField = new TextField();
        newDoctorField.setPromptText("Doktor Adı Giriniz ...");

        ListView<String> doctorListView = new ListView<>(doctorOptions);
        doctorListView.setPrefHeight(150);

        Button addDoctorButton = new Button("Doktor Ekle");
        addDoctorButton.setOnAction(e -> {
            String newDoctor = newDoctorField.getText().trim();
            if (!newDoctor.isEmpty() && !doctorOptions.contains(newDoctor)) {
                doctorOptions.add(newDoctor);
                saveDoctorOptions();
                newDoctorField.clear();
            } else {
                Alert alert = Alert.Templates.processFailed("Doktor Ekleme","Lütfen alanı boş bırakmadan tekrar deneyiniz.");
                popUpAlert(alert);
            }
        });

        Button removeDoctorButton = new Button("Seçili Doktoru Kaldır");
        removeDoctorButton.setOnAction(e -> {
            String selectedDoctor = doctorListView.getSelectionModel().getSelectedItem();
            if (selectedDoctor != null) {
                doctorOptions.remove(selectedDoctor);
                saveDoctorOptions();
            }
        });

        dialogContent.getChildren().addAll(newDoctorField, addDoctorButton, doctorListView, removeDoctorButton);

        dialog.getDialogPane().setContent(dialogContent);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }

    @FXML
    public void handleConfigureBrands(ActionEvent event) {
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("Markaları Yapılandır");

        VBox dialogContent = new VBox(10);
        dialogContent.setPrefWidth(300);

        TextField newBrandField = new TextField();
        newBrandField.setPromptText("Marka adı giriniz ...");

        ListView<String> brandListView = new ListView<>(brandOptions);
        brandListView.setPrefHeight(150);

        Button addBrandButton = new Button("Marka Ekle");
        addBrandButton.setOnAction(e -> {
            String newBrand = newBrandField.getText().trim();
            if (!newBrand.isEmpty() && !brandOptions.contains(newBrand)) {
                brandOptions.add(newBrand);
                saveBrandOptions();
                newBrandField.clear();
            } else {
                Alert alert = Alert.Templates.processFailed("Marka Ekleme","Lütfen alanı boş bırakmadan tekrar deneyiniz.");
                popUpAlert(alert);

            }
        });

        Button removeBrandButton = new Button("Seçili Markayı Kaldır");
        removeBrandButton.setOnAction(e -> {
            String selectedBrand = brandListView.getSelectionModel().getSelectedItem();
            if (selectedBrand != null) {
                brandOptions.remove(selectedBrand);
                saveBrandOptions();
            }
        });

        dialogContent.getChildren().addAll(newBrandField, addBrandButton, brandListView, removeBrandButton);

        dialog.getDialogPane().setContent(dialogContent);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);

        dialog.showAndWait();
    }
    private void manageDoctorOptions(boolean save) {
        try {
            String filePath = getExternalFilePath(doctorsFilePath);
            Files.createDirectories(Paths.get(filePath).getParent());

            if (save) {
                Files.write(Paths.get(filePath), doctorOptions);
            } else {
                List<String> lines;
                if (Files.exists(Paths.get(filePath))) {
                    lines = Files.readAllLines(Paths.get(filePath));
                } else {
                    try (InputStream inputStream = getClass().getResourceAsStream("/doctors.txt");
                         BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                        lines = reader.lines().collect(Collectors.toList());
                    }
                }
                doctorOptions.setAll(lines);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveDoctorOptions() {
        manageDoctorOptions(true);
    }

    private void loadDoctorOptions() {
        manageDoctorOptions(false);
    }


    private void manageBrandOptions(boolean save) {
        try {
            String filePath = getExternalFilePath(brandsFilePath);
            Files.createDirectories(Paths.get(filePath).getParent());

            if (save) {
                Files.write(Paths.get(filePath), brandOptions);
            } else {
                List<String> lines;
                if (Files.exists(Paths.get(filePath))) {
                    lines = Files.readAllLines(Paths.get(filePath));
                } else {
                    try (InputStream inputStream = getClass().getResourceAsStream("/implant-brands.txt");
                         BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
                        lines = reader.lines().collect(Collectors.toList());
                    }
                }
                brandOptions.setAll(lines);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void saveBrandOptions() {
        manageBrandOptions(true);
    }

    private void loadBrandOptions() {
        manageBrandOptions(false);
    }


    private String getExternalFilePath(String relativePath) {
        return Paths.get(System.getProperty("user.home"), "prl_app", relativePath).toString();
    }


}

