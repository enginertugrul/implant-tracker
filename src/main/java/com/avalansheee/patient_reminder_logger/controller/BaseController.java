package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.utils.JPAUtil;
import io.github.palexdev.materialfx.controls.MFXButton;


import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

public abstract class BaseController {



    protected double xOffset = 0;
    protected double yOffset = 0;

    static Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
    static final double SCREEN_WIDTH = screenBounds.getWidth();
    static final double SCREEN_HEIGHT = screenBounds.getHeight();

    @FXML protected AnchorPane headerBar;
    @FXML protected MFXButton closeButton;
    @FXML protected MFXButton minimizeButton;
    @FXML protected MFXButton maximizeButton;
    @FXML protected MFXButton toTaskBar;
    @FXML protected MFXButton okButton;
    @FXML protected HBox windowControls;



    protected void setupWindowControls() {

        if (windowControls != null) {
            windowControls.setOnMousePressed(event -> {
                xOffset = event.getSceneX();
                yOffset = event.getSceneY();
            });

            windowControls.setOnMouseDragged(event -> {
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setX(event.getScreenX() - xOffset);
                stage.setY(event.getScreenY() - yOffset);
            });
        }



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
                    stage.setWidth(SCREEN_WIDTH);
                    stage.setHeight(SCREEN_HEIGHT);
                    stage.centerOnScreen();
                    if (minimizeButton != null) minimizeButton.setVisible(true);
                    maximizeButton.setVisible(false);
                }
            });
        }

        if (minimizeButton != null) {
            minimizeButton.setOnAction(event -> {
                Stage stage = (Stage) minimizeButton.getScene().getWindow();
                stage.sizeToScene();
                stage.centerOnScreen();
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







