package com.avalansheee.patient_reminder_logger.controller;


import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.service.AdminService;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

import static com.avalansheee.patient_reminder_logger.MainApp.authenticated;


public class LoginController extends InteractiveController implements AdminServiceAware {


    private AdminService adminService;

    @Override
    public void setAdminService(AdminService adminService) {
        this.adminService = adminService;
    }

    @FXML
    private MFXPasswordField passwordField;

    @FXML
    private MFXTextField usernameField;


    @FXML private MFXButton closeButton;
    @FXML MFXButton toTaskBar;
    @FXML private HBox windowControls;



    @FXML
    public void initialize() {

        super.windowControls = windowControls;
        super.closeButton = closeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();


    }





    @FXML
    public void handleLogin() {

        String username = usernameField.getText();
        String password = passwordField.getText();

        if (adminService.validateAdmin(username, password)) {

            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            switchScene(currentStage, ViewFile.HOME_PAGE);
        } else {
            Alert alert = new Alert.Builder(AlertType.ERROR)
                    .headline("Hata")
                    .header("Kullanıcı Bilgileri Hatalı")
                    .content("Lütfen kullanıcı adı ve şifre bilgilerinizi kontrol ediniz ...")
                    .build();
            popUpAlert(alert);
        }

    }


    @FXML
    public void registerButtonClicked() {

        Stage currentStage = (Stage) usernameField.getScene().getWindow();

        if (authenticated) {
            switchScene(currentStage, ViewFile.REGISTER_PAGE);
            return;}

        Alert alert = new Alert.Builder(AlertType.AUTHENTICATION)
                .headline("Doğrulama Gerekli! ")
                .header("Admin Paneli Doğrulama")
                .content("Admin paneline giriş için doğrulama yapmanız gerekmektedir. Lütfen admin kullanıcı adı şifrenizi giriniz.")
                .build();

        authenticated = popUpAlert(alert);


        if (authenticated) {
            switchScene(currentStage, ViewFile.REGISTER_PAGE);
        }




    }






















}
