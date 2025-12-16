package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.DatabaseConfig;
import com.avalansheee.patient_reminder_logger.ViewFile;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminViewDTO;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import com.avalansheee.patient_reminder_logger.util.DateUtil;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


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


public class AdminPanelController extends InteractiveController implements AdminServiceAware {


    private static final Logger LOGGER = LoggerFactory.getLogger(AdminPanelController.class);


    @FXML private MFXPasswordField passwordField;
    @FXML private MFXTextField usernameField;


    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox headerPane;

    @FXML private MFXButton logOutButton;
    @FXML private MFXButton goHomeButton;
    @FXML private MFXButton deleteButton;
    @FXML private MFXButton saveButton;


    @FXML private AnchorPane bugReportGuidePane;

    @FXML private MFXButton openBugReportGuideButton;
    @FXML private MFXButton closeBugReportGuideButton;
    @FXML private Label firstStepLabel;
    @FXML private Label secondStepLabel;
    @FXML private MFXButton zipLogsToDesktopButton;


    @FXML private TableView<AdminViewDTO> adminsTable;
    @FXML private TableColumn<AdminViewDTO,String> usernameColumn;
    @FXML private TableColumn<AdminViewDTO, LocalDate> createdAtColumn;
    @FXML private TableColumn<AdminViewDTO, LocalDateTime> lastLoginColumn;


    private IAdminService adminService;


    @Override
    public void setAdminService(IAdminService adminService) {
        this.adminService = adminService;
        initializeWithAdminService();
    }

    private void initializeWithAdminService() {
        loadAdminsTable();
    }


    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();

    @FXML
    public void initialize() {

        super.headerPane = headerPane;
        super.closeButton = closeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();
        setupAdminsTable();
        prepareFields();
    }

    private void prepareFields() {
        logOutButton.setOnAction(_ -> handleLogout());
        goHomeButton.setOnAction(_ -> handleGoHome());
        deleteButton.setOnAction(_ -> handleDelete());
        saveButton.setOnAction(_ -> handleSave());
        passwordField.setOnAction(_ -> handleSave());

        openBugReportGuideButton.setOnAction(_ -> handleOpenBugReport());

        zipLogsToDesktopButton.setOnAction(_ -> {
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

        closeBugReportGuideButton.setOnAction(_ -> handleCloseBugReport());

        firstStepLabel.setText("Uygulamada karşılaştığınız hataları toplayıp zip dosyası halinde masaüstüne getirmek için aşağıdaki butona tıklayınız.");

        String contactEmail = "";
        try(InputStream input = DatabaseConfig.class.getClassLoader().getResourceAsStream("config.properties")) {
            Properties prop = new Properties();
            prop.load(input);
            contactEmail = prop.getProperty("dev.email");
        } catch (IOException ioe) {
            LOGGER.error("Failed to get contact email from config.properties", ioe);
        }

        secondStepLabel.setText(("Masaüstünde oluşturulan Hata_Kayıtları.zip adlı dosyayı %s adresine ekleyerek email göndererek raporlama işlemini tamamlayabilirsiniz." +
                " Sizinle en kısa zamanda iletişime geçilecektir.")
                .formatted(contactEmail));


        eventHandlerRemovers.add(()->logOutButton.setOnAction(null));
        eventHandlerRemovers.add(()->goHomeButton.setOnAction(null));
        eventHandlerRemovers.add(()->deleteButton.setOnAction(null));
        eventHandlerRemovers.add(()->saveButton.setOnAction(null));
        eventHandlerRemovers.add(()-> passwordField.setOnAction(null));
        eventHandlerRemovers.add(()-> zipLogsToDesktopButton.setOnAction(null));
        eventHandlerRemovers.add( ()-> closeBugReportGuideButton.setOnAction(null));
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

        createdAtColumn.setCellFactory(_ -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateUtil.formatDate(item));
            }
        });
        eventHandlerRemovers.add(()->createdAtColumn.setCellFactory(null));

        lastLoginColumn.setCellFactory(_ -> new TableCell<>() {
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


    private void handleOpenBugReport() {

            bugReportGuidePane.setVisible(true);

            TranslateTransition slide = new TranslateTransition(Duration.millis(300), bugReportGuidePane);
            slide.setFromX(200);   // move right or off-screen
            slide.setToX(0);

            FadeTransition fade = new FadeTransition(Duration.millis(300), bugReportGuidePane);
            fade.setFromValue(0);
            fade.setToValue(1);

            ParallelTransition anim = new ParallelTransition(slide, fade);
            anim.play();

    }


    private void handleCloseBugReport() {

        TranslateTransition slide = new TranslateTransition(Duration.millis(300), bugReportGuidePane);
        slide.setFromX(0);
        slide.setToX(200);

        FadeTransition fade = new FadeTransition(Duration.millis(300), bugReportGuidePane);
        fade.setFromValue(1);
        fade.setToValue(0);

        ParallelTransition anim = new ParallelTransition(slide, fade);
        anim.setOnFinished(_ -> bugReportGuidePane.setVisible(false));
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
