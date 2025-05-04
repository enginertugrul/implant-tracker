package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class ConfirmationAlertController extends BaseController {


    @FXML AnchorPane conHeaderBar;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton okButton;

    @FXML Label conTitleLabel;
    @FXML Label conHeaderLabel;
    @FXML Label conBodyLabel;


    Alarm alarm;

    private Boolean okButtonClicked = false;


    @FXML
    public void initialize() {

        headerBar = conHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;
        setupWindowControls();


        conBodyLabel.setWrapText(true);


    }

    public void setAlarm(Alarm alarm) {
        this.alarm = alarm;
        conTitleLabel.setText(alarm.getAlarmTitle());
        conHeaderLabel.setText(alarm.getAlarmHeader());
        conBodyLabel.setText(alarm.getAlarmContent());
    }

    public Boolean isOkButtonClicked() {
        return okButtonClicked;
    }

    private void setOkButtonClicked(Boolean okButtonClicked) {
        this.okButtonClicked = okButtonClicked;
    }

    @FXML
    private void sureClicked() {
        setOkButtonClicked(true);
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void giveUpClicked() {
        setOkButtonClicked(false);
        Stage stage = (Stage) okButton.getScene().getWindow();
        stage.close();
    }


}
