package com.avalansheee.patient_reminder_logger.controller.alert;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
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

    private IAdminService adminService;


    @FXML private AnchorPane authHeaderBar;
    @FXML private MFXButton closeButton;


    @FXML private Label authTitleLabel;
    @FXML private Label authHeaderLabel;
    @FXML private Label authBodyLabel;

    @FXML private Label authFailureLabel;

    @FXML private MFXTextField usernameField;
    @FXML private MFXPasswordField passwordField;

    protected Alert alert;

    private Boolean authSuccess = false;


    @FXML
    public void initialize() {

        headerBar = authHeaderBar;
        super.closeButton = closeButton;
        setupWindowControls();


        usernameField.textProperty().addListener((obs, oldText, newText) -> authFailureLabel.setVisible(false));
        passwordField.textProperty().addListener((obs, oldText, newText) -> authFailureLabel.setVisible(false));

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

        AdminFormDTO adminFormDTO = new AdminFormDTO(usernameField.getText(), passwordField.getText());


        try {
            if (adminService.login(adminFormDTO)) {
                setAuthSuccess(true);
                Stage stage = (Stage) authFailureLabel.getScene().getWindow();
                stage.close();
            }else{
                setAuthSuccess(false);
                showAuthFailure("Giriş bilgileri yanlış!");
            }
        }catch (ServiceException | IllegalArgumentException | DuplicateAdminException | AuthenticationException e){
            setAuthSuccess(false);
            showAuthFailure(e.getMessage());
        }
    }

    private void showAuthFailure(String message) {
        authFailureLabel.setText(message);
        Timeline blinkTimeline = new Timeline();
        int blinks = 4;
        for (int i = 0; i < blinks * 2; i++) {
            boolean visible = i % 2 == 0;
            blinkTimeline.getKeyFrames().add(
                    new KeyFrame(Duration.millis(i * 150), actionEvent -> authFailureLabel.setVisible(visible))
            );
        }
        blinkTimeline.setOnFinished(actionEvent -> authFailureLabel.setVisible(true));
        blinkTimeline.play();

        passwordField.clear();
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
    public void setAdminService(IAdminService adminService) {
        this.adminService = adminService;
    }
}
