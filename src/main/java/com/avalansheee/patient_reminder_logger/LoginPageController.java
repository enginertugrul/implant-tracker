package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class LoginPageController extends BaseController{

    @FXML
    private MFXPasswordField passwordField;

    @FXML
    private MFXTextField usernameField;

    @FXML private MFXButton minimizeButton;
    @FXML private MFXButton maximizeButton;
    @FXML private MFXButton closeButton;
    @FXML MFXButton toTaskBar;
    @FXML private AnchorPane headerBar;


    private DatabaseConnector dbHelper = new DatabaseConnector();


    @FXML
    public void initialize() {

        super.headerBar = headerBar;
        super.closeButton = closeButton;
        super.minimizeButton = minimizeButton;
        super.maximizeButton = maximizeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();



    }



    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (dbHelper.isValidLogin(username, password)) {

            switchStage("/com/avalansheee/patient_reminder_logger/view/HomePage.fxml");
        } else {

            Alert alert = new Alert(Alert.AlertType.ERROR,
                    "Hata", "Kullanıcı Bilgileri Hatalı", "Lütfen kullanıcı adı ve şifreyi kontrol ediniz ...");

            AlertManager.popUpAlert(alert);

        }
    }



    private void switchStage(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            AnchorPane anchorPane = loader.load();
            Scene insideScene = new Scene(anchorPane);
            Stage insideStage = new Stage();
            insideStage.setScene(insideScene);
            insideStage.setTitle("Home Page");


            insideStage.setWidth(1360);
            insideStage.setHeight(740);
            insideStage.centerOnScreen();


            Image appLogo = new Image(getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/appLogo.png"));
            insideStage.getIcons().add(appLogo);
            insideStage.initStyle(StageStyle.TRANSPARENT);
            insideStage.isAlwaysOnTop();



            insideStage.show();


            Stage loginStage = (Stage) usernameField.getScene().getWindow();
            loginStage.close();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}
