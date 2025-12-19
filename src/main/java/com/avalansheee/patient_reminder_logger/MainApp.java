package com.avalansheee.patient_reminder_logger;

import com.avalansheee.patient_reminder_logger.controller.InteractiveController;
import com.avalansheee.patient_reminder_logger.di.ServiceLocator;
import com.avalansheee.patient_reminder_logger.repository.appointment.AppointmentRepositoryImpl;
import com.avalansheee.patient_reminder_logger.repository.appointment.IAppointmentRepository;
import com.avalansheee.patient_reminder_logger.repository.admin.AdminRepositoryImpl;
import com.avalansheee.patient_reminder_logger.repository.admin.IAdminRepository;
import com.avalansheee.patient_reminder_logger.repository.patient.IPatientRepository;
import com.avalansheee.patient_reminder_logger.repository.patient.PatientRepositoryImpl;
import com.avalansheee.patient_reminder_logger.security.JBCryptPasswordHasher;
import com.avalansheee.patient_reminder_logger.security.PasswordHasher;
import com.avalansheee.patient_reminder_logger.service.admin.AdminServiceImpl;
import com.avalansheee.patient_reminder_logger.service.admin.IAdminService;
import com.avalansheee.patient_reminder_logger.service.appointment.AppointmentServiceImpl;
import com.avalansheee.patient_reminder_logger.service.appointment.IAppointmentService;
import com.avalansheee.patient_reminder_logger.service.patient.IPatientService;
import com.avalansheee.patient_reminder_logger.service.patient.PatientServiceImpl;
import com.avalansheee.patient_reminder_logger.util.JPAUtil;
import com.avalansheee.patient_reminder_logger.util.JavaFXUtil;
import io.github.palexdev.materialfx.theming.JavaFXThemes;
import io.github.palexdev.materialfx.theming.MaterialFXStylesheets;
import io.github.palexdev.materialfx.theming.UserAgentBuilder;
import io.github.palexdev.materialfx.theming.base.Theme;
import jakarta.persistence.EntityManagerFactory;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;

public class MainApp extends Application {

    public static final double SCREEN_WIDTH = Screen.getPrimary().getVisualBounds().getWidth();
    public static final double SCREEN_HEIGHT = Screen.getPrimary().getVisualBounds().getHeight();
    private static final Logger LOGGER = LoggerFactory.getLogger(MainApp.class);


    @Override
    public void start(Stage primaryStage) {


        Thread.currentThread().setUncaughtExceptionHandler((t, e) -> {
                    // Found MaterialFX bug related to MFXComboBox. Shouldn't trigger UncaughtExceptionHandler
                    if (e instanceof IllegalArgumentException && e.getMessage().contains("Invalid range for values:")) {
                        return; // Just ignoring the exception that causes no harm to the app.
                    }
                    LOGGER.error("FX thread uncaught exception", e);

                    JavaFXUtil.popAppCrashAlert();
                    Platform.exit();
                }
        );


        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {

                    LOGGER.error("Uncaught exception in thread {}", t.getName(), e);
                    Platform.runLater(() -> {
                        JavaFXUtil.popAppCrashAlert();
                        Platform.exit();
                    });
                }
        );


        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/avalansheee/patient_reminder_logger/view/Launching.fxml"));
        BorderPane launchingPane;
        try {
            launchingPane = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Scene loadingScene = new Scene(launchingPane);

        InteractiveController launchingController = loader.getController();


        Image appLogo = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/avalansheee/patient_reminder_logger/images/app-logo.png")));
        primaryStage.getIcons().clear();
        primaryStage.getIcons().add(appLogo);


        primaryStage.initStyle(StageStyle.TRANSPARENT);
        loadingScene.setFill(Color.TRANSPARENT);
        primaryStage.setScene(loadingScene);
        primaryStage.setResizable(true);
        primaryStage.centerOnScreen();
        primaryStage.show();


        Thread.startVirtualThread(() -> {
            try {

                DatabaseConfig.getFlyway().migrate();
                EntityManagerFactory emf = JPAUtil.getEntityManagerFactory();

                IAdminRepository adminRepository = new AdminRepositoryImpl();
                PasswordHasher passwordHasher = new JBCryptPasswordHasher();
                IAdminService adminService = new AdminServiceImpl(emf, adminRepository, passwordHasher);

                IAppointmentRepository appointmentRepository = new AppointmentRepositoryImpl();
                IAppointmentService appointmentService = new AppointmentServiceImpl(emf, appointmentRepository);

                IPatientRepository patientRepository = new PatientRepositoryImpl();
                IPatientService patientService = new PatientServiceImpl(emf, patientRepository);


                ServiceLocator locator = ServiceLocator.getInstance();
                locator.registerService(IAdminService.class, adminService);
                locator.registerService(IAppointmentService.class, appointmentService);
                locator.registerService(IPatientService.class, patientService);


                long adminCount = adminService.getAdminCount();
                ViewFile viewFile = (adminCount == 0) ? ViewFile.ADMIN_PANEL_PAGE
                        : ViewFile.LOGIN_PAGE;


                Platform.runLater(() -> {
                    try {
                        launchingController.switchScene(primaryStage, viewFile);

                        UserAgentBuilder.builder()
                                .themes(new Theme[]{JavaFXThemes.MODENA})
                                .themes(MaterialFXStylesheets.forAssemble(true))
                                .setDeploy(true)
                                .setResolveAssets(true)
                                .build()
                                .setGlobal();

                    } catch (Exception uiEx) {
                        LOGGER.error("Failed to switch UI to view during startup", uiEx);
                        JavaFXUtil.popAppCrashAlert();
                        Platform.exit();
                    }
                });

            } catch (Exception ex) {
                LOGGER.error("Background initialization failed during application startup", ex);
                JavaFXUtil.popAppCrashAlert();
                Platform.exit();
            }
        });
    }

    @Override
    public void stop() {
        JPAUtil.shutdown();
        DatabaseConfig.closeDataSource();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
