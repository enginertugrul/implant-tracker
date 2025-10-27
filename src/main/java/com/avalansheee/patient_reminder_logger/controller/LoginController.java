package com.avalansheee.patient_reminder_logger.controller;


import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;




public class LoginController extends InteractiveController implements AdminServiceAware {


    private IAdminService adminService;
    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();

    @Override
    public void setAdminService(IAdminService adminService) {
        this.adminService = adminService;
    }

    @FXML private MFXPasswordField passwordField;
    @FXML private MFXTextField usernameField;
    @FXML private MFXButton loginButton;
    @FXML private MFXButton goAdminPanelButton;



    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
    @FXML private HBox windowControls;



    @FXML
    public void initialize() {
        super.headerPane = windowControls;
        super.closeButton = closeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();

        prepareFields();

    }


    private void prepareFields() {
        passwordField.setOnAction(_ -> handleLogin());
        loginButton.setOnAction(_ -> handleLogin());
        goAdminPanelButton.setOnAction(_ -> handleGoAdminPanel());

        eventHandlerRemovers.add(()-> passwordField.setOnAction(null));
        eventHandlerRemovers.add(()-> loginButton.setOnAction(null));
        eventHandlerRemovers.add(()-> goAdminPanelButton.setOnAction(null));
    }


    private void handleLogin() {
        AdminFormDTO adminFormDTO = new AdminFormDTO(usernameField.getText(), passwordField.getText());

        Thread.startVirtualThread(() -> {
            try {
                boolean success = adminService.login(adminFormDTO);
                Platform.runLater(() -> {
                    if (success) {
                        Stage currentStage = (Stage) usernameField.getScene().getWindow();
                        switchScene(currentStage, ViewFile.HOME_PAGE);
                    } else {
                        Alert errorAlert = new Alert.Builder(AlertType.ERROR)
                                .title("Hata")
                                .header("Kullanıcı Bilgileri Hatalı")
                                .content("Lütfen kullanıcı adı ve şifre bilgilerinizi kontrol ediniz ...")
                                .build();
                        popUpAlert(errorAlert);
                        passwordField.clear();
                    }
                });
            } catch (ServiceException | IllegalArgumentException | DuplicateAdminException | AuthenticationException e) {
                Platform.runLater(() -> {
                    Alert errorAlert = Alert.Templates.processFailed("Giriş", e.getMessage());
                    popUpAlert(errorAlert);
                    passwordField.clear();
                });
            }
        });
    }



    private void handleGoAdminPanel() {

        Stage currentStage = (Stage) usernameField.getScene().getWindow();

        Alert authAlert = new Alert.Builder(AlertType.AUTHENTICATION)
                .title("Doğrulama Gerekli! ")
                .header("Admin Paneli Doğrulama")
                .content("Admin paneline giriş için doğrulama yapmanız gerekmektedir. Lütfen admin kullanıcı adı şifrenizi giriniz.")
                .build();

            if (popUpAlert(authAlert)) {
                switchScene(currentStage, ViewFile.ADMIN_PANEL_PAGE);
            }
    }

    @Override
    protected void disposeEventHandlers() {
        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
        nullifyControllerFields();
    }


}
