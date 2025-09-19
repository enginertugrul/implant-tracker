package com.avalansheee.patient_reminder_logger.controller.alert;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.controller.BaseController;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public abstract class AlertController extends BaseController {


    @FXML protected MFXButton okButton;
    protected Alert alert;

    protected abstract Label getTitleLabel();
    protected abstract Label getHeaderLabel();
    protected abstract Label getBodyLabel();


    public void setAlert(Alert alert) {
        this.alert = alert;
        getTitleLabel().setText(alert.getTitle());
        getHeaderLabel().setText(alert.getHeader());
        getBodyLabel().setText(alert.getContent());

    }

    public Boolean getResult() {
        return false;
    }

    protected void setOkButtonClick() {
        if (okButton != null) {
            okButton.setOnAction(event -> {
                Stage stage = (Stage) okButton.getScene().getWindow();
                stage.close();
            });
        }
    }




}
