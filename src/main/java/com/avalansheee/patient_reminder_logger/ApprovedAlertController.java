package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;


public class ApprovedAlertController extends BaseController{



    @FXML AnchorPane approvedHeaderBar;

    @FXML private MFXButton closeButton;
    @FXML private MFXButton okButton;

    @FXML Label apprTitleLabel;
    @FXML Label apprHeaderLabel;
    @FXML Label apprBodyLabel;



    Alert alert;



    @FXML
    public void initialize() {

        apprBodyLabel.setWrapText(true);

        headerBar = approvedHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();

    }

    public void setAlarm(Alert alert) {
        this.alert = alert;
        apprTitleLabel.setText(alert.getAlertHeadline());
        apprHeaderLabel.setText(alert.getAlertHeader());
        apprBodyLabel.setText(alert.getAlertContent());
    }





}

