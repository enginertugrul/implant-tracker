package com.avalansheee.patient_reminder_logger;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;


public class MainApp extends Application {

    @Override
    public void start(Stage loginStage) throws Exception {

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/avalansheee/patient_reminder_logger/view/LoginPage.fxml"));
        Scene loginScene = new Scene(loader.load());



        Image appLogo = new Image(getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/appLogo.png"));
        loginStage.getIcons().add(appLogo);

        loginStage.setScene(loginScene);
        loginStage.setResizable(true);
        loginStage.setWidth(800);
        loginStage.setHeight(750);

        loginStage.initStyle(StageStyle.TRANSPARENT);
        loginStage.isAlwaysOnTop();
        loginScene.setFill(Color.TRANSPARENT);


        loginStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
