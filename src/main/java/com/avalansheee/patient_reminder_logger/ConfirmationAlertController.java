package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class ConfirmationAlertController {

    private double xOffset = 0;
    private double yOffset = 0;

    @FXML
    AnchorPane conHeaderBar;

    @FXML
    Label conTitleLabel;
    @FXML
    Label conHeaderLabel;
    @FXML
    Label conBodyLabel;

    @FXML
    MFXButton closeButton;
    @FXML
    MFXButton okButton;

    Alarm alarm;

    private Boolean okButtonClicked = false;


    @FXML
    public void initialize() {

        conBodyLabel.setWrapText(true);

        closeButton.setOnAction(event -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });





        conHeaderBar.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        conHeaderBar.setOnMouseDragged(event -> {
            Stage stage = (Stage) ((AnchorPane) event.getSource()).getScene().getWindow();
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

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
