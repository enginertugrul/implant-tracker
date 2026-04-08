package com.avalansheee.patient_reminder_logger.controller.interactive;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.ViewFile;
import com.avalansheee.patient_reminder_logger.di.InjectService;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminViewDTO;
import com.avalansheee.patient_reminder_logger.service.DatabaseBackupService;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import com.avalansheee.patient_reminder_logger.util.DateUtil;
import com.avalansheee.patient_reminder_logger.util.InputValidator;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static com.avalansheee.patient_reminder_logger.util.FileUtil.getExternalFilePath;


public class AdminPanelController extends InteractiveController {


    @FXML private HBox titlePane;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBarButton;
    @FXML private MFXButton toTrayButton;

    private static final Logger LOGGER = LoggerFactory.getLogger(AdminPanelController.class);


    @FXML private MFXPasswordField passwordField;
    @FXML private MFXTextField usernameField;


    @FXML private MFXButton logOutButton;
    @FXML private MFXButton goHomeButton;
    @FXML private MFXButton deleteButton;
    @FXML private MFXButton saveButton;


    @FXML private AnchorPane bugReportGuidePane;
    @FXML private MFXButton openBugReportGuideButton;
    @FXML private MFXButton closeBugReportGuideButton;
    @FXML private Label bugReportSecondStepLabel;
    @FXML private MFXButton zipLogsToDesktopButton;

    @FXML private AnchorPane backupGuidePane;
    @FXML private MFXButton openBackupGuideButton;
    @FXML private MFXButton closeBackupGuideButton;
    @FXML private Label backupThirdStepLabel;
    @FXML private MFXButton backupButton;


    @FXML private TableView<AdminViewDTO> adminsTable;
    @FXML private TableColumn<AdminViewDTO,String> usernameColumn;
    @FXML private TableColumn<AdminViewDTO, LocalDate> createdAtColumn;
    @FXML private TableColumn<AdminViewDTO, LocalDateTime> lastLoginColumn;


    @InjectService
    private IAdminService adminService;



    private void initializeWithAdminService() {
        loadAdminsTable();
    }


    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();

    @FXML
    public void initialize() {

        curveEdgesOnRegion(titlePane, 25 , 20);
        enableWindowDraggingOnPane(titlePane);
        enableHideToTrayOnButton(toTrayButton);
        enableToTaskBarOnButton(toTaskBarButton);
        enableCloseOnButton(closeButton);

        setupAdminsTable();
        setupButtons();
        setupInputControls();
        setupGuidePanes();

        Platform.runLater( this::initializeWithAdminService);
    }

    private void setupButtons() {
        logOutButton.setOnAction(e -> handleLogout());
        goHomeButton.setOnAction(e -> handleGoHome());
        deleteButton.setOnAction(e -> handleDelete());
        saveButton.setOnAction(e -> handleSave());




        eventHandlerRemovers.add(()->logOutButton.setOnAction(null));
        eventHandlerRemovers.add(()->goHomeButton.setOnAction(null));
        eventHandlerRemovers.add(()->deleteButton.setOnAction(null));
        eventHandlerRemovers.add(()->saveButton.setOnAction(null));


    }


    private void setupInputControls() {

        passwordField.setOnAction(e -> handleSave());

        eventHandlerRemovers.add(()-> passwordField.setOnAction(null));
        eventHandlerRemovers.add(  InputValidator.register(  usernameField, username ->  username.length() < 5 || username.length() > 50 ));
        eventHandlerRemovers.add(  InputValidator.register(  passwordField, password -> password.length() < 5 ));

    }


