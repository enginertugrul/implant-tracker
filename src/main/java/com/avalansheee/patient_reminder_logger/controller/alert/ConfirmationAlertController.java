package com.avalansheee.patient_reminder_logger.controller.alert;


import com.avalansheee.patient_reminder_logger.Alert;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public class ConfirmationAlertController extends AlertController {


    @FXML private AnchorPane conHeaderBar;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton sureButton;

    @FXML private Label conTitleLabel;
    @FXML private Label conHeaderLabel;
    @FXML private Label conBodyLabel;


    protected Alert alert;

    private Boolean sureButtonClicked = false;


    @FXML
    public void initialize() {


        headerBar = conHeaderBar;
        super.closeButton = closeButton;
        setupWindowControls();


        conBodyLabel.setWrapText(true);


    }


    public Boolean getSureButtonClicked() {
        return sureButtonClicked;
    }

    private void setSureButtonClicked(Boolean okButtonClicked) {
        this.sureButtonClicked = okButtonClicked;
    }

    @FXML
    private void sureClicked(ActionEvent event) {
        setSureButtonClicked(true);
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void cancelClicked(ActionEvent event) {
        setSureButtonClicked(false);
        Stage stage = (Stage) sureButton.getScene().getWindow();
        stage.close();
    }

    @Override
    public Boolean getResult() {
        return getSureButtonClicked();
    }

    @Override
    protected Label getTitleLabel() {
        return conTitleLabel;
    }

    @Override
    protected Label getHeaderLabel() {
        return conHeaderLabel;
    }

    @Override
    protected Label getBodyLabel() {
        return conBodyLabel;
    }
}
