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

    Alarm alarm;



    @FXML
    public void initialize() {

        headerBar = errorHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();
        errorBodyLabel.setWrapText(true);

    }

    public void setAlarm(Alarm alarm) {
        this.alarm = alarm;
        errorTitleLabel.setText(alarm.getAlarmTitle());
        errorHeaderLabel.setText(alarm.getAlarmHeader());
        errorBodyLabel.setText(alarm.getAlarmContent());
    }








}
