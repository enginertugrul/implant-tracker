package com.avalansheee.patient_reminder_logger.controller.alert;


import com.avalansheee.patient_reminder_logger.Alert;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;


public class ErrorAlertController extends AlertController{

    @FXML private BorderPane mainPane;
    @FXML private HBox headerPane;
    @FXML private MFXButton closeButton;

    @FXML private Label errorTitleLabel;
    @FXML private Label errorHeaderLabel;
    @FXML private Label errorBodyLabel;


    @FXML private MFXButton okButton;

    protected Alert alert;



    @FXML
    public void initialize() {

        curveEdgesOnRegion(mainPane, 25 ,25 );
        enableWindowDraggingOnPane(headerPane);
        enableCloseOnButton(okButton);
        enableCloseOnButton(closeButton);

        errorBodyLabel.setWrapText(true);

    }

    @Override
    protected Label getTitleLabel() {
        return errorTitleLabel;
    }

    @Override
    protected Label getHeaderLabel() {
        return errorHeaderLabel;
    }

    @Override
    protected Label getBodyLabel() {
        return errorBodyLabel;
    }


}
