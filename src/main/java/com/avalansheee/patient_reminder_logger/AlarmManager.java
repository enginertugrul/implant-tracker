package com.avalansheee.patient_reminder_logger;


import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;
import java.util.List;

public class AlarmManager {





    public static void alarmChecker() {

        List<Appointment> alarmedAppts = DatabaseConnector.getAlarmedAppts();


        if (alarmedAppts.size() == 0) {
            return;
        }else {
            for (Appointment appt : alarmedAppts) {
                if (appt.getDaysLeft() == 0) {
                    showWarning("Alarm", "Hastayı Bilgilendirmeniz Gerekli","Lütfen " +appt.getPatientNameSurname() + " adlı hastanın randevu bilgisini bugün veriniz"+ "\n\n" + "Randevu Açıklaması: " + appt.getApptDescription() + "\n" + "Telefon Numarası: "+ appt.getPhoneNumber()
                            , "warnAlert.mp3");
                } else if (appt.getDaysLeft() == -1) {
                    showWarning("Alarm", "Hastayı Bilgilendirmeniz Gerekli",appt.getPatientNameSurname() + " adlı hastanın randevu bilgisi dün verilmeliydi."+ "\n\n" + "Randevu Açıklaması: " + appt.getApptDescription() + "\n" + "Telefon Numarası: " + appt.getPhoneNumber()
                            , "warnAlert.mp3");
                } else {
                    showWarning("Alarm", "Hastayı Bilgilendirmeniz Gerekli",appt.getPatientNameSurname() + " adlı hastanın randevu bilgisi "+ -(appt.getDaysLeft()) + " gün önce verilmesi gerekiyordu. " +"\n\n"+ "Randevu Açıklaması: "+ appt.getApptDescription() + "\n" + "Telefon Numarası: "+ appt.getPhoneNumber()
                            , "warnAlert.mp3");
                }

            }
        }

    }



    public static void alarmRinger(String fileName) {

        if (fileName == null) {
            return;
        } else if (fileName.equals("errorAlert.mp3")) {

            java.net.URL resource = AlarmManager.class.getResource("/" + fileName);
            String resourcePath = resource.toString();
            Media media = new Media(resourcePath);
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();

        } else if (fileName.equals("warnAlert.mp3")) {

            java.net.URL resource = AlarmManager.class.getResource("/" + fileName);
            String resourcePath = resource.toString();
            Media media = new Media(resourcePath);
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();

        } else if (fileName.equals("confirmationAlert.mp3")) {

            java.net.URL resource = AlarmManager.class.getResource("/" + fileName);
            String resourcePath = resource.toString();
            Media media = new Media(resourcePath);
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();

        }else if (fileName.equals("approvedAlert.mp3")) {

            java.net.URL resource = AlarmManager.class.getResource("/" + fileName);
            String resourcePath = resource.toString();
            Media media = new Media(resourcePath);
            MediaPlayer mediaPlayer = new MediaPlayer(media);
            mediaPlayer.play();

        }else{
            System.err.println("Alarm dosyası bulunamadı.");
        }



    }



    public static void showError(String title, String header ,String content, String fileName) {


        try {
            FXMLLoader loader = new FXMLLoader(AlarmManager.class.getResource("/com/avalansheee/patient_reminder_logger/view/ErrorAlert.fxml"));
            BorderPane root = loader.load();
            ErrorAlertController errorAlertController = loader.getController();



            alarmRinger(fileName);
            Alarm alarm = new Alarm(title, header, content);
            errorAlertController.setAlarm(alarm);


            Stage errorStage = new Stage();
            errorStage.setScene(new Scene(root));

            errorStage.initModality(Modality.APPLICATION_MODAL);
            errorStage.initStyle(StageStyle.UNDECORATED);



            errorStage.showAndWait();



        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }



    public static void showWarning(String title, String header , String content, String fileName) {


        try {
            FXMLLoader loader = new FXMLLoader(AlarmManager.class.getResource("/com/avalansheee/patient_reminder_logger/view/WarnAlert.fxml"));
            BorderPane root = loader.load();
            WarnAlertController warnAlertController = loader.getController();



            alarmRinger(fileName);
            Alarm alarm = new Alarm(title, header, content);
            warnAlertController.setAlarm(alarm);


            Stage warnStage = new Stage();
            warnStage.setScene(new Scene(root));

            warnStage.initModality(Modality.APPLICATION_MODAL);
            warnStage.initStyle(StageStyle.UNDECORATED);



            warnStage.showAndWait();


            warnStage.close();


        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }



    public static Boolean showConfirmation(String title, String header ,String content, String fileName) {


        try {
            FXMLLoader loader = new FXMLLoader(AlarmManager.class.getResource("/com/avalansheee/patient_reminder_logger/view/ConfirmationAlert.fxml"));
            BorderPane root = loader.load();
            ConfirmationAlertController confirmationAlertController = loader.getController();



            alarmRinger(fileName);
            Alarm alarm = new Alarm(title, header, content);
            confirmationAlertController.setAlarm(alarm);


            Stage confirmationStage = new Stage();
            confirmationStage.setScene(new Scene(root));

            confirmationStage.initModality(Modality.APPLICATION_MODAL);
            confirmationStage.initStyle(StageStyle.UNDECORATED);



            confirmationStage.showAndWait();


            return confirmationAlertController.isOkButtonClicked();


        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }




    public static void showApproved(String title, String header ,String content, String fileName) {

        try {
            FXMLLoader loader = new FXMLLoader(AlarmManager.class.getResource("/com/avalansheee/patient_reminder_logger/view/ApprovedAlert.fxml"));
            BorderPane root = loader.load();
            ApprovedAlertController approvedAlertController = loader.getController();



            alarmRinger(fileName);
            Alarm alarm = new Alarm(title, header, content);
            approvedAlertController.setAlarm(alarm);


            Stage approvedStage = new Stage();
            approvedStage.setScene(new Scene(root));

            approvedStage.initModality(Modality.APPLICATION_MODAL);
            approvedStage.initStyle(StageStyle.TRANSPARENT);



            approvedStage.showAndWait();


            approvedStage.close();


        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }



}