    private void setupGuidePanes() {

        openBugReportGuideButton.setOnAction(e -> openPaneWithSlideAnimation(bugReportGuidePane,200,0));
        closeBugReportGuideButton.setOnAction(e -> closePaneWithSlideAnimation(bugReportGuidePane,0,200));
        zipLogsToDesktopButton.setOnAction(e -> {
            try {
                handleZipLogsToDesktop();
                Alert successAlert = Alert.Templates.processSucceed("Kayıt Toplama",
                        "Hata kayıtları başarıyla Masaüstü'nüzde 'Hata_Kayıtları.zip' olarak oluşturuldu.");
                popUpAlert(successAlert);
            } catch (IOException ioe) {
                Alert errorAlert = Alert.Templates.processFailed("Dosya Okuma",
                        "Hata kayıtları toplanırken bir problem meydana geldi. Lütfen yazılım sağlayınızla iletişime geçiniz");
                popUpAlert(errorAlert);
                LOGGER.error("Failed to zip logs",ioe);
            }

        });



        openBackupGuideButton.setOnAction(e -> openPaneWithSlideAnimation(backupGuidePane,-40,25));
        closeBackupGuideButton.setOnAction(e -> closePaneWithSlideAnimation(backupGuidePane,35,-40));
        backupButton.setOnAction( e -> handleBackupDatabase());


        String contactEmail = "";
        try(InputStream input = getClass().getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            contactEmail = prop.getProperty("dev.email");
        } catch (IOException ioe) {
            LOGGER.error("Failed to get contact email from config.properties", ioe);
        }

        bugReportSecondStepLabel.setText(("Masaüstünde oluşturulan Hata_Kayıtları.zip adlı dosyayı %s adresine ekleyerek mail göndererek raporlama işlemini tamamlayabilirsiniz." +
                " Sizinle en kısa zamanda iletişime geçilecektir.")
                .formatted(contactEmail));


        backupThirdStepLabel.setText(("Yedekleri tekrar yüklemek için; \n\n"
                + "# Daha önceden yedeklemiş olduğunuz .sql uzantılı dosyayı hazırlamanız \n" +
                "# %s adresine \"Yedeklediğim verileri yüklemem gerekiyor.\" şeklinde mail atmanız yeterlidir.\n" +
                "Sizinle en kısa zamanda iletişime geçilecektir.")
                .formatted(contactEmail));



        eventHandlerRemovers.add(()-> zipLogsToDesktopButton.setOnAction(null));
        eventHandlerRemovers.add( ()-> closeBugReportGuideButton.setOnAction(null));
        eventHandlerRemovers.add( ()-> openBugReportGuideButton.setOnAction(null));

        eventHandlerRemovers.add( ()-> openBackupGuideButton.setOnAction(null));
        eventHandlerRemovers.add( ()-> closeBackupGuideButton.setOnAction(null));
        eventHandlerRemovers.add( ()-> backupButton.setOnAction(null));

    }



    private void handleBackupDatabase() {
        Stage stage = (Stage) closeButton.getScene().getWindow();

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Veritabanı Yedeğini Kaydet");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("SQL Dosyası", "*.sql"));

        // Set initial filename with timestamp
        String timestamp = java.time.LocalDateTime.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        chooser.setInitialFileName("implantlar_yedek_" + timestamp + ".sql");

        File selected = chooser.showSaveDialog(stage);
        if (selected == null) {
            return; // User cancelled
        }

        Path targetPath = selected.toPath();

        try {
            DatabaseBackupService.backupDB(targetPath);

            Alert successAlert = Alert.Templates.processSucceed(
                    "Veritabanı Yedeği",
                    "Yedek başarıyla oluşturuldu:\n" + targetPath
            );
            popUpAlert(successAlert);
            LOGGER.info("Database backup created successfully at: {}", targetPath);

        }catch (Exception e) {
            Alert errorAlert = Alert.Templates.processFailed(
                    "Veritabanı Yedeği",
                    "Veritabanı yedeği alınırken beklenmeyen bir hata oluştu. Lütfen sistem sağlayıcınızla iletişime geçiniz."
            );
            popUpAlert(errorAlert);

            LOGGER.error("Unexpected error during database backup", e);
        }
    }



    private void loadAdminsTable() {

        List<AdminViewDTO> admins;
        try {
            admins = adminService.getAdmins();
            ObservableList<AdminViewDTO> allAdminData = FXCollections.observableArrayList(admins);
            adminsTable.setItems(allAdminData);
            deleteButton.setDisable(allAdminData.isEmpty());
            logOutButton.setDisable(allAdminData.isEmpty());
        } catch (ServiceException se) {
            Alert.Templates.processFailed("Admin Okuma", se.getMessage());
        }


    }

    private void setupAdminsTable() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        createdAtColumn.setCellValueFactory(new PropertyValueFactory<>("createdAt"));
        lastLoginColumn.setCellValueFactory(new PropertyValueFactory<>("lastLogin"));

