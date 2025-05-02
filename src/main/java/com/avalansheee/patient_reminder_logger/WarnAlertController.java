package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class WarnAlertController {

    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    AnchorPane warnHeaderBar;

    @FXML
    Label warnTitleLabel;
    @FXML
    Label warnHeaderLabel;
    @FXML
    Label warnBodyLabel;

    @FXML
    MFXButton closeButton;
    @FXML
    MFXButton okButton;

    Alarm alarm;



    @FXML
    public void initialize() {

        warnBodyLabel.setWrapText(true);

        closeButton.setOnAction(event -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });


        okButton.setOnAction(event -> {
            Stage stage = (Stage) okButton.getScene().getWindow();
            stage.close();
        });


        warnHeaderBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        warnHeaderBar.setOnMouseDragged(event -> {
            Stage stage = (Stage) ((AnchorPane) event.getSource()).getScene().getWindow();
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

    }

    public void setAlarm(Alarm alarm) {
        this.alarm = alarm;
        warnTitleLabel.setText(alarm.getAlarmTitle());
        warnHeaderLabel.setText(alarm.getAlarmHeader());
        warnBodyLabel.setText(alarm.getAlarmContent());
    }





}
