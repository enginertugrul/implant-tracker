package com.avalansheee.patient_reminder_logger.controller.alert;


import com.avalansheee.patient_reminder_logger.Alert;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class ConfirmationAlertController extends AlertController {


    @FXML private BorderPane mainPane;
    @FXML private HBox headerPane;
    @FXML private MFXButton closeButton;
    @FXML private MFXButton sureButton;
    @FXML private MFXButton cancelButton;

    @FXML private Label conTitleLabel;
    @FXML private Label conHeaderLabel;
    @FXML private Label conBodyLabel;


    protected Alert alert;

    private Boolean sureButtonClicked = false;


    @FXML
    public void initialize() {
        curveEdgesOnRegion(mainPane, 25 ,25);
        enableWindowDraggingOnPane(headerPane);
        enableCloseOnButton(closeButton);
        enableCloseOnButton(cancelButton);

        conBodyLabel.setWrapText(true);
    }


    @FXML
    private void sureClicked(ActionEvent event) {
        sureButtonClicked = true;
        Stage stage = (Stage) closeButton.getScene().getWindow();
        stage.close();
    }


    @Override
    public Boolean getResult() {
        return sureButtonClicked;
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
