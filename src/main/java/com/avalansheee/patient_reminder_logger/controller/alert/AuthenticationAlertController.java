package com.avalansheee.patient_reminder_logger.controller.alert;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class AuthenticationAlertController extends AlertController implements AdminServiceAware {

    private IAdminService adminService;


    @FXML private HBox headerPane;
    @FXML private MFXButton closeButton;


    @FXML private Label authTitleLabel;
    @FXML private Label authHeaderLabel;
    @FXML private Label authBodyLabel;


    @FXML private MFXTextField usernameField;
    @FXML private MFXPasswordField passwordField;

    protected Alert alert;

    private Boolean authSuccess = false;


    @FXML
    public void initialize() {

        super.headerPane = headerPane;
        super.closeButton = closeButton;
        setupWindowControls();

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
        setAuthSuccess(null);
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void authClicked() {
        Stage stage = (Stage) usernameField.getScene().getWindow();
        AdminFormDTO adminFormDTO = new AdminFormDTO(usernameField.getText(), passwordField.getText());
        try {
            adminService.login(adminFormDTO);
            setAuthSuccess(true);
        } catch (AuthenticationException ae) {
            setAuthSuccess(false);
        } finally {
            stage.close();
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
    public void setAdminService(IAdminService adminService) {
        this.adminService = adminService;
    }
}
