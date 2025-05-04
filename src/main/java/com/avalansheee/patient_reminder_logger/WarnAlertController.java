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



    Alarm alarm;


    @FXML
    public void initialize() {

        headerBar = warnHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();
        warnBodyLabel.setWrapText(true);

    }

    public void setAlarm(Alarm alarm) {
        this.alarm = alarm;
        warnTitleLabel.setText(alarm.getAlarmTitle());
        warnHeaderLabel.setText(alarm.getAlarmHeader());
        warnBodyLabel.setText(alarm.getAlarmContent());
    }


}
