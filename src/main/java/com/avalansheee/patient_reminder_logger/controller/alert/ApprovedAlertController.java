package com.avalansheee.patient_reminder_logger.controller.alert;


import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.AnchorPane;


public class ApprovedAlertController extends AlertController{



    @FXML private AnchorPane approvedHeaderBar;

    @FXML private MFXButton closeButton;
    @FXML private MFXButton okButton;

    @FXML private Label apprTitleLabel;
    @FXML private Label apprHeaderLabel;
    @FXML private Label apprBodyLabel;






    @FXML
    public void initialize() {

        apprBodyLabel.setWrapText(true);

        headerBar = approvedHeaderBar;
        super.closeButton = closeButton;
        super.okButton = okButton;

        setupWindowControls();
        setOkButtonClick();

    }




    @Override
    protected Label getTitleLabel() {
        return apprTitleLabel;
    }

    @Override
    protected Label getHeaderLabel() {
        return apprHeaderLabel;
    }

    @Override
    protected Label getBodyLabel() {
        return apprBodyLabel;
    }
}

