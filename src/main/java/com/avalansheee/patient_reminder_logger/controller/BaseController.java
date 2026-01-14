package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.util.SystemTrayManager;
import io.github.palexdev.materialfx.controls.MFXButton;


import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.layout.HBox;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


public abstract class BaseController {

    private final List<Runnable> headerBarEventHandlerRemovers = new ArrayList<>();

    private static final Logger LOGGER = LoggerFactory.getLogger(BaseController.class);

    private double xOffset = 0;
    private double yOffset = 0;

    public final double SCREEN_WIDTH = Screen.getPrimary().getVisualBounds().getWidth();
    public final double SCREEN_HEIGHT = Screen.getPrimary().getVisualBounds().getHeight();



    @FXML protected HBox headerPane;
    @FXML protected MFXButton closeButton;
    @FXML protected MFXButton minimizeButton;
    @FXML protected MFXButton maximizeButton;
    @FXML protected MFXButton toTaskBarButton;
    @FXML protected MFXButton toTrayButton;



    protected void setupWindowControls() {

        if (headerPane != null) {
            headerPane.setOnMousePressed(event -> {
                xOffset = event.getSceneX();
                yOffset = event.getSceneY();
            });

            headerPane.setOnMouseDragged(event -> {
                Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
                stage.setX(event.getScreenX() - xOffset);
                stage.setY(event.getScreenY() - yOffset);
            });

            headerBarEventHandlerRemovers.add(()-> headerPane.setOnMousePressed(null));
            headerBarEventHandlerRemovers.add(()-> headerPane.setOnMouseDragged(null));
        }


        if (toTaskBarButton != null) {
            toTaskBarButton.setOnAction(e -> {
                Stage stage = (Stage) toTaskBarButton.getScene().getWindow();
                stage.setIconified(true);
            });
            headerBarEventHandlerRemovers.add(()-> toTaskBarButton.setOnAction(null));
        }

        if (maximizeButton != null) {
            maximizeButton.setOnAction(e -> {
                Stage stage = (Stage) maximizeButton.getScene().getWindow();
                if (!stage.isMaximized()) {
                    stage.setWidth(SCREEN_WIDTH);
                    stage.setHeight(SCREEN_HEIGHT);
                    stage.centerOnScreen();
                    if (minimizeButton != null) minimizeButton.setVisible(true);
                    maximizeButton.setVisible(false);
                }
            });
            headerBarEventHandlerRemovers.add(()-> maximizeButton.setOnAction(null));
        }

        if (minimizeButton != null) {
            minimizeButton.setOnAction(e -> {
                Stage stage = (Stage) minimizeButton.getScene().getWindow();
                stage.sizeToScene();
                stage.centerOnScreen();
                minimizeButton.setVisible(false);
                if (maximizeButton != null) maximizeButton.setVisible(true);
            });
            headerBarEventHandlerRemovers.add(()-> minimizeButton.setOnAction(null));
        }

        if (toTrayButton != null) {
            toTrayButton.setOnAction(e -> {
                Stage stage = (Stage) toTrayButton.getScene().getWindow();
                SystemTrayManager.setup(stage, "İmplant Takibi", "/com/avalansheee/patient_reminder_logger/images/app-logo.png");
                SystemTrayManager.hideToTray(stage);
            });
            headerBarEventHandlerRemovers.add(() -> toTrayButton.setOnAction(null));
        }


        if (closeButton != null) {
            closeButton.setOnAction(e -> {
                Stage stage = (Stage) closeButton.getScene().getWindow();
                stage.close();
            });
            headerBarEventHandlerRemovers.add(()-> closeButton.setOnAction(null));
        }

    }


    protected void disposeHeaderBarEventHandlers() {
        headerBarEventHandlerRemovers.forEach(Runnable::run);
        headerBarEventHandlerRemovers.clear();
    }

    protected void nullifyControllerFields() {
        for (Field field : this.getClass().getDeclaredFields()) {
            if (field.getType() == Logger.class) {
                continue;
            }
            field.setAccessible(true);
            try {
                if (field.get(this) != null) {
                    field.set(this, null);
                }
            } catch (IllegalAccessException e) {
                LOGGER.error("Could not set field {}.", field.getName(), e);
            }
        }
    }




    }







