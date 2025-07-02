package com.avalansheee.patient_reminder_logger.controller.alert;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.controller.BaseController;
import javafx.scene.control.Label;

public abstract class AlertController extends BaseController {


    protected Alert alert;


    protected abstract Label getTitleLabel();
    protected abstract Label getHeaderLabel();
    protected abstract Label getBodyLabel();


    public void setAlert(Alert alert) {
        this.alert = alert;
        getTitleLabel().setText(alert.getAlertHeadline());
        getHeaderLabel().setText(alert.getAlertHeader());
        getBodyLabel().setText(alert.getAlertContent());
    }

    public Boolean getResult() {
        return false;
    }


}
