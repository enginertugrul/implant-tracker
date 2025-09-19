package com.avalansheee.patient_reminder_logger.controller.alert;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;

public class WarningAlertController extends AlertController{


    @FXML private AnchorPane warnHeaderBar;

    @FXML private MFXButton closeButton;
    @FXML private MFXButton okButton;

    @FXML private Label warnTitleLabel;
    @FXML private Label warnHeaderLabel;
    @FXML private Label warnBodyLabel;




    @FXML
    public void initialize() {

        headerBar = warnHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();
        setOkButtonClick();
        warnBodyLabel.setWrapText(true);

    }

    @Override
    protected Label getTitleLabel() {
        return warnTitleLabel;
    }

    @Override
    protected Label getHeaderLabel() {
        return warnHeaderLabel;
    }

    @Override
    protected Label getBodyLabel() {
        return warnBodyLabel;
    }




}
