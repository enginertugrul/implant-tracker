package com.avalansheee.patient_reminder_logger.controller.alert;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.service.AdminService;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.util.Duration;

public class AuthenticationAlertController extends AlertController implements AdminServiceAware {

    private AdminService adminService;


    @FXML AnchorPane authHeaderBar;
    @FXML private MFXButton closeButton;


    @FXML Label authTitleLabel;
    @FXML Label authHeaderLabel;
    @FXML Label authBodyLabel;

    @FXML Label falseCredentialsLabel;

    @FXML MFXTextField usernameField;
    @FXML MFXPasswordField passwordField;

    protected Alert alert;

    private Boolean authSuccess = false;


    @FXML
    public void initialize() {

        headerBar = authHeaderBar;
        super.closeButton = closeButton;
        setupWindowControls();

        usernameField.textProperty().addListener((obs, oldText, newText) -> falseCredentialsLabel.setVisible(false));
        passwordField.textProperty().addListener((obs, oldText, newText) -> falseCredentialsLabel.setVisible(false));

        authBodyLabel.setWrapText(true);

    }


    public Boolean getAuthSuccess() {
        return authSuccess;
    }

    public void setAuthSuccess(Boolean authSuccess) {
        this.authSuccess = authSuccess;
    }

    @FXML
    private void cancelClicked() {
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void authClicked() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (adminService.validateAdmin(username, password)) {
            setAuthSuccess(true);
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        } else{
            setAuthSuccess(false);
            Timeline blinkTimeline = new Timeline();
            int blinks = 4;
            for (int i = 0; i < blinks * 2; i++) {
                boolean visible = i % 2 == 0;
                blinkTimeline.getKeyFrames().add(
                        new KeyFrame(Duration.millis(i * 150), e -> falseCredentialsLabel.setVisible(visible))
                );
            }
            blinkTimeline.setOnFinished(e -> falseCredentialsLabel.setVisible(true));
            blinkTimeline.play();

        }
    }


    @Override
    protected Label getTitleLabel() {
        return authTitleLabel;
    }

    @Override
    protected Label getHeaderLabel() {
        return authHeaderLabel;
    }

    @Override
    protected Label getBodyLabel() {
        return authBodyLabel;
    }

    @Override
    public Boolean getResult() {
        return getAuthSuccess();
    }

    @Override
    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
    }
}
