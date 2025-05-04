package com.avalansheee.patient_reminder_logger;

import io.github.palexdev.materialfx.controls.MFXButton;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;

public abstract class BaseController {

    protected double xOffset = 0;
    protected double yOffset = 0;

    protected AnchorPane headerBar;
    protected MFXButton closeButton;
    protected MFXButton minimizeButton;
    protected MFXButton maximizeButton;
    protected MFXButton toTaskBar;
    protected MFXButton okButton;

    protected void setupWindowControls() {



        if (toTaskBar != null) {
            toTaskBar.setOnAction(event -> {
                Stage stage = (Stage) toTaskBar.getScene().getWindow();
                stage.setIconified(true);
            });
        }

        if (maximizeButton != null) {
            maximizeButton.setOnAction(event -> {
                Stage stage = (Stage) maximizeButton.getScene().getWindow();
                if (!stage.isMaximized()) {
                    stage.setMaximized(true);
                    if (minimizeButton != null) minimizeButton.setVisible(true);
                    maximizeButton.setVisible(false);
                }
            });
        }

        if (minimizeButton != null) {
            minimizeButton.setOnAction(event -> {
                Stage stage = (Stage) minimizeButton.getScene().getWindow();
                stage.setMaximized(false);
                minimizeButton.setVisible(false);
                if (maximizeButton != null) maximizeButton.setVisible(true);
            });
        }

        if (closeButton != null) {
            closeButton.setOnAction(event -> {
                Stage stage = (Stage) closeButton.getScene().getWindow();
                stage.close();
            });
        }

        if (okButton != null) {
            okButton.setOnAction(event -> {
                Stage stage = (Stage) okButton.getScene().getWindow();
                stage.close();
            });
        }

        if (headerBar != null) {
            headerBar.setOnMousePressed(event -> {
                xOffset = event.getSceneX();
                yOffset = event.getSceneY();
            });

            headerBar.setOnMouseDragged(event -> {
                Stage stage = (Stage) ((AnchorPane) event.getSource()).getScene().getWindow();
                stage.setX(event.getScreenX() - xOffset);
                stage.setY(event.getScreenY() - yOffset);
            });
        }
    }
}