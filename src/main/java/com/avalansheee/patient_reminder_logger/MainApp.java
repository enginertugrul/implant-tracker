package com.avalansheee.patient_reminder_logger;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.StageStyle;


public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {

        AppointmentRepository repo = new AppointmentRepositoryImpl();
        AppointmentService appointmentService = new AppointmentServiceImpl(repo);
        ServiceManager serviceManager = new ServiceManager(appointmentService);





        FXMLLoader loader = new FXMLLoader(getClass().getResource(ViewFile.LOGIN_PAGE.getFileName()));
        AnchorPane anchorPane = loader.load();


        InteractiveController controller = loader.getController();
        controller.setServiceManager(serviceManager);

        Image appLogo = new Image(getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/appLogo.png"));
        primaryStage.getIcons().add(appLogo);


        primaryStage.setResizable(true);
        primaryStage.setWidth(anchorPane.getPrefWidth());
        primaryStage.setHeight(anchorPane.getPrefHeight());
        Scene loginScene = new Scene(anchorPane);

        primaryStage.setScene(loginScene);

        primaryStage.centerOnScreen();
        primaryStage.initStyle(StageStyle.TRANSPARENT);
        primaryStage.isAlwaysOnTop();
        loginScene.setFill(Color.TRANSPARENT);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
