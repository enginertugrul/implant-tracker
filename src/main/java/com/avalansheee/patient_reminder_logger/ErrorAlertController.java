package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class ErrorAlertController {

    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    AnchorPane errorHeaderBar;

    @FXML
    Label errorTitleLabel;
    @FXML
    Label errorHeaderLabel;
    @FXML
    Label errorBodyLabel;

    @FXML
    MFXButton closeButton;
    @FXML
    MFXButton okButton;

    Alarm alarm;



    @FXML
    public void initialize() {

        errorBodyLabel.setWrapText(true);

        closeButton.setOnAction(event -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });


        okButton.setOnAction(event -> {
            Stage stage = (Stage) okButton.getScene().getWindow();
            stage.close();
        });


        errorHeaderBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        errorHeaderBar.setOnMouseDragged(event -> {
            Stage stage = (Stage) ((AnchorPane) event.getSource()).getScene().getWindow();
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

    }

    public void setAlarm(Alarm alarm) {
        this.alarm = alarm;
        errorTitleLabel.setText(alarm.getAlarmTitle());
        errorHeaderLabel.setText(alarm.getAlarmHeader());
        errorBodyLabel.setText(alarm.getAlarmContent());
    }








}
