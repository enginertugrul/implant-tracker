package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class ApprovedAlertController {

    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    AnchorPane apprHeaderBar;

    @FXML
    Label apprTitleLabel;
    @FXML
    Label apprHeaderLabel;
    @FXML
    Label apprBodyLabel;

    @FXML
    MFXButton closeButton;
    @FXML
    MFXButton okButton;

    Alarm alarm;



    @FXML
    public void initialize() {

        apprBodyLabel.setWrapText(true);

        closeButton.setOnAction(event -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });


        okButton.setOnAction(event -> {
            Stage stage = (Stage) okButton.getScene().getWindow();
            stage.close();
        });


        apprHeaderBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        apprHeaderBar.setOnMouseDragged(event -> {
            Stage stage = (Stage) ((AnchorPane) event.getSource()).getScene().getWindow();
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

    }

    public void setAlarm(Alarm alarm) {
        this.alarm = alarm;
        apprTitleLabel.setText(alarm.getAlarmTitle());
        apprHeaderLabel.setText(alarm.getAlarmHeader());
        apprBodyLabel.setText(alarm.getAlarmContent());
    }





}

