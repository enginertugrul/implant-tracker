package com.enginertugrul.implant_tracker.controller.alert;

import com.enginertugrul.implant_tracker.ui.alert.Alert;
import com.enginertugrul.implant_tracker.di.InjectService;
import com.enginertugrul.implant_tracker.exception.AuthenticationException;
import com.enginertugrul.implant_tracker.model.dto.admin.AdminFormDTO;
import com.enginertugrul.implant_tracker.service.admin.IAdminService;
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
    @FXML private HBox titlePane;
    @FXML private MFXButton closeButton;


    @FXML private Label authTitleLabel;
    @FXML private Label authHeaderLabel;
    @FXML private Label authBodyLabel;


    @FXML private MFXTextField usernameField;
    @FXML private MFXPasswordField passwordField;


    protected Alert alert;

    @Getter
    @Setter
    private Boolean authSuccess = null;


    @FXML
    public void initialize() {

        curveEdgesOnRegion(mainPane , 25 ,25);
        enableWindowDraggingOnPane(titlePane);
        enableCloseOnButton(closeButton);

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
