package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.ViewFile;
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

import java.net.URL;

import static com.avalansheee.patient_reminder_logger.MainApp.SCREEN_HEIGHT;
import static com.avalansheee.patient_reminder_logger.MainApp.SCREEN_WIDTH;


public abstract class InteractiveController extends BaseController {



    protected void switchScene(Stage stage, ViewFile viewFile, AppointmentViewDTO appointmentViewDTO) {

        disposeHeaderBarEventHandlers();
        disposeEventHandlers();

        try {

            stage.setScene(null);

            FXMLLoader loader = new FXMLLoader(getClass().getResource(viewFile.getFileName()));
            BorderPane mainPane = loader.load();

            InteractiveController controller = loader.getController();
            if ( appointmentViewDTO != null || controller instanceof AlterationController) {
                ((AlterationController) controller).setAppointmentView(appointmentViewDTO);
            }

            Thread.startVirtualThread( () -> InjectionSupport.wire(controller));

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


        Media media = new Media(resourcePath);
        MediaPlayer mediaPlayer = new MediaPlayer(media);
        mediaPlayer.play();

    }

    protected abstract void disposeEventHandlers();



}
