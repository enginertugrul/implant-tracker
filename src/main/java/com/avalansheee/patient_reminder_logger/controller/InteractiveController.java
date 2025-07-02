package com.avalansheee.patient_reminder_logger.controller;

import com.avalansheee.patient_reminder_logger.Alert;
import com.avalansheee.patient_reminder_logger.AlertType;
import com.avalansheee.patient_reminder_logger.ViewFile;
import com.avalansheee.patient_reminder_logger.controller.alert.AlertController;
import com.avalansheee.patient_reminder_logger.di.DependencyInjector;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;



public abstract class InteractiveController extends BaseController {

//    protected ServiceManager serviceManager;




    protected void switchScene(Stage stage, ViewFile viewFile) {
        try {

            FXMLLoader loader = new FXMLLoader(InteractiveController.class.getResource(viewFile.getFileName()));
            Region mainPane = loader.load(); // some views are AnchorPane, some are BorderPane, common superclass (Region) to handle both


            InteractiveController controller = loader.getController();
            DependencyInjector.injectDependencies(controller);

            stage.setResizable(true);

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


            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }




    protected Boolean popUpAlert(Alert alert) {


        try {

            String fileName = alert.getAlertType().getFxmlFile();
            FXMLLoader loader = new FXMLLoader(InteractiveController.class.getResource("/com/avalansheee/patient_reminder_logger/view/alert/" + fileName));
            BorderPane root = loader.load();
            Stage alertStage = new Stage();


            AlertController alertController = loader.getController();
            alertController.setAlert(alert);

            if (alert.getAlertType() == AlertType.AUTHENTICATION) {
                DependencyInjector.injectDependencies(alertController); // Auth alert requires AdminService.
            }


            Boolean returnedValue;


            playSound(alert.getAlertType().getSoundFile());

            alertStage.setScene(new Scene(root));

            alertStage.initModality(Modality.APPLICATION_MODAL);
            alertStage.initStyle(StageStyle.TRANSPARENT);
            alertStage.showAndWait();

            returnedValue = alertController.getResult();



            return returnedValue;


        } catch (Exception e) {
            e.printStackTrace();
        }


        return false;

    }


    protected void playSound(String fileName) {


        java.net.URL resource = InteractiveController.class.getResource("/" + fileName);
        String resourcePath = null;
        if (resource != null) {
            resourcePath = resource.toString();
        }


        Media media = new Media(resourcePath);
        MediaPlayer mediaPlayer = new MediaPlayer(media);
        mediaPlayer.play();


    }




}
