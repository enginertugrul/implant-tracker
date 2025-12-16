package com.avalansheee.patient_reminder_logger.controller;


import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;

import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;




public class LoginController extends InteractiveController implements AdminServiceAware {


    private IAdminService adminService;
    private final List<Runnable> eventHandlerRemovers = new ArrayList<>();
    private static final Logger LOGGER = LoggerFactory.getLogger(LoginController.class);
    private Integer attemptCountDown = 5;

    @Override
    public void setAdminService(IAdminService adminService) {
        this.adminService = adminService;
    }

    @FXML private MFXPasswordField passwordField;
    @FXML private MFXTextField usernameField;
    @FXML private MFXButton loginButton;
    @FXML private MFXButton goAdminPanelButton;
    @FXML private Label countDownLabel;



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
                adminService.login(adminFormDTO);
                Platform.runLater(() -> {
                    Stage currentStage = (Stage) usernameField.getScene().getWindow();
                    switchScene(currentStage, ViewFile.HOME_PAGE);
                });
            } catch (AuthenticationException ae) {
                Platform.runLater(() -> {
                    manageAttemptsLeft(ae.getMessage());
                    passwordField.clear();
                });
            } catch (ServiceException se) {
                Platform.runLater(() -> {
                    Alert errorAlert = Alert.Templates.processFailed("Giriş", se.getMessage());
                    popUpAlert(errorAlert);
                });
            }
        });
    }


    private void handleGoAdminPanel() {

        Stage currentStage = (Stage) passwordField.getScene().getWindow();

        Alert authAlert = new Alert.Builder(AlertType.AUTHENTICATION)
                .title("Doğrulama Gerekli! ")
                .header("Admin Paneli Doğrulama")
                .content("Admin paneline giriş için doğrulama yapmanız gerekmektedir. Lütfen admin kullanıcı adı şifrenizi giriniz.")
                .build();

        try {

            Boolean result = popUpAlert(authAlert);
            if (!result) {
                throw new AuthenticationException();
            }

            switchScene(currentStage, ViewFile.ADMIN_PANEL_PAGE);
        } catch (AuthenticationException ae) {
            manageAttemptsLeft(ae.getMessage());
        } catch (NullPointerException npe) {
            // user clicked "cancel" so returned result from popUpAlert is null and ignored
        } catch (ServiceException se) {
            Alert errorAlert = Alert.Templates.processFailed("Giriş", se.getMessage());
            popUpAlert(errorAlert);
        }

    }


    private void manageAttemptsLeft(String failedAuthMessage) {
        attemptCountDown--;
        if (attemptCountDown <= 3 && attemptCountDown > 0) {
            countDownLabel.setText("Giriş bilgilerinizi %d defa yanlış girdiğiniz takdirde, güvenlik amacıyla uygulama kapatılacak.".formatted(attemptCountDown));
            countDownLabel.setVisible(true);
        } else if (attemptCountDown == 0) {
            LOGGER.error("5 kere hatalı giriş yapıldı.");
            Platform.exit();
        }
        Alert errorAlert = Alert.Templates.processFailed("Giriş", failedAuthMessage);
        popUpAlert(errorAlert);
    }



    @Override
    protected void disposeEventHandlers() {
        eventHandlerRemovers.forEach(Runnable::run);
        eventHandlerRemovers.clear();
        nullifyControllerFields();
    }


}
