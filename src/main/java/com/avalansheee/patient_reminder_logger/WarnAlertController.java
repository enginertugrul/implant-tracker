package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

public class WarnAlertController extends BaseController{


    @FXML AnchorPane warnHeaderBar;

    @FXML private MFXButton closeButton;
    @FXML private MFXButton okButton;

    @FXML Label warnTitleLabel;
    @FXML Label warnHeaderLabel;
    @FXML Label warnBodyLabel;



    Alert alert;


    @FXML
    public void initialize() {

        headerBar = warnHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();
        warnBodyLabel.setWrapText(true);

    }

    public void setAlert(Alert alert) {
        this.alert = alert;
        warnTitleLabel.setText(alert.getAlertHeadline());
        warnHeaderLabel.setText(alert.getAlertHeader());
        warnBodyLabel.setText(alert.getAlertContent());
    }


}
