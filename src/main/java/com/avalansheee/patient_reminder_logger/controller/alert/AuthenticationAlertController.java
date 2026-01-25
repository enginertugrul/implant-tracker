package com.avalansheee.patient_reminder_logger.controller.alert;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.di.InjectService;
import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import lombok.Getter;
import lombok.Setter;

public class AuthenticationAlertController extends AlertController {

    @InjectService
    private IAdminService adminService;


    @FXML private BorderPane mainPane;
    @FXML private HBox headerPane;
    @FXML private MFXButton closeButton;


    @FXML private Label authTitleLabel;
    @FXML private Label authHeaderLabel;
    @FXML private Label authBodyLabel;


    @FXML private MFXTextField usernameField;
    @FXML private MFXPasswordField passwordField;

    @FXML private MFXButton cancelButton;

    protected Alert alert;

    @Getter
    @Setter
    private Boolean authSuccess = null;


    @FXML
    public void initialize() {

        curveEdgesOnRegion(mainPane , 25 ,25);
        enableWindowDraggingOnPane(headerPane);
        enableCloseOnButton(closeButton);
        enableCloseOnButton(cancelButton);

        authBodyLabel.setWrapText(true);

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

}
