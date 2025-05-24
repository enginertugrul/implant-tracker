package com.avalansheee.patient_reminder_logger;


import io.github.palexdev.materialfx.controls.MFXButton;
import io.github.palexdev.materialfx.controls.MFXPasswordField;
import io.github.palexdev.materialfx.controls.MFXTextField;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;




public class LoginPageController extends InteractiveController{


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



    @FXML
    public void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        if (dbHelper.isValidLogin(username, password)) {

            Stage currentStage = (Stage) usernameField.getScene().getWindow();
            switchScene(currentStage, ViewFile.HOME_PAGE);
        } else {

            Alert alert = new Alert(AlertType.ERROR,
                    "Hata", "Kullanıcı Bilgileri Hatalı", "Lütfen kullanıcı adı ve şifreyi kontrol ediniz ...");
            popUpAlert(alert);

        }
    }

























}