        createdAtColumn.setCellFactory(e -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateUtil.formatDate(item));
            }
        });
        eventHandlerRemovers.add(()->createdAtColumn.setCellFactory(null));

        lastLoginColumn.setCellFactory(e -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDateTime item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setText(null);
                } else if (item == null) {
                    setText("Henüz Giriş Yapılmadı");
                } else {
                    setText(DateUtil.formatDateTime(item));
                }
            }
        });
        eventHandlerRemovers.add(()-> lastLoginColumn.setCellFactory(null));


    }


    private void handleSave() {

    String username = usernameField.getText();
    String password =  passwordField.getText();

    AdminFormDTO adminFormDTO = new AdminFormDTO(username,password);

        try{
            adminService.register(adminFormDTO);
            Alert succeedAlert = Alert.Templates.processSucceed("Admin Ekleme", "Yeni admin: `" + username + "`  başarıyla eklendi.");
            popUpAlert(succeedAlert);
        }catch (IllegalArgumentException | DuplicateAdminException | ServiceException e) {
            Alert errorAlert = Alert.Templates.processFailed("Admin Ekleme", e.getMessage());
            popUpAlert(errorAlert);
            return;
        }finally {
            usernameField.clear();
            passwordField.clear();
        }

    loadAdminsTable();

    }





    private void handleDelete() {

        AdminViewDTO adminViewDTO = adminsTable.getSelectionModel().getSelectedItem();

        if(adminViewDTO == null) {
            Alert errorAlert = Alert.Templates.selectionError("silme","Admin");
            popUpAlert(errorAlert);
            return;
        }

        Alert confirmationAlert = Alert.Templates.deleteConfirmation("Admin",
                        "Seçtiğiniz ``"+ adminViewDTO.getUsername() +"`` kullanıcı adlı admin silinecek, onaylıyor musunuz ?");

        if (popUpAlert(confirmationAlert)) {
            try{
                adminService.deleteAdmin(adminViewDTO.getUsername());
                Alert approvedAlert = Alert.Templates.processSucceed("Admin Silme", "Seçmiş olduğunuz admin: `" + adminViewDTO.getUsername() + "` başarıyla silindi.");
                popUpAlert(approvedAlert);
            }catch (IllegalArgumentException | ServiceException e){
                Alert errorAlert = Alert.Templates.processFailed("Admin Silme", e.getMessage());
                popUpAlert(errorAlert);
            }
            loadAdminsTable();
        }

    }


    private void openPaneWithSlideAnimation(AnchorPane guidePane, double fromX, double toX) {

            guidePane.setVisible(true);

            TranslateTransition slide = new TranslateTransition(Duration.millis(300), guidePane);
            slide.setFromY(-150);
            slide.setFromX(fromX);
            slide.setToX(toX);
            slide.setToY(0);

            FadeTransition fade = new FadeTransition(Duration.millis(300), guidePane);
            fade.setFromValue(0);
            fade.setToValue(1);

            ParallelTransition anim = new ParallelTransition(slide, fade);
            anim.play();

    }


    private void closePaneWithSlideAnimation(AnchorPane guidePane, double fromX, double toX) {

        TranslateTransition slide = new TranslateTransition(Duration.millis(300), guidePane);
        slide.setFromX(fromX);
        slide.setToX(toX);

        FadeTransition fade = new FadeTransition(Duration.millis(300), guidePane);
        fade.setFromValue(1);
        fade.setToValue(0);

        ParallelTransition anim = new ParallelTransition(slide, fade);
        anim.setOnFinished(e -> guidePane.setVisible(false));
        anim.play();

    }


    private void handleZipLogsToDesktop() throws IOException {

        // Location of logs
        Path logsDir = Paths.get(getExternalFilePath("logs"));

        // Desktop path
        Path desktop = Paths.get(System.getProperty("user.home"), "Desktop");

        // Target ZIP file
        Path zipFile = desktop.resolve("Hata_Kayıtları.zip");

        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile))) {

            DirectoryStream<Path> stream = Files.newDirectoryStream(logsDir, path ->
                    Files.isRegularFile(path) &&
                            (path.toString().endsWith(".log") || path.toString().endsWith(".gz"))
            );

            for (Path file : stream) {
                ZipEntry zipEntry = new ZipEntry(file.getFileName().toString());
                zos.putNextEntry(zipEntry);

                Files.copy(file, zos);

                zos.closeEntry();
            }
        }



    }



    private void handleLogout() {
        Stage currentStage = (Stage) closeButton.getScene().getWindow();
        switchScene(currentStage, ViewFile.LOGIN_PAGE);
    }


    private void handleGoHome() {
        Stage currentStage = (Stage) closeButton.getScene().getWindow();
        switchScene(currentStage, ViewFile.HOME_PAGE);
    }



    @Override
    protected void disposeEventHandlers() {
        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
        nullifyControllerFields();
    }
}
