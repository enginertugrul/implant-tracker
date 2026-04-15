package com.enginertugrul.implant_tracker;

import com.enginertugrul.implant_tracker.controller.interactive.InteractiveController;
import com.enginertugrul.implant_tracker.di.ServiceLocator;
import com.enginertugrul.implant_tracker.repository.appointment.AppointmentRepositoryImpl;
import com.enginertugrul.implant_tracker.repository.appointment.IAppointmentRepository;
import com.enginertugrul.implant_tracker.repository.admin.AdminRepositoryImpl;
import com.enginertugrul.implant_tracker.repository.admin.IAdminRepository;
import com.enginertugrul.implant_tracker.repository.patient.IPatientRepository;
import com.enginertugrul.implant_tracker.repository.patient.PatientRepositoryImpl;
import com.enginertugrul.implant_tracker.security.JBCryptPasswordHasher;
import com.enginertugrul.implant_tracker.security.PasswordHasher;
import com.enginertugrul.implant_tracker.service.admin.AdminServiceImpl;
import com.enginertugrul.implant_tracker.service.admin.IAdminService;
import com.enginertugrul.implant_tracker.service.appointment.AppointmentServiceImpl;
import com.enginertugrul.implant_tracker.service.appointment.IAppointmentService;
import com.enginertugrul.implant_tracker.service.patient.IPatientService;
import com.enginertugrul.implant_tracker.service.patient.PatientServiceImpl;
import com.enginertugrul.implant_tracker.util.FontUtil;
import com.enginertugrul.implant_tracker.util.JPAUtil;
import com.enginertugrul.implant_tracker.util.JavaFXUtil;
//import fr.brouillard.oss.cssfx.CSSFX;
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
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.Objects;

public class MainApp extends Application {


    private static final Logger LOGGER = LoggerFactory.getLogger(MainApp.class);


    @Override
    public void start(Stage primaryStage) {


        FontUtil.loadFonts();


        Thread.currentThread().setUncaughtExceptionHandler((t, e) -> {

                    // Found MaterialFX bug related to MFXComboBox. Shouldn't trigger UncaughtExceptionHandler
                    if (e instanceof IllegalArgumentException && e.getMessage().contains("Invalid range for values:")) {
                        return; // Just ignoring the exception that causes no harm to the app.
                    }else if (e instanceof IndexOutOfBoundsException && e.getMessage().contains("Index 2 out of bounds for length" )) {
                        return;
                    }else if ((e instanceof IndexOutOfBoundsException && e.getMessage().contains("Index 0 out of bounds for length" ))) {
                        // Found MaterialFX[VirtualFX] bug related to MFXListView. Shouldn't trigger UncaughtExceptionHandler
                        return;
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


        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/enginertugrul/implant_tracker/view/interactive/Launching.fxml"));
        BorderPane launchingPane;
        try {
            launchingPane = loader.load();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        Scene loadingScene = new Scene(launchingPane);

        InteractiveController launchingController = loader.getController();


        Image appLogo = new Image(Objects.requireNonNull(getClass().getResourceAsStream("/com/enginertugrul/implant_tracker/images/app-logo.png")));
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

                        // For development environment.
                        // Applies CSS to ui components while app is running by IDE.
//                        CSSFX.start();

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
