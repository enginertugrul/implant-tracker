package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.util.SystemTrayManager;
import io.github.palexdev.materialfx.controls.MFXButton;


import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


public abstract class BaseController {

    private final List<Runnable> titleBarEventHandlerRemovers = new ArrayList<>();

    private static final Logger LOGGER = LoggerFactory.getLogger(BaseController.class);

    private double xOffset = 0;
    private double yOffset = 0;

    public final double SCREEN_WIDTH = Screen.getPrimary().getVisualBounds().getWidth();
    public final double SCREEN_HEIGHT = Screen.getPrimary().getVisualBounds().getHeight();


    protected void curveEdgesOnRegion(Region region, double arcWidth, double arcHeight) {

        if (region != null) {

            Rectangle clip = new Rectangle();
            clip.setArcWidth(arcWidth);
            clip.setArcHeight(arcHeight);

            clip.widthProperty().bind(region.widthProperty());
            clip.heightProperty().bind(region.heightProperty());

            region.setClip(clip);
        }

    }


    protected void enableWindowDraggingOnPane(Pane titlePane) {

        titlePane.setOnMousePressed(event -> {
            xOffset = event.getSceneX();
            yOffset = event.getSceneY();
        });

        titlePane.setOnMouseDragged(event -> {
            Stage stage = (Stage) ((Pane) event.getSource()).getScene().getWindow();
            stage.setX(event.getScreenX() - xOffset);
            stage.setY(event.getScreenY() - yOffset);
        });

        titleBarEventHandlerRemovers.add(() -> titlePane.setOnMousePressed(null));
        titleBarEventHandlerRemovers.add(() -> titlePane.setOnMouseDragged(null));

    }


    protected void enableHideToTrayOnButton(MFXButton toTrayButton) {
        toTrayButton.setOnAction(e -> {
            Stage stage = (Stage) toTrayButton.getScene().getWindow();
            SystemTrayManager.setup(stage, "İmplant Takibi", "/com/avalansheee/patient_reminder_logger/images/app-logo.png");
            SystemTrayManager.hideToTray(stage);
        });
        titleBarEventHandlerRemovers.add(() -> toTrayButton.setOnAction(null));
    }


    protected void enableCloseOnButton(MFXButton closeButton) {
        closeButton.setOnAction(e -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });
        titleBarEventHandlerRemovers.add(() -> closeButton.setOnAction(null));
    }


    protected void enableResizeWindowOnButtons(MFXButton minimizeButton, MFXButton maximizeButton) {

        maximizeButton.setOnAction(e -> {
            Stage stage = (Stage) maximizeButton.getScene().getWindow();
            if (!stage.isMaximized()) {
                stage.setWidth(SCREEN_WIDTH);
                stage.setHeight(SCREEN_HEIGHT);

                stage.centerOnScreen();
                maximizeButton.setVisible(false);
                minimizeButton.setVisible(true);
            }
        });

        minimizeButton.setOnAction(e -> {
            Stage stage = (Stage) minimizeButton.getScene().getWindow();
            stage.sizeToScene();
            stage.centerOnScreen();
            maximizeButton.setVisible(true);
            minimizeButton.setVisible(false);
        });


        titleBarEventHandlerRemovers.add(() -> minimizeButton.setOnAction(null));
        titleBarEventHandlerRemovers.add(() -> maximizeButton.setOnAction(null));

    }


    protected void enableToTaskBarOnButton(MFXButton toTaskBarButton) {

        toTaskBarButton.setOnAction(e -> {
            Stage stage = (Stage) toTaskBarButton.getScene().getWindow();
            stage.setIconified(true);
        });
        titleBarEventHandlerRemovers.add(() -> toTaskBarButton.setOnAction(null));

    }


    protected void disposeTitleBarEventHandlers() {
        titleBarEventHandlerRemovers.forEach(Runnable::run);
        titleBarEventHandlerRemovers.clear();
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







