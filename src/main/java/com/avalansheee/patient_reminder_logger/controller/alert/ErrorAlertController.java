package com.avalansheee.patient_reminder_logger.controller.alert;


import com.avalansheee.patient_reminder_logger.Alert;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;


public class ErrorAlertController extends AlertController{


    @FXML AnchorPane errorHeaderBar;
    @FXML private MFXButton closeButton;

    @FXML Label errorTitleLabel;
    @FXML Label errorHeaderLabel;
    @FXML Label errorBodyLabel;


    @FXML MFXButton okButton;

    protected Alert alert;



    @FXML
    public void initialize() {

        headerBar = errorHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();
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
