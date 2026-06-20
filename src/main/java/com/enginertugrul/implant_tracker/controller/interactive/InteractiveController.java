package com.enginertugrul.implant_tracker.controller.interactive;

import com.enginertugrul.implant_tracker.ui.alert.Alert;
import com.enginertugrul.implant_tracker.enums.ViewFile;
import com.enginertugrul.implant_tracker.controller.BaseController;
import com.enginertugrul.implant_tracker.controller.alert.AlertController;
import com.enginertugrul.implant_tracker.controller.alert.AuthenticationAlertController;
import com.enginertugrul.implant_tracker.controller.alert.ConfirmationAlertController;
import com.enginertugrul.implant_tracker.di.DependencyInjector;
import com.enginertugrul.implant_tracker.model.dto.appointment.AppointmentViewDTO;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;


/**
 * <p>Defines shared interaction utilities for scene switching and alert display in interactive controllers.
 * Coordinates controller dependency injection, FXML loading, and alert dialog orchestration.
 *
 * @implNote Scene changes explicitly clear registered title-bar and controller-specific handlers before loading new views.
 *
 * @apiNote Subclasses should call {@code switchScene(...)} instead of directly replacing {@code Scene} instances to keep handler cleanup consistent.
 *
 * @see com.enginertugrul.implant_tracker.enums.ViewFile
 * @see com.enginertugrul.implant_tracker.di.DependencyInjector
 */
public abstract class InteractiveController extends BaseController {


    private static final Logger LOGGER = LoggerFactory.getLogger(InteractiveController.class);


    /**
     * Switches the given stage to the specified view and optionally preloads data for alteration flows.
     * If {@code appointmentViewDTO} is non-{@code null} and the loaded controller is an {@code AlterationController},
     * {@code AlterationController#loadPageWithData(AppointmentViewDTO)} is invoked before dependency injection.
     *
     * @param stage              the target {@code Stage} to update; must not be {@code null}.
     * @param viewFile           the view descriptor to load; must not be {@code null}.
     * @param appointmentViewDTO the appointment data to preload; may be {@code null}.
     *
     * @throws NullPointerException if {@code stage} or {@code viewFile} is {@code null}.
     * @throws RuntimeException     if the FXML cannot be loaded or the scene cannot be constructed.
     *
     * @see com.enginertugrul.implant_tracker.enums.ViewFile
     */
    protected void switchScene(Stage stage, ViewFile viewFile, AppointmentViewDTO appointmentViewDTO) {

        disposeTitleBarEventHandlers();
        disposeEventHandlers();

        try {

            stage.setScene(null);

            FXMLLoader loader = new FXMLLoader(getClass().getResource(viewFile.getFileName()));
            BorderPane mainPane = loader.load();

            InteractiveController controller = loader.getController();

            if ( appointmentViewDTO != null && controller instanceof AlterationController) {
                ((AlterationController)controller).loadPageWithData(appointmentViewDTO);
            }

            DependencyInjector.injectDependencies(controller);

            if(mainPane.getPrefWidth() == -1.0 && mainPane.getPrefHeight() == -1.0) { // if no preferred size is set on fxml, set fullscreen
                stage.setWidth(SCREEN_WIDTH);
                stage.setHeight(SCREEN_HEIGHT);

            } else { // if preferred size is set on fxml , use it
                stage.setWidth(mainPane.getPrefWidth());
                stage.setHeight(mainPane.getPrefHeight());
            }


            Scene newScene = new Scene(mainPane);
            newScene.setFill(Color.TRANSPARENT);
            stage.setScene(newScene);
            stage.centerOnScreen();


        } catch (Exception e) {
            String fullPath = viewFile.getFileName();
            throw new RuntimeException( "Error during scene switch to " + fullPath.substring(fullPath.lastIndexOf("/")+1), e);
        }

    }

    /**
     * Switches the given stage to the specified view without preloaded appointment data.
     */
    protected void switchScene(Stage currentStage, ViewFile viewFile) {
        switchScene(currentStage, viewFile, null);
    }


    /**
     * Displays an alert dialog and returns the user decision when applicable.
     * Authentication and confirmation alerts are shown modally and block until completion.
     *
     * @param alert the alert to display; must not be {@code null}.
     *
     * @return the alert result, or {@code null} when the alert does not produce a decision.
     *
     * @throws NullPointerException if {@code alert} is {@code null}.
     * @throws RuntimeException     if the alert FXML cannot be loaded or the dialog cannot be shown.
     *
     * @see com.enginertugrul.implant_tracker.ui.alert.Alert
     * @see com.enginertugrul.implant_tracker.ui.alert.AlertType
     */
    protected Boolean popUpAlert(Alert alert) {

        try {

            String fileName = alert.getAlertType().getFxmlFile();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/enginertugrul/implant_tracker/view/alert/" + fileName));
            BorderPane root = loader.load();

            AlertController alertController = loader.getController();
            alertController.setupAlertLabels(alert);

            if (alertController instanceof AuthenticationAlertController) {
                DependencyInjector.injectDependencies(alertController); // Auth alert requires AdminService.
            }

            playSound(alert.getAlertType().getSoundFile());

            Stage alertStage = new Stage();
            alertStage.setScene(new Scene(root));
            alertStage.getScene().setFill(Color.TRANSPARENT);
            alertStage.initModality(Modality.APPLICATION_MODAL);
            alertStage.initStyle(StageStyle.TRANSPARENT);
            alertStage.setAlwaysOnTop(true);


            if (alertController instanceof AuthenticationAlertController || alertController instanceof ConfirmationAlertController) {
                alertStage.showAndWait(); // primaryStage has to wait for returned value from these popUp stage alerts.
            } else {
                alertStage.show();
            }


            return alertController.getResult();

        } catch (Exception e) {
            String fullPath = alert.getAlertType().getFxmlFile();
            throw new RuntimeException("Error during popping up: " + fullPath.substring(fullPath.lastIndexOf("/") + 1), e);
        }
    }


    /**
     * Plays the sound resource by path.
     * Errors during playback are logged and do not propagate.
     *
     * @param fileName the resource path relative to the classpath root; must not be {@code null}.
     */
    protected void playSound(String fileName) {

        URL resource = getClass().getResource("/" + fileName);
        String resourcePath = null;
        if (resource != null) {
            resourcePath = resource.toString();
        }


        try {
            Media media = new Media(resourcePath);
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
        } catch (Exception e) {
            LOGGER.error("Media can't be played" ,e);
        }

    }

    /**
     * Removes controller-specific event handlers installed by subclasses.
     * Implementations must clear any listeners or handlers to prevent leaks during scene switches.
     */
    protected abstract void disposeEventHandlers();



}
