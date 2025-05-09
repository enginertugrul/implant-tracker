package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;


public class ErrorAlertController extends BaseController{


    @FXML AnchorPane errorHeaderBar;
    @FXML private MFXButton closeButton;

    @FXML Label errorTitleLabel;
    @FXML Label errorHeaderLabel;
    @FXML Label errorBodyLabel;


    @FXML MFXButton okButton;

    Alert alert;



    @FXML
    public void initialize() {

        headerBar = errorHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();
        errorBodyLabel.setWrapText(true);

    }

    public void setAlarm(Alert alert) {
        this.alert = alert;
        errorTitleLabel.setText(alert.getAlertHeadline());
        errorHeaderLabel.setText(alert.getAlertHeader());
        errorBodyLabel.setText(alert.getAlertContent());
    }








}
