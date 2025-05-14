package com.avalansheee.patient_reminder_logger;


import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;



public class AlertManager {






    public static Boolean popUpAlert(Alert alert) {

        Boolean sureClicked = null;

        try {

            FXMLLoader loader = new FXMLLoader(AlertManager.class.getResource("/com/avalansheee/patient_reminder_logger/view/" + alert.getAlertType().getFxmlFile()));
            BorderPane root = loader.load();
            Stage alertStage = new Stage();

            ConfirmationAlertController confirmationAlertController = null;  // to extract the "sureClicked" out of switch scope


            switch (alert.getAlertType()) {
                case APPROVED:
                    ApprovedAlertController approvedAlertController = loader.getController();
                    approvedAlertController.setAlarm(alert);
                    break;

                case CONFIRMATION:
                    confirmationAlertController = loader.getController();
                    confirmationAlertController.setAlarm(alert);
                    sureClicked = confirmationAlertController.isOkButtonClicked();
                    break;

                case ERROR:
                    ErrorAlertController errorAlertController = loader.getController();
                    errorAlertController.setAlarm(alert);
                    break;

                case WARNING:
                    WarnAlertController warnAlertController = loader.getController();
                    warnAlertController.setAlert(alert);
                    break;

                default:
                    throw new IllegalArgumentException("Invalid alert type: " + alert.getAlertType());

            }

            ringAlert(alert.getAlertType().getSoundFile());

            alertStage.setScene(new Scene(root));

            alertStage.initModality(Modality.APPLICATION_MODAL);
            alertStage.initStyle(StageStyle.TRANSPARENT);
            alertStage.showAndWait();

            if (confirmationAlertController != null) {
                sureClicked = confirmationAlertController.isOkButtonClicked();
            }


            return sureClicked;


        } catch (Exception e) {
            e.printStackTrace();
        }


        return null;


    }


    public static void ringAlert(String fileName) {


        if (fileName.equals("errorAlert.mp3") || fileName.equals("warnAlert.mp3") || fileName.equals("confirmationAlert.mp3") || fileName.equals("approvedAlert.mp3")) {
            java.net.URL resource = AlertManager.class.getResource("/" + fileName);
            String resourcePath = null;
            if (resource != null) {
                resourcePath = resource.toString();
            }
            Media media = new Media(resourcePath);
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();
        }


    }


}

