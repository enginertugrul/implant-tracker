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



    Alarm alarm;



    @FXML
    public void initialize() {

        apprBodyLabel.setWrapText(true);

        headerBar = approvedHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();

    }

    public void setAlarm(Alarm alarm) {
        this.alarm = alarm;
        apprTitleLabel.setText(alarm.getAlarmTitle());
        apprHeaderLabel.setText(alarm.getAlarmHeader());
        apprBodyLabel.setText(alarm.getAlarmContent());
    }





}

