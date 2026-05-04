package com.enginertugrul.implant_tracker.controller;

import com.enginertugrul.implant_tracker.ui.SystemTrayIntegration;
import io.github.palexdev.materialfx.controls.MFXButton;


import javafx.scene.layout.*;
import javafx.scene.shape.Rectangle;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;


/**
 * Defines shared window and title-bar behaviors for JavaFX controllers that manage custom title bar and tray interactions.
 * Stores remover callbacks for event handlers so subclasses can deterministically detach listeners during scene transitions.
 *
 * @implNote Maintains a {@code List<runnable>} of handler removers to avoid leaking event handlers across scene changes.
 *
 * @see com.enginertugrul.implant_tracker.ui.SystemTrayIntegration
 * @see com.enginertugrul.implant_tracker.controller.interactive.InteractiveController
 */
public abstract class BaseController {

    private final List<Runnable> titleBarEventHandlerRemovers = new ArrayList<>();


    private double xOffset = 0;
    private double yOffset = 0;

    public final double SCREEN_WIDTH = Screen.getPrimary().getVisualBounds().getWidth();
    public final double SCREEN_HEIGHT = Screen.getPrimary().getVisualBounds().getHeight();


    /**
     * Applies a rounded-rectangle clip to the given region and keeps the clip size bound to the region size.
     * If {@code region} is {@code null}, this method performs no action.
     *
     * @param region    the {@code Region} to clip; may be {@code null} to skip clipping.
     * @param arcWidth  horizontal diameter of the corner arc
     * @param arcHeight vertical diameter of the corner arc
     */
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


    /**
     * Enables window dragging by installing press and drag handlers on the provided title pane.
     *
     * @param titlePane the {@code Pane} that captures drag gestures; must not be {@code null}.
     * @throws NullPointerException if {@code titlePane} is {@code null}.
     */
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


    /**
     * Wires a button to hide the window to the system tray via {@link com.enginertugrul.implant_tracker.ui.SystemTrayIntegration}.
     *
     * @param toTrayButton the {@code MFXButton} that triggers the tray action; must not be {@code null} and must be attached to a {@code Scene}.
     * @throws NullPointerException if {@code toTrayButton} is {@code null}.
     * @see SystemTrayIntegration
     */
    protected void enableHideToTrayOnButton(MFXButton toTrayButton) {
        toTrayButton.setOnAction(e -> {
            Stage stage = (Stage) toTrayButton.getScene().getWindow();
            SystemTrayIntegration.setup(stage, "İmplant Takibi", "/com/enginertugrul/implant_tracker/images/app-logo.png");
            SystemTrayIntegration.hideToTray(stage);
        });
        titleBarEventHandlerRemovers.add(() -> toTrayButton.setOnAction(null));
    }


    /**
     * Wires a button to close the current window.
     *
     * @param closeButton the {@code MFXButton} that triggers closing; must not be {@code null} and must be attached to a {@code Scene}.
     * @throws NullPointerException if {@code closeButton} is {@code null}.
     */
    protected void enableCloseOnButton(MFXButton closeButton) {
        closeButton.setOnAction(e -> {
            Stage stage = (Stage) closeButton.getScene().getWindow();
            stage.close();
        });
        titleBarEventHandlerRemovers.add(() -> closeButton.setOnAction(null));
    }


    /**
     * Wires buttons to maximize to the primary screen bounds and to restore the window size to its scene.
     *
     * @param minimizeButton the {@code MFXButton} that restores the window size; must not be {@code null} and must be attached to a {@code Scene}.
     * @param maximizeButton the {@code MFXButton} that expands the window to screen bounds; must not be {@code null} and must be attached to a {@code Scene}.
     * @throws NullPointerException if {@code minimizeButton} or {@code maximizeButton} is {@code null}.
     */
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


    /**
     * Wires a button to iconify the current window to the taskbar.
     *
     * @param toTaskBarButton the {@code MFXButton} that triggers iconification; must not be {@code null} and must be attached to a {@code Scene}.
     * @throws NullPointerException if {@code toTaskBarButton} is {@code null}.
     */
    protected void enableToTaskBarOnButton(MFXButton toTaskBarButton) {

        toTaskBarButton.setOnAction(e -> {
            Stage stage = (Stage) toTaskBarButton.getScene().getWindow();
            stage.setIconified(true);
        });
        titleBarEventHandlerRemovers.add(() -> toTaskBarButton.setOnAction(null));

    }


    /**
     * Removes all title‑bar event handlers that were registered
     * via the {@code enable…} methods and clears the internal handler list.
     *
     * <p>Call this method when the controller’s scene is about to be replaced
     * (e.g. during a scene switch) to prevent memory leaks.
     */
    protected void disposeTitleBarEventHandlers() {
        titleBarEventHandlerRemovers.forEach(Runnable::run);
        titleBarEventHandlerRemovers.clear();
    }



}







