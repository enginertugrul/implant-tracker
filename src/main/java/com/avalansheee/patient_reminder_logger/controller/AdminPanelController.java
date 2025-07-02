package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.AlertType;
import com.avalansheee.patient_reminder_logger.ViewFile;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.model.Admin;
import com.avalansheee.patient_reminder_logger.service.AdminService;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.controlsfx.control.ToggleSwitch;


import java.util.List;


public class AdminPanelController extends InteractiveController implements AdminServiceAware {

    private AdminService adminService;

    private boolean showPasswords = false;



    @FXML private MFXPasswordField passwordField;

    @FXML private MFXTextField usernameField;

    @FXML private ToggleSwitch togglePassword;

    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox windowControls;

    @FXML private TableView<Admin> adminsTable;
    @FXML private TableColumn<Admin,String> usernameColumn;
    @FXML private TableColumn<Admin,String> passwordColumn;

    @FXML private MFXButton deleteButton;
    @FXML private Label minAdminLabel;


    @FXML
    public void initialize() {

        super.windowControls = windowControls;
        super.closeButton = closeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();
        togglePassword.setDisable(true);
        minAdminLabel.setVisible(false);

    }



    @FXML
    private void loadAdminsTable() {
        List<Admin> admins = adminService.getAdmin();
        ObservableList<Admin> allAdminData = FXCollections.observableArrayList(admins);
        adminsTable.setItems(allAdminData);
        deleteButton.setDisable(allAdminData.size() <= 1);
        minAdminLabel.setVisible(allAdminData.size() <= 1);
        togglePassword.setDisable(false);
    }

    private void setupAdminsTable() {
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        passwordColumn.setCellValueFactory(new PropertyValueFactory<>("password"));
        setPasswordColumnCellFactory();
    }


    @FXML
    private void handleSaveClicked() {

    String username = usernameField.getText();
    String password =  passwordField.getText();

    if(username.isEmpty() || password.isEmpty()) {
        Alert alert = Alert.Templates.invalidInput("Admin Ekleme","Lütfen boş alan bırakmayınız.");
        popUpAlert(alert);
        return;
    }

    Admin admin = new Admin();
    admin.setUsername(username);
    admin.setPassword(password);

    adminService.addAdmin(admin);

    Alert alert = new Alert.Builder(AlertType.APPROVED)
            .headline("Admin Ekleme")
            .header("Başarılı")
            .content("Yeni admin başarıyla eklendi!")
            .build();

    popUpAlert(alert);
    loadAdminsTable();
    usernameField.clear();
    passwordField.clear();

    }


    private void setPasswordColumnCellFactory() {
        passwordColumn.setCellFactory(column -> new javafx.scene.control.TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(showPasswords ? item : "******");
                }
            }
        });
    }

    @FXML
    private void handleTogglePassword() {
        showPasswords = !showPasswords;
        adminsTable.refresh();
        togglePassword.setText(showPasswords ? "Şifreleri Gizle" : "Şifreleri Göster");

    }


    @FXML
    private void onDeleteClick() {

        Admin admin = adminsTable.getSelectionModel().getSelectedItem();

        if(admin == null) {
            Alert alert = Alert.Templates.selectionError("silme","Admin");
            popUpAlert(alert);
            return;
        }

        Alert confirmationAlert = new Alert.Builder(AlertType.CONFIRMATION)
                .headline("Silme İşlemi")
                        .header("Admin Silinmek Üzere !")
                                .content("Seçtiğiniz"+ admin.getUsername() +" kullanıcı adlı admin silinecek, onaylıyor musunuz ?")
                                        .build();

        Boolean isSure = popUpAlert(confirmationAlert);

        if(!isSure) return;


        adminService.deleteAdmin(admin);
        Alert approvedAlert = new Alert.Builder(AlertType.APPROVED)
                .headline("Başarılı")
                .header("Admin Silindi")
                .content("Seçmiş olduğunuz admin başarıyla silindi.")
                .build();
        popUpAlert(approvedAlert);
        loadAdminsTable();
    }


    @FXML
    private void handleGoBack() {
        Stage currentStage = (Stage) closeButton.getScene().getWindow();
        switchScene(currentStage, ViewFile.LOGIN_PAGE);
    }


    @Override
    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
        initializeWithService();
    }

    private void initializeWithService() {
        setupAdminsTable();
    }


}
