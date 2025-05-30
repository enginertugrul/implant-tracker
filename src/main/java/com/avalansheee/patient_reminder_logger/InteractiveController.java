package com.avalansheee.patient_reminder_logger;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Region;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;



public abstract class InteractiveController extends BaseController {

    protected ServiceManager serviceManager;


    public void setServiceManager(ServiceManager serviceManager) {
        this.serviceManager = serviceManager;
    }




    protected void switchScene(Stage stage, ViewFile viewFile) {
        try {

            FXMLLoader loader = new FXMLLoader(InteractiveController.class.getResource(viewFile.getFileName()));
            Region mainPane = loader.load(); // some views are AnchorPane, some are BorderPane, common superclass (Region) to handle both


            InteractiveController controller = loader.getController();
            controller.setServiceManager(serviceManager);
            serviceManager.injectDependencies(controller);

            stage.setResizable(true);

            if(mainPane.getPrefWidth() == -1.0 && mainPane.getPrefHeight() == -1.0) { // if no preferred size is set on fxml, set fullscreen

                stage.setWidth(SCREEN_WIDTH);
                stage.setHeight(SCREEN_HEIGHT);

            } else { // if preferred size is set on fxml , use it
                stage.setWidth(mainPane.getPrefWidth());
                stage.setHeight(mainPane.getPrefHeight());
            }


            Scene newScene = new Scene(mainPane);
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
            FXMLLoader loader = new FXMLLoader(InteractiveController.class.getResource("/com/avalansheee/patient_reminder_logger/view/" + fileName));
            BorderPane root = loader.load();
            Stage alertStage = new Stage();


            AlertController alertController = loader.getController();
            alertController.setAlert(alert);
            Boolean sureClicked;


            playSound(alert.getAlertType().getSoundFile());

            alertStage.setScene(new Scene(root));

            alertStage.initModality(Modality.APPLICATION_MODAL);
            alertStage.initStyle(StageStyle.TRANSPARENT);
            alertStage.showAndWait();

            sureClicked = alertController.getResult();



            return sureClicked;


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
