package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;




public class LoginPageController extends InteractiveController{


    @FXML
    private MFXPasswordField passwordField;

    @FXML
    private MFXTextField usernameField;


    @FXML private MFXButton closeButton;
    @FXML MFXButton toTaskBar;
    @FXML private HBox windowControls;


    private DatabaseConnector dbHelper = new DatabaseConnector();



    @FXML
    public void initialize() {

        super.windowControls = windowControls;
        super.closeButton = closeButton;
        super.toTaskBar = toTaskBar;
        setupWindowControls();


    }



    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (dbHelper.isValidLogin(username, password)) {

            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            switchScene(currentStage, ViewFile.HOME_PAGE);
        } else {

            Alert alert = new Alert.Builder(AlertType.ERROR)
                    .headline("Hata")
                    .header("Kullanıcı Bilgileri Hatalı")
                    .content("Lütfen kullanıcı adı ve şifreyi kontrol ediniz ...")
                    .build();

            popUpAlert(alert);

        }
    }

























}
