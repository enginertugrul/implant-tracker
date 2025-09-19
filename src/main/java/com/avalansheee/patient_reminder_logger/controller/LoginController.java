package com.avalansheee.patient_reminder_logger.controller;


import com.avalansheee.patient_reminder_logger.*;
import com.avalansheee.patient_reminder_logger.di.aware.AdminServiceAware;
import com.avalansheee.patient_reminder_logger.exceptions.AuthenticationException;
import com.avalansheee.patient_reminder_logger.exceptions.DuplicateAdminException;
import com.avalansheee.patient_reminder_logger.exceptions.ServiceException;
import com.avalansheee.patient_reminder_logger.model.dto.admin.AdminFormDTO;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;



public class LoginController extends InteractiveController implements AdminServiceAware {


    private IAdminService adminService;

    @Override
    public void setAdminService(IAdminService adminService) {
        this.adminService = adminService;
    }

    @FXML private MFXPasswordField passwordField;
    @FXML private MFXTextField usernameField;




    @FXML private MFXButton closeButton;
    @FXML private MFXButton toTaskBar;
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

        AdminFormDTO adminFormDTO = new AdminFormDTO(usernameField.getText(), passwordField.getText());

        try {
            if (adminService.login(adminFormDTO)) {
                Stage currentStage = (Stage) usernameField.getScene().getWindow();
                switchScene(currentStage, ViewFile.HOME_PAGE);
            } else {
                Alert errorAlert = new Alert.Builder(AlertType.ERROR)
                        .title("Hata")
                        .header("Kullanıcı Bilgileri Hatalı")
                        .content("Lütfen kullanıcı adı ve şifre bilgilerinizi kontrol ediniz ...")
                        .build();
                popUpAlert(errorAlert);
                passwordField.clear();
            }

        } catch (ServiceException | IllegalArgumentException | DuplicateAdminException | AuthenticationException e) {
            Alert errorAlert = new Alert.Builder(AlertType.ERROR)
                    .title("Hata")
                    .header("Giriş Yapılamadı")
                    .content(e.getMessage())
                    .build();
            popUpAlert(errorAlert);
            passwordField.clear();
        }


    }


    @FXML
    private void handleGoToAdminPanel() {

        Stage currentStage = (Stage) usernameField.getScene().getWindow();

        Alert authAlert = new Alert.Builder(AlertType.AUTHENTICATION)
                .title("Doğrulama Gerekli! ")
                .header("Admin Paneli Doğrulama")
                .content("Admin paneline giriş için doğrulama yapmanız gerekmektedir. Lütfen admin kullanıcı adı şifrenizi giriniz.")
                .build();

            if (popUpAlert(authAlert)) {
                switchScene(currentStage, ViewFile.ADMIN_PANEL_PAGE);
            }

    }




}
