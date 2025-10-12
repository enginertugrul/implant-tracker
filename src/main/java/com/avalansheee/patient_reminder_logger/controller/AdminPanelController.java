package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.ViewFile;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminViewDTO;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import com.avalansheee.patient_reminder_logger.utils.DateUtil;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;



import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;


public class AdminPanelController extends InteractiveController implements AdminServiceAware {


    @FXML private MFXPasswordField passwordField;
    @FXML private MFXTextField usernameField;


    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox headerPane;

    @FXML private MFXButton logOutButton;
    @FXML private MFXButton goHomeButton;
    @FXML private MFXButton deleteButton;
    @FXML private MFXButton saveButton;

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
        logOutButton.setOnAction(event -> handleLogout());
        goHomeButton.setOnAction(event -> handleGoHome());
        deleteButton.setOnAction(event -> handleDelete());
        saveButton.setOnAction(event -> handleSave());
        passwordField.setOnAction(event -> handleSave());

        eventHandlerRemovers.add(()->logOutButton.setOnAction(null));
        eventHandlerRemovers.add(()->goHomeButton.setOnAction(null));
        eventHandlerRemovers.add(()->deleteButton.setOnAction(null));
        eventHandlerRemovers.add(()->saveButton.setOnAction(null));
        eventHandlerRemovers.add(()-> passwordField.setOnAction(null));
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

        createdAtColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : DateUtil.formatDate(item));
            }
        });
        eventHandlerRemovers.add(()->createdAtColumn.setCellFactory(null));

        lastLoginColumn.setCellFactory(column -> new TableCell<>() {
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

    if(username.isEmpty() || password.isEmpty()) {
        Alert errorAlert = Alert.Templates.processFailed("Admin Ekleme","Lütfen boş alan bırakmayınız.");
        popUpAlert(errorAlert);
        return;
    }

    AdminFormDTO adminFormDTO = new AdminFormDTO(username,password);

        try {
            adminService.register(adminFormDTO);
            Alert succeedAlert = Alert.Templates.processSucceed("Admin Ekleme", "Yeni admin: `" + username + "`  başarıyla eklendi.");
            popUpAlert(succeedAlert);
        } catch (IllegalArgumentException | DuplicateAdminException | ServiceException e) {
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
            try {
                adminService.deleteAdmin(adminViewDTO.getId());
                Alert approvedAlert = Alert.Templates.processSucceed("Admin Silme", "Seçmiş olduğunuz admin: `" + adminViewDTO.getUsername() + "` başarıyla silindi.");
                popUpAlert(approvedAlert);
            }catch (ServiceException se){
                Alert errorAlert = Alert.Templates.processFailed("Admin Silme", se.getMessage());
                popUpAlert(errorAlert);
            }
            loadAdminsTable();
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
