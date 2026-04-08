package com.avalansheee.patient_reminder_logger.controller.interactive;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.ViewFile;
import com.avalansheee.patient_reminder_logger.controller.BaseController;
import com.avalansheee.patient_reminder_logger.controller.alert.AlertController;
import com.avalansheee.patient_reminder_logger.controller.alert.AuthenticationAlertController;
import com.avalansheee.patient_reminder_logger.controller.alert.ConfirmationAlertController;
import com.avalansheee.patient_reminder_logger.di.InjectionSupport;
import com.avalansheee.patient_reminder_logger.model.dto.appointment.AppointmentViewDTO;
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



public abstract class InteractiveController extends BaseController {


    private static final Logger LOGGER = LoggerFactory.getLogger(InteractiveController.class);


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

            InjectionSupport.wire(controller);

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


    public void switchScene(Stage currentStage, ViewFile viewFile) {
        switchScene(currentStage, viewFile, null);
    }




    protected Boolean popUpAlert(Alert alert) {

        try {

            String fileName = alert.getAlertType().getFxmlFile();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/avalansheee/patient_reminder_logger/view/alert/" + fileName));
            BorderPane root = loader.load();

            AlertController alertController = loader.getController();
            alertController.setupAlertLabels(alert);

            if (alertController instanceof AuthenticationAlertController) {
                InjectionSupport.wire(alertController); // Auth alert requires AdminService.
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

    protected abstract void disposeEventHandlers();



}
