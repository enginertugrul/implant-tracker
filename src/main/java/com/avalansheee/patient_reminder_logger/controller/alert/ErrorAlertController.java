package com.avalansheee.patient_reminder_logger.controller.alert;


import com.avalansheee.patient_reminder_logger.Alert;
import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;


public class ErrorAlertController extends AlertController{


    @FXML private AnchorPane errorHeaderBar;
    @FXML private MFXButton closeButton;

    @FXML private Label errorTitleLabel;
    @FXML private Label errorHeaderLabel;
    @FXML private Label errorBodyLabel;


    @FXML private MFXButton okButton;

    protected Alert alert;



    @FXML
    public void initialize() {

        headerBar = errorHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();
        setOkButtonClick();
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
